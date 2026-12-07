package org.fzl.transferservice.command;

import static org.fzl.transferservice.api.TransferCommands.*;
import static org.fzl.transferservice.api.TransferEvents.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import org.fzl.transferservice.api.TransferStatus;
import org.fzl.transferservice.api.TransferType;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

@Aggregate
public class TransferAggregate {

    private static final BigDecimal MIN_AMOUNT = new BigDecimal("100");

    /** Transitions d'état autorisées. EXECUTED, REJECTED et CANCELED sont des états finaux. */
    private static final Map<TransferStatus, Set<TransferStatus>> ALLOWED = Map.of(
            TransferStatus.PENDING, EnumSet.of(TransferStatus.EXECUTED, TransferStatus.REJECTED, TransferStatus.CANCELED),
            TransferStatus.EXECUTED, EnumSet.noneOf(TransferStatus.class),
            TransferStatus.REJECTED, EnumSet.noneOf(TransferStatus.class),
            TransferStatus.CANCELED, EnumSet.noneOf(TransferStatus.class));

    @AggregateIdentifier
    private String id;
    private TransferStatus status;
    private TransferType type;

    protected TransferAggregate() {
        // requis par Axon
    }

    @CommandHandler
    public TransferAggregate(CreateTransferCommand cmd) {
        if (cmd.beneficiaryId() == null || cmd.beneficiaryId().isBlank())
            throw new IllegalArgumentException("L'identifiant du bénéficiaire est obligatoire");
        if (cmd.sourceRib() == null || cmd.sourceRib().isBlank())
            throw new IllegalArgumentException("Le RIB du compte débité est obligatoire");
        if (cmd.type() == null)
            throw new IllegalArgumentException("Le type de virement (NORMAL ou INSTANTANE) est obligatoire");
        if (cmd.amount() == null || cmd.amount().compareTo(MIN_AMOUNT) <= 0)
            throw new IllegalArgumentException("Le montant doit être strictement supérieur à 100 DH");

        BigDecimal balance = checkAccountBalance(cmd.sourceRib());
        if (balance.compareTo(cmd.amount()) < 0)
            throw new IllegalStateException("Solde insuffisant : solde = " + balance + " DH, montant = " + cmd.amount() + " DH");

        AggregateLifecycle.apply(new TransferCreatedEvent(cmd.id(), cmd.beneficiaryId(), cmd.sourceRib(),
                cmd.amount(), cmd.description(), Instant.now(), cmd.type()));
    }

    @CommandHandler
    public void handle(ExecuteTransferCommand cmd) {
        checkTransition(TransferStatus.EXECUTED);
        AggregateLifecycle.apply(new TransferExecutedEvent(id));
    }

    @CommandHandler
    public void handle(RejectTransferCommand cmd) {
        checkTransition(TransferStatus.REJECTED);
        AggregateLifecycle.apply(new TransferRejectedEvent(id, cmd.reason()));
    }

    @CommandHandler
    public void handle(CancelTransferCommand cmd) {
        if (type == TransferType.INSTANTANE)
            throw new IllegalStateException("Un virement instantané ne peut pas être annulé");
        checkTransition(TransferStatus.CANCELED);
        AggregateLifecycle.apply(new TransferCanceledEvent(id));
    }

    @EventSourcingHandler
    public void on(TransferCreatedEvent e) {
        this.id = e.id();
        this.type = e.type();
        this.status = TransferStatus.PENDING;
    }

    @EventSourcingHandler
    public void on(TransferExecutedEvent e) {
        this.status = TransferStatus.EXECUTED;
    }

    @EventSourcingHandler
    public void on(TransferRejectedEvent e) {
        this.status = TransferStatus.REJECTED;
    }

    @EventSourcingHandler
    public void on(TransferCanceledEvent e) {
        this.status = TransferStatus.CANCELED;
    }

    // ------------------------------------------------------------------ règles métier

    private void checkTransition(TransferStatus target) {
        if (!ALLOWED.get(status).contains(target)) {
            throw new IllegalStateException("Transition interdite : " + status + " -> " + target);
        }
    }

    /**
     * Simule l'appel au service de consultation du solde (POC).
     * RIB se terminant par 9 : solde 500 DH ; sinon : solde 100 000 DH.
     */
    private BigDecimal checkAccountBalance(String rib) {
        return rib.endsWith("9") ? new BigDecimal("500") : new BigDecimal("100000");
    }
}
