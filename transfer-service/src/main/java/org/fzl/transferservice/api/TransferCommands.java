package org.fzl.transferservice.api;

import java.math.BigDecimal;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

public final class TransferCommands {
    private TransferCommands() {}

    public record CreateTransferCommand(@TargetAggregateIdentifier String id, String beneficiaryId, String sourceRib,
                                        BigDecimal amount, String description, TransferType type) {}

    public record ExecuteTransferCommand(@TargetAggregateIdentifier String id) {}

    public record RejectTransferCommand(@TargetAggregateIdentifier String id, String reason) {}

    public record CancelTransferCommand(@TargetAggregateIdentifier String id) {}
}
