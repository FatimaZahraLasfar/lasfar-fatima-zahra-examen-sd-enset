package org.fzl.beneficiaryservice.api;

public final class BeneficiaryEvents {
    private BeneficiaryEvents() {}

    public record BeneficiaryCreatedEvent(String id, String nom, String prenom, String rib, PersonType type) {}

    public record BeneficiaryUpdatedEvent(String id, String nom, String prenom, String rib, PersonType type) {}

    public record BeneficiaryDeletedEvent(String id) {}
}
