package ma.enset.beneficiary.common.events;

import ma.enset.beneficiary.common.PersonType;

// Evenement = fait passe, stocke dans l'Event Store (Axon Server)
public record BeneficiaryCreatedEvent(
        String id,
        String nom,
        String prenom,
        String rib,
        PersonType type) {
}
