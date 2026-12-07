package ma.enset.beneficiary.common.commands;

import ma.enset.beneficiary.common.PersonType;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

// Commande = intention de modifier l'etat (cote ecriture)
public record CreateBeneficiaryCommand(
        @TargetAggregateIdentifier String id,
        String nom,
        String prenom,
        String rib,
        PersonType type) {
}
