package edufulldev.contractanalyzer.mapper;

import edufulldev.contractanalyzer.domain.entity.ContractAnalysis;
import edufulldev.contractanalyzer.dto.analysis.ContractAnalysisResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface ContractAnalysisMapper {

    @Mapping(source = "contract.id", target = "contractId")
    ContractAnalysisResponse toResponse(
            ContractAnalysis analysis
    );

    List<ContractAnalysisResponse> toResponseList(
            List<ContractAnalysis> analyses
    );
}
