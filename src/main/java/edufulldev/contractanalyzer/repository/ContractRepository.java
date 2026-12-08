package edufulldev.contractanalyzer.repository;

import edufulldev.contractanalyzer.domain.entity.Contract;
import edufulldev.contractanalyzer.domain.enums.ContractStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface ContractRepository extends JpaRepository<Contract, UUID> {

    Page<Contract> findByCompany_Id(
            UUID companyId,
            Pageable pageable
    );
    Page<Contract> findByStatus(
            ContractStatus status,
            Pageable pageable
    );
    Page<Contract> findByTitleContainingIgnoreCase(
            String title,
            Pageable pageable
    );
    long countByStatus(ContractStatus status);

    boolean existsByCompany_Id(UUID companyId);

    @Query("""
            SELECT c
            FROM Contract c
            WHERE c.status = :status
            AND c.endDate < :date
            """)
    List<Contract> findExpiredContracts(
            @Param("status") ContractStatus status,
            @Param("date") LocalDate date
    );
    @Query("""
            SELECT c
            FROM Contract c
            WHERE c.status = :status
            AND c.endDate BETWEEN :startDate AND :endDate
            ORDER BY c.endDate ASC
            """)
    List<Contract> findContractsExpiringBetween(
            @Param("status") ContractStatus status,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
    @Query("""
            SELECT COALESCE(SUM(c.contractValue), 0)
            FROM Contract c
            WHERE c.status = :status
            """)
    BigDecimal sumContractValueByStatus(
            @Param("status") ContractStatus status
    );

    @Query(value = """
            SELECT *
            FROM contract_analyzer.contracts
            WHERE status = 'ACTIVE'
            AND end_date >= CAST(SYSUTCDATETIME() AS DATE)
            AND end_date <= DATEADD(
                DAY,
                :days,
                CAST(SYSUTCDATETIME() AS DATE)
            )
            ORDER BY end_date ASC
            """, nativeQuery = true)
    List<Contract> findContractsExpiringInDays(
            @Param("days") int days
    );

}
