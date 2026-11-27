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

/**
 * Use case 3: record who won an event, settle its bets and pay the winners.
 */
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
     * 1. Outside a transaction: check the event exists and the winner took part in it
     *    (may call the external provider).
     * 2. In ONE transaction - all or nothing:
     *    lock the event -> refuse if already settled -> save the outcome ->
     *    mark each pending bet WON or LOST -> credit the winners' balances.
     *
     * @throws EventAlreadySettledException if the event already has an outcome (no double payouts)
     */
    public EventOutcomeResponse settle(String eventId, int winningDriverNumber) {
        driverMarketService.getOdds(eventId, winningDriverNumber); // validates event + driver

        return transactionTemplate.execute(status -> {
            eventLockRepository.lockEvent(eventId);
            if (eventOutcomeRepository.existsById(eventId)) {
                throw new EventAlreadySettledException(eventId);
            }

            Instant now = clock.instant().truncatedTo(ChronoUnit.MICROS);
            eventOutcomeRepository.save(new EventOutcome(eventId, winningDriverNumber, now));

            List<Bet> bets = betRepository.findByEventIdAndStatus(eventId, BetStatus.PENDING);

            // Sum winnings per user first: one balance update per user, in user-ID order
            // (a consistent order avoids deadlocks between two settlements running at once).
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
