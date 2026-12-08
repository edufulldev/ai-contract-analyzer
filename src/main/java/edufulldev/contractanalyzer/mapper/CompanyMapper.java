package edufulldev.contractanalyzer.mapper;

import edufulldev.contractanalyzer.domain.entity.Company;
import edufulldev.contractanalyzer.dto.company.CompanyResponse;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface CompanyMapper {

    CompanyResponse toResponse(Company company);

    List<CompanyResponse> toResponseList(
            List<Company> companies
    );
}
