package edufulldev.contractanalyzer.service;

import edufulldev.contractanalyzer.domain.enums.RiskLevel;
import edufulldev.contractanalyzer.dto.analysis.ContractAnalysisResponse;
import edufulldev.contractanalyzer.exception.ResourceNotFoundException;
import edufulldev.contractanalyzer.mapper.ContractAnalysisMapper;
import edufulldev.contractanalyzer.repository.ContractAnalysisRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import edufulldev.contractanalyzer.domain.entity.Contract;
import edufulldev.contractanalyzer.domain.entity.ContractAnalysis;
import edufulldev.contractanalyzer.dto.ia.AiContractAnalysisResponse;
import edufulldev.contractanalyzer.repository.ContractRepository;
import org.springframework.transaction.annotation.Propagation;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ContractAnalysisService {

    private final ContractAnalysisRepository analysisRepository;
    private final ContractAnalysisMapper analysisMapper;
    private final ContractRepository contractRepository;
    private final ContractAiService contractAiService;

    public ContractAnalysisResponse findById(UUID id) {

        return analysisRepository.findById(id)
                .map(analysisMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Analysis not found with ID: " + id
                ));
    }

    public Page<ContractAnalysisResponse> findAll(Pageable pageable) {

        return analysisRepository.findAll(pageable)
                .map(analysisMapper::toResponse);
    }

    public Page<ContractAnalysisResponse> findByContract(UUID contractId, Pageable pageable) {

        return analysisRepository
                .findByContract_Id(contractId, pageable)
                .map(analysisMapper::toResponse);
    }

    public ContractAnalysisResponse findLatestByContract(UUID contractId) {

        return analysisRepository
                .findFirstByContract_IdOrderByCreatedAtDesc(contractId)
                .map(analysisMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No analysis found for contract: " + contractId
                ));
    }

    public Page<ContractAnalysisResponse> findByRiskLevel(RiskLevel riskLevel, Pageable pageable) {

        return analysisRepository
                .findByRiskLevel(riskLevel, pageable)
                .map(analysisMapper::toResponse);
    }

    public List<ContractAnalysisResponse> findByCompanyAndRiskLevel(UUID companyId, RiskLevel riskLevel) {

        return analysisMapper.toResponseList(
                analysisRepository.findByCompanyAndRiskLevel(
                        companyId,
                        riskLevel
                )
        );
    }

    public long countByRiskLevel(RiskLevel riskLevel) {

        return analysisRepository.countByRiskLevel(riskLevel);
    }

    public long countByContract(UUID contractId) {

        return analysisRepository.countByContract_Id(contractId);
    }

    public boolean existsByContract(UUID contractId) {

        return analysisRepository.existsByContract_Id(contractId);
    }
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public ContractAnalysisResponse analyzeContract(UUID contractId) {

        log.info("Requesting AI analysis for contract: {}", contractId);

        Contract contract = contractRepository.findById(contractId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Contract not found: " + contractId
                ));

        AiContractAnalysisResponse aiResponse =
                contractAiService.analyze(contract);

        ContractAnalysis analysis = new ContractAnalysis(
                contract,
                aiResponse.summary(),
                aiResponse.riskLevel(),
                aiResponse.identifiedRisks(),
                aiResponse.recommendations(),
                contractAiService.getModelName()
        );

        ContractAnalysis savedAnalysis =
                analysisRepository.save(analysis);

        log.info(
                "Contract analysis persisted. Analysis ID: {}, Contract ID: {}, Risk: {}",
                savedAnalysis.getId(),
                contractId,
                savedAnalysis.getRiskLevel()
        );

        return analysisMapper.toResponse(savedAnalysis);
    }
}