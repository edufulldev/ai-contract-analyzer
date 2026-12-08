package edufulldev.contractanalyzer.repository.projection;

import java.time.LocalDateTime;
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

    LocalDateTime getLastAnalysisAt();
}
