package ma.enset.transfer.common.events;

import ma.enset.transfer.common.TransferStatus;
import ma.enset.transfer.common.TransferType;

import java.time.LocalDateTime;

public record TransferCreatedEvent(
        String id,
        String beneficiaryId,
        String sourceRib,
        double amount,
        String description,
        LocalDateTime date,
        TransferType type,
        TransferStatus status) {
}
