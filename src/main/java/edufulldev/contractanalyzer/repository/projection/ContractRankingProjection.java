package edufulldev.contractanalyzer.repository.projection;

import java.math.BigDecimal;
import java.util.UUID;

public interface ContractRankingProjection {

    UUID getContractId();
    String getContractTitle();
    UUID getCompanyId();
    String getCompanyName();
    BigDecimal getContractValue();
    String getStatus();
    Long getRowNumber();
    Long getGlobalRank();
    Long getDenseRank();
    Long getCompanyRank();
    BigDecimal getCompanyTotalValue();
    BigDecimal getCompanyAverageValue();
    BigDecimal getAccumulatedValue();
}
