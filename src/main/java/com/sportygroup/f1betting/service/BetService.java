package com.sportygroup.f1betting.service;

import com.sportygroup.f1betting.domain.Bet;
import com.sportygroup.f1betting.domain.User;
import com.sportygroup.f1betting.dto.BetResponse;
import com.sportygroup.f1betting.dto.PlaceBetRequest;
import com.sportygroup.f1betting.dto.PlaceBetResponse;
import com.sportygroup.f1betting.exception.BetNotFoundException;
import com.sportygroup.f1betting.exception.EventAlreadySettledException;
import com.sportygroup.f1betting.exception.InsufficientBalanceException;
import com.sportygroup.f1betting.exception.UserNotFoundException;
import com.sportygroup.f1betting.repository.BetRepository;
import com.sportygroup.f1betting.repository.EventLockRepository;
import com.sportygroup.f1betting.repository.EventOutcomeRepository;
import com.sportygroup.f1betting.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

/**
 * Use case 2: place a single bet and take the stake from the user's balance.
 */
@Service
public class BetService {

    private final UserRepository userRepository;
    private final BetRepository betRepository;
    private final EventOutcomeRepository eventOutcomeRepository;
    private final EventLockRepository eventLockRepository;
    private final DriverMarketService driverMarketService;
    private final TransactionTemplate transactionTemplate;
    private final Clock clock;

    public BetService(UserRepository userRepository,
                      BetRepository betRepository,
                      EventOutcomeRepository eventOutcomeRepository,
                      EventLockRepository eventLockRepository,
                      DriverMarketService driverMarketService,
                      TransactionTemplate transactionTemplate,
                      Clock clock) {
        this.userRepository = userRepository;
        this.betRepository = betRepository;
        this.eventOutcomeRepository = eventOutcomeRepository;
        this.eventLockRepository = eventLockRepository;
        this.driverMarketService = driverMarketService;
        this.transactionTemplate = transactionTemplate;
        this.clock = clock;
    }

    /**
     * Two phases:
     * 1. Outside any transaction: validate user, event and driver, and get the odds
     *    (this may call the external provider - we don't hold a DB transaction while waiting).
     * 2. In one short transaction: lock the event, check it is not settled, take the money,
     *    save the bet. Either all of it happens, or none of it.
     */
    public PlaceBetResponse placeBet(PlaceBetRequest request) {
        Long userId = request.userId();
        String eventId = request.eventId();
        BigDecimal amount = request.amount();

        if (!userRepository.existsById(userId)) {
            throw new UserNotFoundException(userId);
        }
        int odds = driverMarketService.getOdds(eventId, request.driverNumber());

        return transactionTemplate.execute(status -> {
            eventLockRepository.lockEvent(eventId);
            if (eventOutcomeRepository.existsById(eventId)) {
                throw new EventAlreadySettledException(eventId);
            }
            if (userRepository.debit(userId, amount) == 0) {
                throw new InsufficientBalanceException(userId, amount, currentBalance(userId));
            }
            Bet bet = betRepository.save(Bet.place(userId, eventId, request.driverNumber(), amount, odds, now()));
            return new PlaceBetResponse(BetResponse.from(bet), currentBalance(userId));
        });
    }

    @Transactional(readOnly = true)
    public BetResponse getBet(Long betId) {
        return betRepository.findById(betId)
                .map(BetResponse::from)
                .orElseThrow(() -> new BetNotFoundException(betId));
    }

    private BigDecimal currentBalance(Long userId) {
        return userRepository.findById(userId)
                .map(User::getBalance)
                .orElseThrow(() -> new UserNotFoundException(userId));
    }

    /** PostgreSQL stores microseconds; truncating keeps the response equal to what is stored. */
    private Instant now() {
        return clock.instant().truncatedTo(ChronoUnit.MICROS);
    }
}
