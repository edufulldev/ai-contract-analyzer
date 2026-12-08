package edufulldev.contractanalyzer.repository;

import edufulldev.contractanalyzer.domain.entity.ContractAnalysis;
import edufulldev.contractanalyzer.domain.enums.RiskLevel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ContractAnalysisRepository extends JpaRepository<ContractAnalysis, UUID> {

    Page<ContractAnalysis> findByContract_Id(
            UUID contractId,
            Pageable pageable
    );
    Optional<ContractAnalysis>
    findFirstByContract_IdOrderByCreatedAtDesc(
            UUID contractId
    );
    Page<ContractAnalysis> findByRiskLevel(
            RiskLevel riskLevel,
            Pageable pageable
    );
    long countByRiskLevel(RiskLevel riskLevel);
    long countByContract_Id(UUID contractId);
    boolean existsByContract_Id(UUID contractId);

    @Query("""
            SELECT a FROM ContractAnalysis a
            WHERE a.contract.company.id = :companyId
            AND a.riskLevel = :riskLevel
            ORDER BY a.createdAt DESC
            """)
    List<ContractAnalysis> findByCompanyAndRiskLevel(
            @Param("companyId") UUID companyId,
            @Param("riskLevel") RiskLevel riskLevel
    );
}
