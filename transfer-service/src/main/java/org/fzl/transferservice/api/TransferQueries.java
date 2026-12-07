package org.fzl.transferservice.api;

public final class TransferQueries {
    private TransferQueries() {}

    /** Filtres optionnels (null = pas de filtre). */
    public record FindTransfersQuery(String beneficiaryId, TransferStatus status) {}

    public record FindTransferByIdQuery(String id) {}
}
