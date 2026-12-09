package edufulldev.contractanalyzer.repository.projection;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.time.Instant;
import java.util.UUID;

public interface ContractRiskSummaryProjection {

    UUID getContractId();

    String getContractTitle();
    String getContractStatus();
    String getCompanyName();

    Integer getTotalAnalyses();
    Integer getLowRiskAnalyses();
    Integer getMediumRiskAnalyses();
    Integer getHighRiskAnalyses();

    @JsonIgnore
    String getLastAnalysisAtUtc();

    default Instant getLastAnalysisAt() {

        String value = getLastAnalysisAtUtc();

        return value == null
                ? null
                : Instant.parse(value);
    }
}