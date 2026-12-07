package org.fzl.transferservice.web;

import static org.fzl.transferservice.api.TransferCommands.*;

import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transfers")
@RequiredArgsConstructor
public class TransferCommandController {

    private final CommandGateway commandGateway;

    @PostMapping
    public ResponseEntity<Map<String, String>> create(@RequestBody TransferRequest r) {
        String id = UUID.randomUUID().toString();
        commandGateway.sendAndWait(new CreateTransferCommand(id, r.beneficiaryId(), r.sourceRib(),
                r.amount(), r.description(), r.type()));
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("id", id, "status", "PENDING"));
    }

    @PutMapping("/{id}/execute")
    public Map<String, String> execute(@PathVariable String id) {
        commandGateway.sendAndWait(new ExecuteTransferCommand(id));
        return Map.of("id", id, "status", "EXECUTED");
    }

    @PutMapping("/{id}/reject")
    public Map<String, String> reject(@PathVariable String id, @RequestParam(required = false) String reason) {
        commandGateway.sendAndWait(new RejectTransferCommand(id, reason));
        return Map.of("id", id, "status", "REJECTED");
    }

    @PutMapping("/{id}/cancel")
    public Map<String, String> cancel(@PathVariable String id) {
        commandGateway.sendAndWait(new CancelTransferCommand(id));
        return Map.of("id", id, "status", "CANCELED");
    }
}
