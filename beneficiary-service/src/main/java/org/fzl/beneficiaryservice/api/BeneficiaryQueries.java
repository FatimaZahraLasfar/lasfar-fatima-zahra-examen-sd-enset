package org.fzl.beneficiaryservice.api;

public final class BeneficiaryQueries {
    private BeneficiaryQueries() {}

    /** keyword = filtre optionnel sur nom / prénom / RIB (null = tout) */
    public record FindBeneficiariesQuery(String keyword) {}

    public record FindBeneficiaryByIdQuery(String id) {}
}
