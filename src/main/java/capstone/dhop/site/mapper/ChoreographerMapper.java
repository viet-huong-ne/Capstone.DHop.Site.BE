package capstone.dhop.site.mapper;

import capstone.dhop.site.dto.response.choreographer.ChoreographerDetailResponse;
import capstone.dhop.site.dto.response.choreographer.ChoreographerResponse;
import capstone.dhop.site.model.Choreography;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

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

    public static ChoreographerResponse toResponse(Choreography c) {
        if (c == null) return null;

        var u = c.getUser();

        return ChoreographerResponse.builder()
                .choreographyId(c.getId())
                .about(c.getAbout())
                .price(c.getPrice())
                .yearExperience(c.getYearExperience())
                .nickname(c.getNickName())
                .bankAccount(c.getBankAccount())
                .businessLicense(c.getBusinessLicense())
                .identificationDocument(c.getIdentificationDocument())
                .area(c.getAreas().stream()
                        .map(AreaMapper::from)
                        .collect(Collectors.toSet()))

                .danceType(c.getDanceTypes().stream()
                        .map(DanceTypeMapper::build)
                        .collect(Collectors.toSet()))

                .avatar(u != null ? u.getAvatar() : null)
                .name(u != null ? u.getName() : null)
                .phone(u != null ? u.getPhone() : null)
                .email(u != null ? u.getEmail() : null)
                .userUUID(u != null ? u.getUserUUID() : null)

                .performances(c.getPerformances().stream()
                        .map(PerformanceMapper::from)
                        .collect(Collectors.toList()))

                .profiles(c.getProfiles().stream()
                        .map(ChoreographerProfileMapper::build)
                        .collect(Collectors.toList()))

                .build();
    }

}
