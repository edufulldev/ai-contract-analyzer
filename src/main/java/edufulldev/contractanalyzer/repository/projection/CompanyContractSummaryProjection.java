package edufulldev.contractanalyzer.repository.projection;

import java.math.BigDecimal;
import java.util.UUID;

public interface CompanyContractSummaryProjection {

    UUID getCompanyId();

    String getCompanyName();
    String getCompanyDocument();

    Integer getTotalContracts();
    Integer getDraftContracts();
    Integer getActiveContracts();
    Integer getExpiredContracts();
    Integer getCancelledContracts();

    BigDecimal getTotalContractValue();
    BigDecimal getActiveContractValue();

}
