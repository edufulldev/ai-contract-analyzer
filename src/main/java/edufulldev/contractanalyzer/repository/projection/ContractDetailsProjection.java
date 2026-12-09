package edufulldev.contractanalyzer.repository.projection;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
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

    @JsonIgnore
    String getCreatedAtUtc();

    @JsonIgnore
    String getUpdatedAtUtc();

    default Instant getCreatedAt() {

        String value = getCreatedAtUtc();

        return value == null
                ? null
                : Instant.parse(value);
    }

    default Instant getUpdatedAt() {

        String value = getUpdatedAtUtc();

        return value == null
                ? null
                : Instant.parse(value);
    }
}