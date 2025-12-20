package capstone.dhop.site.mapper;

import capstone.dhop.site.dto.response.booking.JobApplicationResponse;
import capstone.dhop.site.dto.response.booking.JobApplicationSummaryResponse;
import capstone.dhop.site.dto.response.choreographer.ChoreographerResponse;
import capstone.dhop.site.dto.response.dancer.DancerDetailResponse;
import capstone.dhop.site.dto.response.user.UserResponse;
import capstone.dhop.site.model.Choreography;
import capstone.dhop.site.model.Dancer;
import capstone.dhop.site.model.JobApplication;
import capstone.dhop.site.model.JobPost;
import capstone.dhop.site.model.User;
import capstone.dhop.site.util.DateTimeUtils;
import java.math.BigDecimal;
import org.springframework.stereotype.Component;

/**
 * Mapper để convert JobApplication entity sang DTO response.
 */
@Component
public class JobApplicationMapper {

    /**
     * Convert JobApplication entity sang JobApplicationResponse DTO.
     *
     * @param application entity
     * @return JobApplicationResponse DTO
     */
    public static JobApplicationResponse toResponse(JobApplication application) {
        if (application == null) {
            return null;
        }

        User providerUser = application.getProviderUser();
        UserResponse providerUserResponse = providerUser != null ? UserMapper.buildUserResponse(providerUser) : null;

        // Get dancer or choreographer profile
        DancerDetailResponse dancerProfile = null;
        ChoreographerResponse choreographerProfile = null;

        if (providerUser != null) {
            Dancer dancer = providerUser.getDancer();
            if (dancer != null) {
                dancerProfile = DancerMapper.buildDancerResponse(dancer);
            }

            Choreography choreography = providerUser.getChoreography();
            if (choreography != null) {
                choreographerProfile = ChoreographerMapper.toResponse(choreography);
            }
        }

        // Check if price changed
        JobPost jobPost = application.getJobPost();
        BigDecimal expectedPrice = jobPost != null ? jobPost.getExpectedPrice() : null;
        BigDecimal proposedPrice = application.getProposedPrice();
        boolean priceChanged =
                proposedPrice != null && expectedPrice != null && proposedPrice.compareTo(expectedPrice) != 0;

        // Effective price: proposedPrice if set, otherwise expectedPrice
        BigDecimal effectivePrice = proposedPrice != null ? proposedPrice : expectedPrice;

        return JobApplicationResponse.builder()
                .id(application.getId())
                .jobPostId(jobPost != null ? jobPost.getId() : null)
                .providerUser(providerUserResponse)
                .dancerProfile(dancerProfile)
                .choreographerProfile(choreographerProfile)
                .coverNote(application.getCoverNote())
                .proposedPrice(effectivePrice)
                .priceChanged(priceChanged)
                .status(
                        application.getStatus() != null
                                ? application.getStatus().name()
                                : null)
                .appliedAt(DateTimeUtils.format(application.getCreatedAt()))
                .updatedAt(DateTimeUtils.format(application.getUpdatedAt()))
                .build();
    }

    /**
     * Convert JobApplication entity sang JobApplicationSummaryResponse DTO.
     * Dùng cho provider xem các đơn apply của mình.
     *
     * @param application entity
     * @return JobApplicationSummaryResponse DTO
     */
    public static JobApplicationSummaryResponse toSummaryResponse(JobApplication application) {
        if (application == null) {
            return null;
        }

        // Get effective price
        JobPost jobPost = application.getJobPost();
        BigDecimal expectedPrice = jobPost != null ? jobPost.getExpectedPrice() : null;
        BigDecimal proposedPrice = application.getProposedPrice();
        BigDecimal effectivePrice = proposedPrice != null ? proposedPrice : expectedPrice;

        return JobApplicationSummaryResponse.builder()
                .id(application.getId())
                .jobPost(JobPostMapper.toResponse(jobPost))
                .coverNote(application.getCoverNote())
                .proposedPrice(effectivePrice)
                .status(
                        application.getStatus() != null
                                ? application.getStatus().name()
                                : null)
                .appliedAt(DateTimeUtils.format(application.getCreatedAt()))
                .updatedAt(DateTimeUtils.format(application.getUpdatedAt()))
                .build();
    }
}
