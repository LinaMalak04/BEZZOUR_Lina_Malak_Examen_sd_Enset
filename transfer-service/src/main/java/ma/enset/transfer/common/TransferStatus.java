package ma.enset.transfer.common;

import java.util.Set;

/**
 * Etats d'un virement et transitions autorisees (regles metier) :
 *   PENDING  -> EXECUTED | REJECTED | CANCELED
 *   EXECUTED, REJECTED, CANCELED : etats finaux (aucune transition)
 */
public enum TransferStatus {
    PENDING, EXECUTED, REJECTED, CANCELED;

    public boolean canMoveTo(TransferStatus next) {
        return switch (this) {
            case PENDING -> Set.of(EXECUTED, REJECTED, CANCELED).contains(next);
            case EXECUTED, REJECTED, CANCELED -> false;
        };
    }
}
