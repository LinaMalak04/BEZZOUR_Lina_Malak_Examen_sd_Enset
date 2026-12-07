package ma.enset.beneficiary.query.controllers;

import ma.enset.beneficiary.common.queries.BeneficiaryQueries.GetAllBeneficiariesQuery;
import ma.enset.beneficiary.common.queries.BeneficiaryQueries.GetBeneficiaryByIdQuery;
import ma.enset.beneficiary.query.entities.Beneficiary;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/queries/beneficiaries")
public class BeneficiaryQueryController {

    private final QueryGateway queryGateway;

    public BeneficiaryQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping
    public CompletableFuture<Beneficiary[]> all() {
        return queryGateway.query(new GetAllBeneficiariesQuery(),
                ResponseTypes.instanceOf(Beneficiary[].class));
    }

    @GetMapping("/{id}")
    public CompletableFuture<Beneficiary> byId(@PathVariable String id) {
        return queryGateway.query(new GetBeneficiaryByIdQuery(id),
                ResponseTypes.instanceOf(Beneficiary.class));
    }
}
