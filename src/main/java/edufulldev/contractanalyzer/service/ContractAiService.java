package edufulldev.contractanalyzer.service;

import edufulldev.contractanalyzer.domain.entity.Contract;
import edufulldev.contractanalyzer.dto.ia.AiContractAnalysisResponse;
import edufulldev.contractanalyzer.exception.AiIntegrationException;
import edufulldev.contractanalyzer.exception.AiInvalidResponseException;
import edufulldev.contractanalyzer.exception.BusinessRuleException;
import edufulldev.contractanalyzer.metrics.ContractAiMetrics;
import io.micrometer.core.instrument.Timer;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;

import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class ContractAiService {

    private static final int MAX_CONTENT_LENGTH = 10000;

    private final ChatClient chatClient;
    private final Validator validator;
    private final ContractAiMetrics metrics;

    @Value("classpath:prompts/contract-analysis-system.st")
    private Resource systemPrompt;

    @Value("classpath:prompts/contract-analysis-user.st")
    private Resource userPrompt;

    @Value("${spring.ai.ollama.chat.options.model}")
    private String modelName;

    public AiContractAnalysisResponse analyze(Contract contract) {

        metrics.incrementRequests();

        Timer.Sample sample = metrics.startTimer();

        try {

            validateContractContent(contract.getContent());

            log.info(
                    "Starting AI analysis for contract: {} using model: {}",
                    contract.getId(),
                    modelName
            );

            AiContractAnalysisResponse response =
                    executeAiAnalysis(contract);

            validateResponse(response);

            metrics.incrementSuccess();
            metrics.incrementRisk(response.riskLevel());

            log.info(
                    "AI analysis completed. Contract: {}, risk: {}",
                    contract.getId(),
                    response.riskLevel()
            );

            return response;

        } catch (RuntimeException ex) {

            metrics.incrementErrors();

            log.warn(
                    "AI analysis failed. Contract: {}, errorType: {}",
                    contract.getId(),
                    ex.getClass().getSimpleName()
            );

            throw ex;

        } finally {

            metrics.stopTimer(sample);
        }
    }

    private AiContractAnalysisResponse executeAiAnalysis(
            Contract contract
    ) {

        try {

            return chatClient
                    .prompt()
                    .system(systemPrompt)
                    .user(user -> user
                            .text(userPrompt)
                            .param("title", contract.getTitle())
                            .param("description", Objects.toString(
                                    contract.getDescription(),
                                    "Não informada"
                            ))
                            .param("contractValue",
                                    contract.getContractValue().toPlainString())
                            .param("startDate",
                                    contract.getStartDate().toString())
                            .param("endDate",
                                    contract.getEndDate().toString())
                            .param("content", contract.getContent())
                    )
                    .call()
                    .entity(AiContractAnalysisResponse.class);

        } catch (RestClientException ex) {

            log.error(
                    "Communication error with Ollama. Error type: {}",
                    ex.getClass().getSimpleName()
            );

            throw new AiIntegrationException(
                    "Failed to communicate with the AI provider",
                    ex
            );

        } catch (RuntimeException ex) {

            log.error(
                    "Error processing AI analysis. Error type: {}",
                    ex.getClass().getSimpleName()
            );

            throw new AiIntegrationException(
                    "Failed to process AI analysis",
                    ex
            );
        }
    }

    private void validateContractContent(String content) {

        if (content == null || content.isBlank()) {

            throw new BusinessRuleException(
                    "Contract content cannot be empty"
            );
        }

        if (content.length() > MAX_CONTENT_LENGTH) {

            throw new BusinessRuleException(
                    "Contract content exceeds the maximum supported length"
            );
        }
    }

    private void validateResponse(
            AiContractAnalysisResponse response
    ) {

        if (response == null) {

            throw new AiInvalidResponseException(
                    "AI returned an empty response"
            );
        }

        var violations = validator.validate(response);

        if (!violations.isEmpty()) {

            String errors = violations.stream()
                    .map(violation ->
                            violation.getPropertyPath()
                                    + ": "
                                    + violation.getMessage())
                    .sorted()
                    .reduce((first, second) ->
                            first + "; " + second)
                    .orElse("Invalid AI response");

            throw new AiInvalidResponseException(
                    "AI response validation failed: " + errors
            );
        }
    }

    public String getModelName() {
        return modelName;
    }
}