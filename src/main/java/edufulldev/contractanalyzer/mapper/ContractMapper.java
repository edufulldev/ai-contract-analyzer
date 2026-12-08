package edufulldev.contractanalyzer.mapper;

import edufulldev.contractanalyzer.domain.entity.Contract;
import edufulldev.contractanalyzer.dto.contract.ContractResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface ContractMapper {

    @Mapping(source = "company.id", target = "companyId")
    @Mapping(source = "company.name", target = "companyName")
    ContractResponse toResponse(Contract contract);

    List<ContractResponse> toResponseList(
            List<Contract> contracts
    );
}
