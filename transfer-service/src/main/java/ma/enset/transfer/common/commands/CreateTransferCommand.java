package ma.enset.transfer.common.commands;

import ma.enset.transfer.common.TransferType;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record CreateTransferCommand(
        @TargetAggregateIdentifier String id,
        String beneficiaryId,
        String sourceRib,
        double amount,
        String description,
        TransferType type) {
}
