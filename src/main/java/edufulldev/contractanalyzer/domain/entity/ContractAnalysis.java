package edufulldev.contractanalyzer.domain.entity;

import edufulldev.contractanalyzer.domain.enums.RiskLevel;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Nationalized;

import java.time.Instant;
import java.util.UUID;

@Getter
@Entity
@Table(name = "contract_analyses", schema = "contract_analyzer")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ContractAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "contract_id", nullable = false)
    private Contract contract;

    @Nationalized
    @Column(name = "summary", nullable = false,
            columnDefinition = "NVARCHAR(MAX)")
    private String summary;

    @Enumerated(EnumType.STRING)
    @Column(name = "risk_level", nullable = false, length = 10)
    private RiskLevel riskLevel;

    @Nationalized
    @Column(name = "identified_risks",
            columnDefinition = "NVARCHAR(MAX)")
    private String identifiedRisks;

    @Nationalized
    @Column(name = "recommendations",
            columnDefinition = "NVARCHAR(MAX)")
    private String recommendations;

    @Column(name = "model_name", nullable = false, length = 100)
    private String modelName;

    @Column(name = "created_at", nullable = false,
            updatable = false, columnDefinition = "DATETIME2(3)")
    private Instant createdAt;

    public ContractAnalysis(
            Contract contract,
            String summary,
            RiskLevel riskLevel,
            String identifiedRisks,
            String recommendations,
            String modelName
    ) {
        this.contract = contract;
        this.summary = summary;
        this.riskLevel = riskLevel;
        this.identifiedRisks = identifiedRisks;
        this.recommendations = recommendations;
        this.modelName = modelName;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = Instant.now();
    }
}