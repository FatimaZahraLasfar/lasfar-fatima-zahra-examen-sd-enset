package org.fzl.transferservice.web;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.fzl.transferservice.api.TransferStatus;
import org.fzl.transferservice.query.TransferEntity;
import org.fzl.transferservice.query.TransferRepository;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

/** Outils MCP exposés au chatbot : uniquement la partie LECTURE. */
@Configuration
public class TransferMcpTools {

    @Bean
    ToolCallbackProvider transferTools(TransferTools tools) {
        return MethodToolCallbackProvider.builder().toolObjects(tools).build();
    }

    @Component
    @RequiredArgsConstructor
    public static class TransferTools {
        private final TransferRepository repository;

        @Tool(description = "Liste les virements bancaires. Filtres optionnels : identifiant du bénéficiaire et état (PENDING, EXECUTED, REJECTED, CANCELED).")
        public List<TransferEntity> listTransfers(
                @ToolParam(description = "Identifiant du bénéficiaire", required = false) String beneficiaryId,
                @ToolParam(description = "État du virement : PENDING, EXECUTED, REJECTED ou CANCELED", required = false) String status) {
            TransferStatus s = (status == null || status.isBlank()) ? null : TransferStatus.valueOf(status.toUpperCase());
            String b = (beneficiaryId == null || beneficiaryId.isBlank()) ? null : beneficiaryId;
            return repository.search(b, s);
        }

        @Tool(description = "Retourne le détail d'un virement à partir de son identifiant.")
        public TransferEntity getTransfer(@ToolParam(description = "Identifiant du virement") String id) {
            return repository.findById(id).orElse(null);
        }
    }
}
