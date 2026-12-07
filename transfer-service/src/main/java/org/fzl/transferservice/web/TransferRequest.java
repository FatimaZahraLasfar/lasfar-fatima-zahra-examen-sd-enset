package org.fzl.transferservice.web;

import java.math.BigDecimal;
import org.fzl.transferservice.api.TransferType;

public record TransferRequest(String beneficiaryId, String sourceRib, BigDecimal amount,
                              String description, TransferType type) {}
