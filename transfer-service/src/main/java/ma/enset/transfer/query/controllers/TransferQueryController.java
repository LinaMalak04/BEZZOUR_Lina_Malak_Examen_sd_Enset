package ma.enset.transfer.query.controllers;

import ma.enset.transfer.common.queries.TransferQueries.GetAllTransfersQuery;
import ma.enset.transfer.common.queries.TransferQueries.GetTransferByIdQuery;
import ma.enset.transfer.common.queries.TransferQueries.GetTransfersByBeneficiaryQuery;
import ma.enset.transfer.query.entities.Transfer;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/queries/transfers")
public class TransferQueryController {

    private final QueryGateway queryGateway;

    public TransferQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping
    public CompletableFuture<Transfer[]> all() {
        return queryGateway.query(new GetAllTransfersQuery(), ResponseTypes.instanceOf(Transfer[].class));
    }

    @GetMapping("/{id}")
    public CompletableFuture<Transfer> byId(@PathVariable String id) {
        return queryGateway.query(new GetTransferByIdQuery(id), ResponseTypes.instanceOf(Transfer.class));
    }

    @GetMapping("/beneficiary/{beneficiaryId}")
    public CompletableFuture<Transfer[]> byBeneficiary(@PathVariable String beneficiaryId) {
        return queryGateway.query(new GetTransfersByBeneficiaryQuery(beneficiaryId),
                ResponseTypes.instanceOf(Transfer[].class));
    }
}
