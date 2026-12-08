package edufulldev.contractanalyzer.domain.entity;

import edufulldev.contractanalyzer.domain.enums.ContractStatus;
import edufulldev.contractanalyzer.exception.BusinessRuleException;
import edufulldev.contractanalyzer.exception.InvalidStatusTransitionException;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Nationalized;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Entity
@Table(name = "contracts", schema = "contract_analyzer")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Contract {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @Nationalized
    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Nationalized
    @Column(name = "description", length = 500)
    private String description;

    @Nationalized
    @Column(name = "content", nullable = false,
            columnDefinition = "NVARCHAR(MAX)")
    private String content;

    @Column(name = "contract_value", nullable = false,
            precision = 19, scale = 2)
    private BigDecimal contractValue;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ContractStatus status;

    @Column(name = "created_at", nullable = false,
            updatable = false, columnDefinition = "DATETIME2(3)")
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false,
            columnDefinition = "DATETIME2(3)")
    private Instant updatedAt;

    @OneToMany(mappedBy = "contract", fetch = FetchType.LAZY)
    private List<ContractAnalysis> analyses = new ArrayList<>();

    public Contract(
            Company company,
            String title,
            String description,
            String content,
            BigDecimal contractValue,
            LocalDate startDate,
            LocalDate endDate
    ) {

        validateDates(startDate, endDate);
        validateValue(contractValue);

        this.company = company;
        this.title = title;
        this.description = description;
        this.content = content;
        this.contractValue = contractValue;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = ContractStatus.DRAFT;
    }

    public void update(
            String title,
            String description,
            String content,
            BigDecimal contractValue,
            LocalDate startDate,
            LocalDate endDate
    ) {

        if (status == ContractStatus.CANCELLED
                || status == ContractStatus.EXPIRED) {

            throw new InvalidStatusTransitionException(
                    "Contract cannot be updated in its current status: "
                            + status
            );
        }

        validateDates(startDate, endDate);
        validateValue(contractValue);

        this.title = title;
        this.description = description;
        this.content = content;
        this.contractValue = contractValue;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public void activate() {

        if (status != ContractStatus.DRAFT) {
            throw new InvalidStatusTransitionException(
                    "Only draft contracts can be activated. Current status: "
                            + status
            );
        }

        if (isExpired()) {
            throw new InvalidStatusTransitionException(
                    "Expired contracts cannot be activated"
            );
        }

        this.status = ContractStatus.ACTIVE;
    }

    public void cancel() {

        if (status != ContractStatus.DRAFT
                && status != ContractStatus.ACTIVE) {

            throw new InvalidStatusTransitionException(
                    "Contract cannot be cancelled in its current status: "
                            + status
            );
        }

        this.status = ContractStatus.CANCELLED;
    }

    public void expire() {

        if (status != ContractStatus.ACTIVE) {
            throw new InvalidStatusTransitionException(
                    "Only active contracts can expire. Current status: "
                            + status
            );
        }

        if (!isExpired()) {
            throw new InvalidStatusTransitionException(
                    "Contract has not expired yet"
            );
        }

        this.status = ContractStatus.EXPIRED;
    }

    public boolean isExpired() {

        return endDate.isBefore(
                LocalDate.now(ZoneOffset.UTC)
        );
    }

    private void validateDates(
            LocalDate startDate,
            LocalDate endDate
    ) {

        if (startDate == null || endDate == null) {
            throw new BusinessRuleException(
                    "Contract dates are required"
            );
        }

        if (endDate.isBefore(startDate)) {
            throw new BusinessRuleException(
                    "End date cannot be before start date"
            );
        }
    }

    private void validateValue(BigDecimal value) {

        if (value == null || value.signum() < 0) {
            throw new BusinessRuleException(
                    "Contract value cannot be null or negative"
            );
        }
    }

    @PrePersist
    protected void onCreate() {

        Instant now = Instant.now();

        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {

        this.updatedAt = Instant.now();
    }
}