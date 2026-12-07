package org.fzl.beneficiaryservice.api;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

public final class BeneficiaryCommands {
    private BeneficiaryCommands() {}

    public record CreateBeneficiaryCommand(@TargetAggregateIdentifier String id, String nom, String prenom,
                                           String rib, PersonType type) {}

    public record UpdateBeneficiaryCommand(@TargetAggregateIdentifier String id, String nom, String prenom,
                                           String rib, PersonType type) {}

    public record DeleteBeneficiaryCommand(@TargetAggregateIdentifier String id) {}
}
