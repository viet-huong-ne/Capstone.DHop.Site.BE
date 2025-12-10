package capstone.dhop.site.mapper;

import capstone.dhop.site.dto.response.choreographer.ChoreographerDetailResponse;
import capstone.dhop.site.dto.response.choreographer.ChoreographerResponse;
import capstone.dhop.site.model.Choreography;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class ChoreographerMapper {
    public static ChoreographerDetailResponse buildChoreographerDetailResponse(Choreography choreography) {
        return ChoreographerDetailResponse.builder()
                .choreographyId(choreography.getId())
                .about(choreography.getAbout())
                .price(choreography.getPrice())
                .yearExperience(choreography.getYearExperience())
                .nickname(choreography.getNickName())
                .bankAccount(choreography.getBankAccount())
                .businessLicense(choreography.getBusinessLicense())
                .identificationDocument(choreography.getIdentificationDocument())
                .area(choreography.getAreas().stream().map(AreaMapper::from).collect(Collectors.toSet()))
                .danceType(choreography.getDanceTypes().stream()
                        .map(DanceTypeMapper::build)
                        .collect(Collectors.toSet()))
                .phone(choreography.getUser().getPhone())
                .email(choreography.getUser().getEmail())
                .avatar(choreography.getUser().getAvatar())
                .userUUID(choreography.getUser().getUserUUID())
                .name(choreography.getUser().getName())
                .userId(choreography.getUser().getId())
                .profiles(null)
                .bankAccountName(choreography.getBankAccountName())
                .bankName(choreography.getBankName())
                .build();
    }

    public static ChoreographerResponse choreographerResponse(Choreography choreography) {
        return ChoreographerResponse.builder()
                .id(choreography.getId())
                .nickname(choreography.getNickName())
                .about(choreography.getAbout())
                .price(choreography.getPrice())
                .yearExperience(choreography.getYearExperience())
                .status(choreography.getStatus().getStatusName())
                .bankAccount(choreography.getBankAccount())
                .businessLicense(choreography.getBusinessLicense())
                .build();
    }
}
