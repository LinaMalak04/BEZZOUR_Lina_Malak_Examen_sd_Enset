package ma.enset.transfer;

import ma.enset.transfer.command.aggregate.TransferAggregate;
import ma.enset.transfer.common.TransferStatus;
import ma.enset.transfer.common.TransferType;
import ma.enset.transfer.common.commands.ChangeTransferStatusCommand;
import ma.enset.transfer.common.commands.CreateTransferCommand;
import ma.enset.transfer.common.events.TransferCreatedEvent;
import ma.enset.transfer.common.events.TransferStatusChangedEvent;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.axonframework.test.matchers.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

class TransferAggregateTest {

    private FixtureConfiguration<TransferAggregate> fixture;
    private static final String RIB = "123456789012345678901234";

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(TransferAggregate.class);
    }

    private TransferCreatedEvent created(String id) {
        return new TransferCreatedEvent(id, "b1", RIB, 500, "loyer", LocalDateTime.now(),
                TransferType.NORMAL, TransferStatus.PENDING);
    }

    @Test
    void creationValide_etatPending() {
        fixture.givenNoPriorActivity()
                .when(new CreateTransferCommand("t1", "b1", RIB, 500, "loyer", TransferType.NORMAL))
                .expectSuccessfulHandlerExecution()
                // la date est generee (now), on verifie donc le type et l'etat de l'evenement
                .expectEventsMatching(payloadsMatching(exactSequenceOf(
                        matches((TransferCreatedEvent e) -> e.status() == TransferStatus.PENDING && e.amount() == 500),
                        andNoMore())));
    }

    @Test
    void montantEgalA100_estRefuse() {
        fixture.givenNoPriorActivity()
                .when(new CreateTransferCommand("t2", "b1", RIB, 100, "test", TransferType.NORMAL))
                .expectException(IllegalArgumentException.class)
                .expectNoEvents();
    }

    @Test
    void soldeInsuffisant_estRefuse() {
        fixture.givenNoPriorActivity()
                .when(new CreateTransferCommand("t3", "b1", RIB, 1_000_000, "voiture", TransferType.INSTANTANE))
                .expectException(IllegalArgumentException.class);
    }

    @Test
    void pendingVersExecuted_autorise() {
        fixture.given(created("t4"))
                .when(new ChangeTransferStatusCommand("t4", TransferStatus.EXECUTED))
                .expectEvents(new TransferStatusChangedEvent("t4", TransferStatus.PENDING, TransferStatus.EXECUTED));
    }

    @Test
    void executedVersCanceled_interdit() {
        fixture.given(created("t5"), new TransferStatusChangedEvent("t5", TransferStatus.PENDING, TransferStatus.EXECUTED))
                .when(new ChangeTransferStatusCommand("t5", TransferStatus.CANCELED))
                .expectException(IllegalStateException.class)
                .expectNoEvents();
    }

    @Test
    void tableDesTransitions() {
        assertTrue(TransferStatus.PENDING.canMoveTo(TransferStatus.REJECTED));
        assertTrue(TransferStatus.PENDING.canMoveTo(TransferStatus.CANCELED));
        assertFalse(TransferStatus.PENDING.canMoveTo(TransferStatus.PENDING));
        assertFalse(TransferStatus.REJECTED.canMoveTo(TransferStatus.EXECUTED));
        assertFalse(TransferStatus.CANCELED.canMoveTo(TransferStatus.PENDING));
    }
}
