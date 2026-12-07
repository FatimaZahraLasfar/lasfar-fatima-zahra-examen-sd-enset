package org.fzl.beneficiaryservice.web;

import org.fzl.beneficiaryservice.api.PersonType;

public record BeneficiaryRequest(String nom, String prenom, String rib, PersonType type) {}
