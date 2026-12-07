package ma.enset.beneficiary.query.handlers;

import ma.enset.beneficiary.common.events.BeneficiaryCreatedEvent;
import ma.enset.beneficiary.common.queries.BeneficiaryQueries.GetAllBeneficiariesQuery;
import ma.enset.beneficiary.common.queries.BeneficiaryQueries.GetBeneficiaryByIdQuery;
import ma.enset.beneficiary.query.entities.Beneficiary;
import ma.enset.beneficiary.query.repositories.BeneficiaryRepository;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class BeneficiaryProjection {

    private final BeneficiaryRepository repository;

    public BeneficiaryProjection(BeneficiaryRepository repository) {
        this.repository = repository;
    }

    // Evenement recu -> on remplit la base de lecture
    @EventHandler
    public void on(BeneficiaryCreatedEvent event) {
        repository.save(new Beneficiary(event.id(), event.nom(), event.prenom(), event.rib(), event.type()));
    }

    @QueryHandler
    public Beneficiary[] handle(GetAllBeneficiariesQuery query) {
        return repository.findAll().toArray(new Beneficiary[0]);
    }

    @QueryHandler
    public Beneficiary handle(GetBeneficiaryByIdQuery query) {
        return repository.findById(query.id())
                .orElseThrow(() -> new RuntimeException("Beneficiaire introuvable : " + query.id()));
    }
}
