package ma.enset.beneficiary.command.aggregate;

import ma.enset.beneficiary.common.PersonType;
import ma.enset.beneficiary.common.commands.CreateBeneficiaryCommand;
import ma.enset.beneficiary.common.events.BeneficiaryCreatedEvent;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

@Aggregate
public class BeneficiaryAggregate {

    @AggregateIdentifier
    private String id;
    private String nom;
    private String prenom;
    private String rib;
    private PersonType type;

    public BeneficiaryAggregate() {
        // obligatoire pour Axon
    }

    // 1) Recoit la commande, verifie les regles metier, emet l'evenement
    @CommandHandler
    public BeneficiaryAggregate(CreateBeneficiaryCommand cmd) {
        if (cmd.nom() == null || cmd.nom().isBlank())
            throw new IllegalArgumentException("Le nom est obligatoire");
        if (cmd.type() == null)
            throw new IllegalArgumentException("Le type de personne est obligatoire");
        if (!isRibValid(cmd.rib()))
            throw new IllegalArgumentException("RIB invalide : " + cmd.rib());

        apply(new BeneficiaryCreatedEvent(cmd.id(), cmd.nom(), cmd.prenom(), cmd.rib(), cmd.type()));
    }

    // 2) Met a jour l'etat de l'agregat a partir de l'evenement (Event Sourcing)
    @EventSourcingHandler
    public void on(BeneficiaryCreatedEvent event) {
        this.id = event.id();
        this.nom = event.nom();
        this.prenom = event.prenom();
        this.rib = event.rib();
        this.type = event.type();
    }

    // Simule l'appel au service REST de validation du RIB (RIB marocain = 24 chiffres)
    private boolean isRibValid(String rib) {
        return rib != null && rib.matches("\\d{24}");
    }
}
