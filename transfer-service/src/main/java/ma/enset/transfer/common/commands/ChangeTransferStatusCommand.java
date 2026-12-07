package ma.enset.transfer.common.commands;

import ma.enset.transfer.common.TransferStatus;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record ChangeTransferStatusCommand(
        @TargetAggregateIdentifier String id,
        TransferStatus newStatus) {
}
