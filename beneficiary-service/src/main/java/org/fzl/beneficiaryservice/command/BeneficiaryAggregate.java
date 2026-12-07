package org.fzl.beneficiaryservice.command;

import static org.fzl.beneficiaryservice.api.BeneficiaryCommands.*;
import static org.fzl.beneficiaryservice.api.BeneficiaryEvents.*;

import java.math.BigInteger;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;
import org.fzl.beneficiaryservice.api.BeneficiaryCommands;
import org.fzl.beneficiaryservice.api.PersonType;

/** Agrégat Event Sourcé : son état est reconstruit uniquement à partir des événements. */
@Aggregate
public class BeneficiaryAggregate {

    @AggregateIdentifier
    private String id;
    private boolean deleted;

    protected BeneficiaryAggregate() {
        // requis par Axon
    }

    @CommandHandler
    public BeneficiaryAggregate(BeneficiaryCommands.CreateBeneficiaryCommand cmd) {
        checkBusinessRules(cmd.nom(), cmd.prenom(), cmd.rib(), cmd.type());
        AggregateLifecycle.apply(new BeneficiaryCreatedEvent(
                cmd.id(), cmd.nom().trim(), cmd.prenom().trim(), cmd.rib(), cmd.type()));
    }

    @CommandHandler
    public void handle(UpdateBeneficiaryCommand cmd) {
        ensureNotDeleted();
        checkBusinessRules(cmd.nom(), cmd.prenom(), cmd.rib(), cmd.type());
        AggregateLifecycle.apply(new BeneficiaryUpdatedEvent(
                id, cmd.nom().trim(), cmd.prenom().trim(), cmd.rib(), cmd.type()));
    }

    @CommandHandler
    public void handle(DeleteBeneficiaryCommand cmd) {
        ensureNotDeleted();
        AggregateLifecycle.apply(new BeneficiaryDeletedEvent(id));
    }

    @EventSourcingHandler
    public void on(BeneficiaryCreatedEvent evt) {
        this.id = evt.id();
        this.deleted = false;
    }

    @EventSourcingHandler
    public void on(BeneficiaryDeletedEvent evt) {
        this.deleted = true;
    }

    // ------------------------------------------------------------------ règles métier

    private void ensureNotDeleted() {
        if (deleted) {
            throw new IllegalStateException("Le bénéficiaire " + id + " a été supprimé");
        }
    }

    private void checkBusinessRules(String nom, String prenom, String rib, PersonType type) {
        if (nom == null || nom.isBlank()) throw new IllegalArgumentException("Le nom est obligatoire");
        if (prenom == null || prenom.isBlank()) throw new IllegalArgumentException("Le prénom est obligatoire");
        if (type == null) throw new IllegalArgumentException("Le type de personne (PHYSIQUE ou MORALE) est obligatoire");
        if (!callRibValidationService(rib)) {
            throw new IllegalArgumentException("RIB invalide : " + rib);
        }
    }

    /**
     * Simule la réponse du service REST de validation de RIB (POC).
     * Règles : 24 chiffres, clé de contrôle (2 derniers chiffres) valide :
     * (N22 * 100 + clé) modulo 97 == 0.
     */
    private boolean callRibValidationService(String rib) {
        if (rib == null || !rib.matches("\\d{24}")) {
            return false;
        }
        BigInteger n22 = new BigInteger(rib.substring(0, 22));
        BigInteger full = n22.multiply(BigInteger.valueOf(100)).add(new BigInteger(rib.substring(22)));
        return full.mod(BigInteger.valueOf(97)).signum() == 0;
    }
}
