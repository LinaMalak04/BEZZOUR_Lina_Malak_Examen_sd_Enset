package ma.enset.transfer.query.handlers;

import ma.enset.transfer.common.events.TransferCreatedEvent;
import ma.enset.transfer.common.events.TransferStatusChangedEvent;
import ma.enset.transfer.common.queries.TransferQueries.*;
import ma.enset.transfer.query.entities.Transfer;
import ma.enset.transfer.query.repositories.TransferRepository;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TransferProjection {

    private final TransferRepository repository;

    public TransferProjection(TransferRepository repository) {
        this.repository = repository;
    }

    @EventHandler
    public void on(TransferCreatedEvent e) {
        repository.save(new Transfer(e.id(), e.beneficiaryId(), e.sourceRib(), e.amount(),
                e.description(), e.date(), e.type(), e.status()));
    }

    @EventHandler
    public void on(TransferStatusChangedEvent e) {
        Transfer transfer = repository.findById(e.id()).orElseThrow();
        transfer.setStatus(e.newStatus());
        repository.save(transfer);
    }

    @QueryHandler
    public Transfer[] handle(GetAllTransfersQuery query) {
        return repository.findAll().toArray(new Transfer[0]);
    }

    @QueryHandler
    public Transfer handle(GetTransferByIdQuery query) {
        return repository.findById(query.id())
                .orElseThrow(() -> new RuntimeException("Virement introuvable : " + query.id()));
    }

    @QueryHandler
    public Transfer[] handle(GetTransfersByBeneficiaryQuery query) {
        return repository.findByBeneficiaryId(query.beneficiaryId()).toArray(new Transfer[0]);
    }

    @QueryHandler
    public Transfer[] handle(GetTransfersByStatusQuery query) {
        return repository.findByStatus(query.status()).toArray(new Transfer[0]);
    }
}
