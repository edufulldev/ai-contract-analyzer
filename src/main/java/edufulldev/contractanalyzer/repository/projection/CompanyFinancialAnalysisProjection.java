package edufulldev.contractanalyzer.repository.projection;

import java.math.BigDecimal;
import java.util.UUID;

public interface CompanyFinancialAnalysisProjection {

    UUID getCompanyId();

    String getCompanyName();

    Integer getTotalContracts();

    BigDecimal getTotalValue();
    BigDecimal getActiveValue();
    BigDecimal getTotalValuePercentage();
    BigDecimal getActiveValuePercentage();
}
