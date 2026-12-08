package edufulldev.contractanalyzer.repository.projection;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public interface ContractDetailsProjection {

    UUID getContractId();
    String getTitle();
    String getDescription();
    BigDecimal getContractValue();
    String getStatus();
    LocalDate getStartDate();
    LocalDate getEndDate();
    UUID getCompanyId();
    String getCompanyName();
    String getCompanyDocument();
    Integer getDaysUntilExpiration();
    LocalDateTime getCreatedAt();
    LocalDateTime getUpdatedAt();
}
