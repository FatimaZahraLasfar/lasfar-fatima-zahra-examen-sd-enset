package org.fzl.transferservice.query;

import static org.fzl.transferservice.api.TransferEvents.*;
import static org.fzl.transferservice.api.TransferQueries.*;

import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.fzl.transferservice.api.TransferStatus;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

@Component
@ProcessingGroup("transfers")
@RequiredArgsConstructor
public class TransferProjection {

    private final TransferRepository repository;

    @EventHandler
    public void on(TransferCreatedEvent e) {
        repository.save(new TransferEntity(e.id(), e.beneficiaryId(), e.sourceRib(), e.amount(),
                e.description(), e.date(), e.type(), TransferStatus.PENDING, null));
    }

    @EventHandler
    public void on(TransferExecutedEvent e) {
        updateStatus(e.id(), TransferStatus.EXECUTED, null);
    }

    @EventHandler
    public void on(TransferRejectedEvent e) {
        updateStatus(e.id(), TransferStatus.REJECTED, e.reason());
    }

    @EventHandler
    public void on(TransferCanceledEvent e) {
        updateStatus(e.id(), TransferStatus.CANCELED, null);
    }

    private void updateStatus(String id, TransferStatus status, String reason) {
        repository.findById(id).ifPresent(t -> {
            t.setStatus(status);
            t.setRejectionReason(reason);
            repository.save(t);
        });
    }

    @QueryHandler
    public List<TransferEntity> handle(FindTransfersQuery q) {
        return repository.search(q.beneficiaryId(), q.status());
    }

    @QueryHandler
    public Optional<TransferEntity> handle(FindTransferByIdQuery q) {
        return repository.findById(q.id());
    }
}
