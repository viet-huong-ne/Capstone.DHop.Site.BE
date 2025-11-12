package capstone.dhop.site.mapper;

import capstone.dhop.site.dto.response.dancer.DancerDetailResponse;
import capstone.dhop.site.model.Dancer;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class DancerMapper {
    public static DancerDetailResponse buildDancerResponse(Dancer dancer) {
        return DancerDetailResponse.builder()
                .dancerId(dancer.getId())
                .about(dancer.getAbout())
                .danceGroupName(dancer.getDanceCrewName())
                .teamSize(dancer.getTeamSize())
                .bankAccount(dancer.getBankAccount())
                .businessLicense(dancer.getBusinessLicense())
                .price(dancer.getPrice())
                .yearExperience(dancer.getYearExperience())
                .area(dancer.getAreas().stream().map(AreaMapper::from).collect(Collectors.toSet()))
                .danceType(dancer.getDanceTypes().stream()
                        .map(DanceTypeMapper::build)
                        .collect(Collectors.toSet()))
                .build();
    }
}
