package edufulldev.contractanalyzer.service;

import edufulldev.contractanalyzer.domain.entity.Company;
import edufulldev.contractanalyzer.domain.entity.Contract;
import edufulldev.contractanalyzer.domain.enums.ContractStatus;
import edufulldev.contractanalyzer.dto.contract.ContractRequest;
import edufulldev.contractanalyzer.dto.contract.ContractResponse;
import edufulldev.contractanalyzer.dto.contract.ContractUpdateRequest;
import edufulldev.contractanalyzer.exception.BusinessRuleException;
import edufulldev.contractanalyzer.exception.ResourceNotFoundException;
import edufulldev.contractanalyzer.mapper.ContractMapper;
import edufulldev.contractanalyzer.repository.CompanyRepository;
import edufulldev.contractanalyzer.repository.ContractRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ContractService {

    private final ContractRepository contractRepository;
    private final CompanyRepository companyRepository;
    private final ContractMapper contractMapper;

    @Transactional
    public ContractResponse create(ContractRequest request) {

        Company company = companyRepository
                .findById(request.companyId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Company not found with ID: "
                                + request.companyId()
                ));

        Contract contract = new Contract(
                company,
                request.title(),
                request.description(),
                request.content(),
                request.contractValue(),
                request.startDate(),
                request.endDate()
        );

        Contract savedContract = contractRepository.save(contract);
        log.info("Contract created. ID: {}", savedContract.getId());

        return contractMapper.toResponse(savedContract);
    }

    public ContractResponse findById(UUID id) {
        return contractMapper.toResponse(findContractOrThrow(id));
    }

    public Page<ContractResponse> findAll(Pageable pageable) {

        return contractRepository.findAll(pageable)
                .map(contractMapper::toResponse);
    }

    public Page<ContractResponse> findByCompany(UUID companyId, Pageable pageable) {

        return contractRepository
                .findByCompany_Id(companyId, pageable)
                .map(contractMapper::toResponse);
    }

    public Page<ContractResponse> findByStatus(ContractStatus status, Pageable pageable) {

        return contractRepository
                .findByStatus(status, pageable)
                .map(contractMapper::toResponse);
    }

    public Page<ContractResponse> searchByTitle(String title, Pageable pageable) {

        return contractRepository
                .findByTitleContainingIgnoreCase(title, pageable)
                .map(contractMapper::toResponse);
    }

    @Transactional
    public ContractResponse update(UUID id, ContractUpdateRequest request) {

        Contract contract = findContractOrThrow(id);

        contract.update(
                request.title(),
                request.description(),
                request.content(),
                request.contractValue(),
                request.startDate(),
                request.endDate()
        );

        contractRepository.flush();
        log.info("Contract updated. ID: {}", id);

        return contractMapper.toResponse(contract);
    }

    @Transactional
    public ContractResponse activate(UUID id) {

        Contract contract = findContractOrThrow(id);
        contract.activate();
        contractRepository.flush();
        log.info("Contract activated. ID: {}", id);

        return contractMapper.toResponse(contract);
    }

    @Transactional
    public ContractResponse cancel(UUID id) {

        Contract contract = findContractOrThrow(id);
        contract.cancel();
        contractRepository.flush();

        log.info("Contract cancelled. ID: {}", id);

        return contractMapper.toResponse(contract);
    }

    @Transactional
    public ContractResponse expire(UUID id) {

        Contract contract = findContractOrThrow(id);
        contract.expire();
        contractRepository.flush();

        log.info("Contract expired. ID: {}", id);

        return contractMapper.toResponse(contract);
    }

    public List<ContractResponse> findExpiredContracts() {

        return contractMapper.toResponseList(
                contractRepository.findExpiredContracts(
                        ContractStatus.ACTIVE,
                        LocalDate.now(ZoneOffset.UTC)
                )
        );
    }

    public List<ContractResponse> findExpiringInDays(int days) {

        if (days < 0) {
            throw new BusinessRuleException("Days cannot be negative");
        }

        return contractMapper.toResponseList(contractRepository.findContractsExpiringInDays(days));
    }

    public long countByStatus(ContractStatus status) {

        return contractRepository.countByStatus(status);
    }

    public BigDecimal sumValueByStatus(ContractStatus status) {

        return contractRepository.sumContractValueByStatus(status);
    }

    private Contract findContractOrThrow(UUID id) {

        return contractRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Contract not found with ID: " + id
                ));
    }
}