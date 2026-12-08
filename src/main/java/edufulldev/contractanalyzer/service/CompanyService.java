package edufulldev.contractanalyzer.service;

import edufulldev.contractanalyzer.domain.entity.Company;
import edufulldev.contractanalyzer.dto.company.CompanyRequest;
import edufulldev.contractanalyzer.dto.company.CompanyResponse;
import edufulldev.contractanalyzer.dto.company.CompanyUpdateRequest;
import edufulldev.contractanalyzer.exception.DuplicateResourceException;
import edufulldev.contractanalyzer.exception.ResourceNotFoundException;
import edufulldev.contractanalyzer.mapper.CompanyMapper;
import edufulldev.contractanalyzer.repository.CompanyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CompanyService {

    private final CompanyRepository companyRepository;
    private final CompanyMapper companyMapper;

    @Transactional
    public CompanyResponse create(CompanyRequest request) {

        if (companyRepository.existsByDocument(request.document())) {
            throw new DuplicateResourceException(
                    "Company already exists with document: "
                            + request.document()
            );
        }

        Company company = new Company(
                request.name(),
                request.document(),
                request.email()
        );

        Company savedCompany = companyRepository.save(company);
        log.info("Company created. ID: {}", savedCompany.getId());

        return companyMapper.toResponse(savedCompany);
    }

    public CompanyResponse findById(UUID id) {

        return companyMapper.toResponse(findCompanyOrThrow(id));
    }

    public Page<CompanyResponse> findAll(Pageable pageable) {

        return companyRepository.findAll(pageable)
                .map(companyMapper::toResponse);
    }

    public CompanyResponse findByDocument(String document) {

        return companyRepository.findByDocument(document)
                .map(companyMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Company not found with document: " + document
                ));
    }

    public Page<CompanyResponse> searchByName(
            String name,
            Pageable pageable
    ) {

        return companyRepository
                .findByNameContainingIgnoreCase(name, pageable)
                .map(companyMapper::toResponse);
    }

    @Transactional
    public CompanyResponse update(
            UUID id,
            CompanyUpdateRequest request
    ) {

        Company company = findCompanyOrThrow(id);

        company.update(
                request.name(),
                request.email()
        );

        log.info("Company updated. ID: {}", id);

        return companyMapper.toResponse(company);
    }

    private Company findCompanyOrThrow(UUID id) {

        return companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Company not found with ID: " + id
                ));
    }
}