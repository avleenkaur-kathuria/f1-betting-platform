package com.sportygroup.f1betting.service;

import com.sportygroup.f1betting.domain.Bet;
import com.sportygroup.f1betting.domain.BetStatus;
import com.sportygroup.f1betting.domain.EventOutcome;
import com.sportygroup.f1betting.dto.EventOutcomeResponse;
import com.sportygroup.f1betting.exception.EventAlreadySettledException;
import com.sportygroup.f1betting.repository.BetRepository;
import com.sportygroup.f1betting.repository.EventLockRepository;
import com.sportygroup.f1betting.repository.EventOutcomeRepository;
import com.sportygroup.f1betting.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Records an event result and pays out all bets for that event atomically. */
@Service
public class SettlementService {

    private static final Logger log = LoggerFactory.getLogger(SettlementService.class);

    private final EventOutcomeRepository eventOutcomeRepository;
    private final BetRepository betRepository;
    private final UserRepository userRepository;
    private final EventLockRepository eventLockRepository;
    private final DriverMarketService driverMarketService;
    private final TransactionTemplate transactionTemplate;
    private final Clock clock;

    public SettlementService(EventOutcomeRepository eventOutcomeRepository,
                             BetRepository betRepository,
                             UserRepository userRepository,
                             EventLockRepository eventLockRepository,
                             DriverMarketService driverMarketService,
                             TransactionTemplate transactionTemplate,
                             Clock clock) {
        this.eventOutcomeRepository = eventOutcomeRepository;
        this.betRepository = betRepository;
        this.userRepository = userRepository;
        this.eventLockRepository = eventLockRepository;
        this.driverMarketService = driverMarketService;
        this.transactionTemplate = transactionTemplate;
        this.clock = clock;
    }

    /**
     * Validates the winner, records the outcome, and settles all pending bets.
     *
     * @param eventId identifier of the event to settle
     * @param winningDriverNumber number of the winning driver
     * @return counts and total payout for the settlement
     */
    public EventOutcomeResponse settle(String eventId, int winningDriverNumber) {
        // validate event + driver first: may call the provider, so keep it out of the transaction
        driverMarketService.getOdds(eventId, winningDriverNumber);

        return transactionTemplate.execute(status -> {
            eventLockRepository.lockEvent(eventId);
            if (eventOutcomeRepository.existsById(eventId)) {
                throw new EventAlreadySettledException(eventId);
            }

            Instant now = clock.instant().truncatedTo(ChronoUnit.MICROS);
            eventOutcomeRepository.save(new EventOutcome(eventId, winningDriverNumber, now));

            List<Bet> bets = betRepository.findByEventIdAndStatus(eventId, BetStatus.PENDING);

            // one credit per user, in user id order (consistent lock order avoids deadlocks)
            Map<Long, BigDecimal> payoutPerUser = new TreeMap<>();
            int won = 0;
            for (Bet bet : bets) {
                BigDecimal payout = bet.settle(winningDriverNumber, now);
                if (bet.getStatus() == BetStatus.WON) {
                    won++;
                    payoutPerUser.merge(bet.getUserId(), payout, BigDecimal::add);
                }
            }
            betRepository.saveAll(bets);
            payoutPerUser.forEach(userRepository::credit);

            BigDecimal totalPayout = payoutPerUser.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
            log.info("Settled event {}: winner #{}, {} bets ({} won), {} EUR paid",
                    eventId, winningDriverNumber, bets.size(), won, totalPayout);

            return new EventOutcomeResponse(eventId, winningDriverNumber, now,
                    bets.size(), won, bets.size() - won, totalPayout.setScale(2));
        });
    }
}
