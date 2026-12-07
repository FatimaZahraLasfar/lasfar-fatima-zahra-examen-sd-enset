package org.fzl.beneficiaryservice.web;

import static org.fzl.beneficiaryservice.api.BeneficiaryCommands.*;

import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.fzl.beneficiaryservice.query.BeneficiaryRepository;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/beneficiaries")
@RequiredArgsConstructor
public class BeneficiaryCommandController {

    private final CommandGateway commandGateway;
    private final BeneficiaryRepository repository;

    @PostMapping
    public ResponseEntity<Map<String, String>> create(@RequestBody BeneficiaryRequest r) {
        if (r.rib() != null && repository.existsByRib(r.rib())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", "Un bénéficiaire avec ce RIB existe déjà"));
        }
        String id = UUID.randomUUID().toString();
        commandGateway.sendAndWait(new CreateBeneficiaryCommand(id, r.nom(), r.prenom(), r.rib(), r.type()));
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("id", id));
    }

    @PutMapping("/{id}")
    public Map<String, String> update(@PathVariable String id, @RequestBody BeneficiaryRequest r) {
        commandGateway.sendAndWait(new UpdateBeneficiaryCommand(id, r.nom(), r.prenom(), r.rib(), r.type()));
        return Map.of("id", id, "status", "UPDATED");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        commandGateway.sendAndWait(new DeleteBeneficiaryCommand(id));
        return ResponseEntity.noContent().build();
    }
}
