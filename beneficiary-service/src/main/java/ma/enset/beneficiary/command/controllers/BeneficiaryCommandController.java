package ma.enset.beneficiary.command.controllers;

import ma.enset.beneficiary.common.commands.CreateBeneficiaryCommand;
import ma.enset.beneficiary.common.dtos.BeneficiaryRequestDTO;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/commands/beneficiaries")
public class BeneficiaryCommandController {

    private final CommandGateway commandGateway;
    private final EventStore eventStore;

    public BeneficiaryCommandController(CommandGateway commandGateway, EventStore eventStore) {
        this.commandGateway = commandGateway;
        this.eventStore = eventStore;
    }

    @PostMapping
    public CompletableFuture<String> create(@RequestBody BeneficiaryRequestDTO request) {
        return commandGateway.send(new CreateBeneficiaryCommand(
                UUID.randomUUID().toString(),
                request.nom(), request.prenom(), request.rib(), request.type()));
    }

    // Affiche les evenements stockes dans l'Event Store pour un beneficiaire
    @GetMapping("/{id}/events")
    public List<Object> events(@PathVariable String id) {
        return eventStore.readEvents(id).asStream().map(e -> (Object) e.getPayload()).toList();
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleException(Exception e) {
        Throwable cause = e;
        while (cause.getCause() != null) cause = cause.getCause();
        return ResponseEntity.badRequest().body(cause.getMessage());
    }
}
