package ma.enset.transfer.command.controllers;

import ma.enset.transfer.common.TransferStatus;
import ma.enset.transfer.common.commands.ChangeTransferStatusCommand;
import ma.enset.transfer.common.commands.CreateTransferCommand;
import ma.enset.transfer.common.dtos.TransferRequestDTO;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/commands/transfers")
public class TransferCommandController {

    private final CommandGateway commandGateway;
    private final EventStore eventStore;

    public TransferCommandController(CommandGateway commandGateway, EventStore eventStore) {
        this.commandGateway = commandGateway;
        this.eventStore = eventStore;
    }

    @PostMapping
    public CompletableFuture<String> create(@RequestBody TransferRequestDTO request) {
        return commandGateway.send(new CreateTransferCommand(
                UUID.randomUUID().toString(), request.beneficiaryId(), request.sourceRib(),
                request.amount(), request.description(), request.type()));
    }

    // Exemple : PUT /commands/transfers/{id}/status/EXECUTED
    @PutMapping("/{id}/status/{status}")
    public CompletableFuture<Object> changeStatus(@PathVariable String id, @PathVariable TransferStatus status) {
        return commandGateway.send(new ChangeTransferStatusCommand(id, status));
    }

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
