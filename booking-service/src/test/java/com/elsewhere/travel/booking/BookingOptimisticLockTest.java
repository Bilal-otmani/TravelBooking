package com.elsewhere.travel.booking;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
class BookingOptimisticLockTest {
    @Autowired
    private BookingRepository bookings;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void staleBookingUpdateIsRejectedByHibernateVersionColumn() {
        BookingRecord booking = new BookingRecord();
        booking.setId(UUID.randomUUID());
        booking.setUserEmail("traveller@example.com");
        booking.setOfferId("flight-lisbon");
        booking.setOfferType("FLIGHT");
        booking.setStatus(BookingStatus.PENDING_PAYMENT);
        booking.setTotalAmount(new BigDecimal("429.00"));
        booking.setIdempotencyKey(UUID.randomUUID().toString());
        booking.setCreatedAt(Instant.now());
        bookings.saveAndFlush(booking);

        TransactionTemplate transaction = new TransactionTemplate(transactionManager);
        transaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        BookingRecord firstRead = transaction.execute(status -> bookings.findById(booking.getId()).orElseThrow());
        BookingRecord staleRead = transaction.execute(status -> bookings.findById(booking.getId()).orElseThrow());

        firstRead.setStatus(BookingStatus.CONFIRMED);
        transaction.executeWithoutResult(status -> bookings.saveAndFlush(firstRead));
        staleRead.setStatus(BookingStatus.CANCELLED);

        assertThrows(ObjectOptimisticLockingFailureException.class,
            () -> transaction.executeWithoutResult(status -> bookings.saveAndFlush(staleRead)));
    }
}
