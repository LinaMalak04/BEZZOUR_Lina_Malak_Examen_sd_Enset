package ma.enset.transfer.command.aggregate;

import ma.enset.transfer.common.TransferStatus;
import ma.enset.transfer.common.TransferType;
import ma.enset.transfer.common.commands.ChangeTransferStatusCommand;
import ma.enset.transfer.common.commands.CreateTransferCommand;
import ma.enset.transfer.common.events.TransferCreatedEvent;
import ma.enset.transfer.common.events.TransferStatusChangedEvent;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import java.time.LocalDateTime;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

@Aggregate
public class TransferAggregate {

    public static final double MIN_AMOUNT = 100;

    @AggregateIdentifier
    private String id;
    private String beneficiaryId;
    private String sourceRib;
    private double amount;
    private TransferType type;
    private TransferStatus status;

    public TransferAggregate() {
        // requis par Axon
    }

    @CommandHandler
    public TransferAggregate(CreateTransferCommand cmd) {
        // Regle 1 : montant strictement superieur a 100 DH
        if (cmd.amount() <= MIN_AMOUNT) {
            throw new IllegalArgumentException("Le montant doit etre strictement superieur a " + MIN_AMOUNT + " DH");
        }
        // Regle 2 : le solde du compte source doit couvrir le montant
        if (!isBalanceSufficient(cmd.sourceRib(), cmd.amount())) {
            throw new IllegalArgumentException("Solde insuffisant sur le compte " + cmd.sourceRib());
        }
        apply(new TransferCreatedEvent(cmd.id(), cmd.beneficiaryId(), cmd.sourceRib(), cmd.amount(),
                cmd.description(), LocalDateTime.now(), cmd.type(), TransferStatus.PENDING));
    }

    @CommandHandler
    public void handle(ChangeTransferStatusCommand cmd) {
        // Regle 3 : seules certaines transitions d'etat sont autorisees
        if (!status.canMoveTo(cmd.newStatus())) {
            throw new IllegalStateException("Transition interdite : " + status + " -> " + cmd.newStatus());
        }
        apply(new TransferStatusChangedEvent(id, status, cmd.newStatus()));
    }

    @EventSourcingHandler
    public void on(TransferCreatedEvent event) {
        this.id = event.id();
        this.beneficiaryId = event.beneficiaryId();
        this.sourceRib = event.sourceRib();
        this.amount = event.amount();
        this.type = event.type();
        this.status = event.status();
    }

    @EventSourcingHandler
    public void on(TransferStatusChangedEvent event) {
        this.status = event.newStatus();
    }

    /**
     * Simule l'appel au service bancaire qui retourne le solde du compte source.
     * Pour le POC : solde fixe de 50 000 DH pour tous les comptes.
     */
    private boolean isBalanceSufficient(String sourceRib, double amount) {
        double simulatedBalance = 50_000;
        return amount <= simulatedBalance;
    }
}
