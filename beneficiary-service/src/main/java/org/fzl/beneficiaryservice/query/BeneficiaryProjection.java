package org.fzl.beneficiaryservice.query;

import static org.fzl.beneficiaryservice.api.BeneficiaryEvents.*;
import static org.fzl.beneficiaryservice.api.BeneficiaryQueries.*;

import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

/** Côté lecture (CQRS) : met à jour la table à partir des événements et répond aux requêtes. */
@Component
@ProcessingGroup("beneficiaries")
@RequiredArgsConstructor
public class BeneficiaryProjection {

    private final BeneficiaryRepository repository;

    @EventHandler
    public void on(BeneficiaryCreatedEvent e) {
        repository.save(new BeneficiaryEntity(e.id(), e.nom(), e.prenom(), e.rib(), e.type()));
    }

    @EventHandler
    public void on(BeneficiaryUpdatedEvent e) {
        repository.save(new BeneficiaryEntity(e.id(), e.nom(), e.prenom(), e.rib(), e.type()));
    }

    @EventHandler
    public void on(BeneficiaryDeletedEvent e) {
        repository.deleteById(e.id());
    }

    @QueryHandler
    public List<BeneficiaryEntity> handle(FindBeneficiariesQuery q) {
        if (q.keyword() == null || q.keyword().isBlank()) {
            return repository.findAll();
        }
        return repository.search(q.keyword());
    }

    @QueryHandler
    public Optional<BeneficiaryEntity> handle(FindBeneficiaryByIdQuery q) {
        return repository.findById(q.id());
    }
}
