package edufulldev.contractanalyzer.repository;

import edufulldev.contractanalyzer.domain.entity.Company;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CompanyRepository extends JpaRepository<Company, UUID> {

    Optional<Company> findByDocument(String document);
    List<Company> findByEmail(String email);

    boolean existsByDocument(String document);
    boolean existsByEmail(String email);

    Page<Company> findByNameContainingIgnoreCase(
            String name,
            Pageable pageable
    );
}
