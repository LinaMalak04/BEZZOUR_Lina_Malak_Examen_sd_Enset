package ma.enset.transfer.common.queries;

import ma.enset.transfer.common.TransferStatus;

public class TransferQueries {
    public record GetAllTransfersQuery() {}
    public record GetTransferByIdQuery(String id) {}
    public record GetTransfersByBeneficiaryQuery(String beneficiaryId) {}
    public record GetTransfersByStatusQuery(TransferStatus status) {}
}
