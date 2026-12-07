package org.fzl.beneficiaryservice.web;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.fzl.beneficiaryservice.query.BeneficiaryEntity;
import org.fzl.beneficiaryservice.query.BeneficiaryRepository;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

/** Outils MCP exposés au chatbot : uniquement la partie LECTURE. */
@Configuration
public class BeneficiaryMcpTools {

    @Bean
    ToolCallbackProvider beneficiaryTools(BeneficiaryTools tools) {
        return MethodToolCallbackProvider.builder().toolObjects(tools).build();
    }

    @Component
    @RequiredArgsConstructor
    public static class BeneficiaryTools {
        private final BeneficiaryRepository repository;

        @Tool(description = "Liste les bénéficiaires de la banque. Filtre optionnel par nom, prénom ou RIB.")
        public List<BeneficiaryEntity> listBeneficiaries(
                @ToolParam(description = "Mot-clé de recherche (nom, prénom ou RIB)", required = false) String keyword) {
            if (keyword == null || keyword.isBlank()) return repository.findAll();
            return repository.search(keyword);
        }

        @Tool(description = "Retourne un bénéficiaire à partir de son identifiant.")
        public BeneficiaryEntity getBeneficiary(@ToolParam(description = "Identifiant du bénéficiaire") String id) {
            return repository.findById(id).orElse(null);
        }
    }
}
