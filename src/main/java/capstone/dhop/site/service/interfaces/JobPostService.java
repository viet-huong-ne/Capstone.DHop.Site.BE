package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.request.booking.AcceptApplicationRequest;
import capstone.dhop.site.dto.request.booking.ChoreographerJobPostCreateRequest;
import capstone.dhop.site.dto.request.booking.ChoreographerJobPostUpdateRequest;
import capstone.dhop.site.dto.request.booking.DancerJobPostCreateRequest;
import capstone.dhop.site.dto.request.booking.DancerJobPostUpdateRequest;
import capstone.dhop.site.dto.request.booking.JobApplicationCreateRequest;
import capstone.dhop.site.dto.request.booking.JobPostCreateRequest;
import capstone.dhop.site.dto.request.booking.JobPostUpdateRequest;
import capstone.dhop.site.dto.response.booking.*;
import capstone.dhop.site.dto.response.booking.AcceptApplicationResponse;
import capstone.dhop.site.dto.response.booking.JobApplicationPageResponse;
import capstone.dhop.site.dto.response.booking.JobApplicationResponse;
import java.util.List;
import org.springframework.data.domain.Pageable;

/**
 * Service interface cho Job Posting flow.
 * Quản lý việc đăng việc của khách hàng và ứng tuyển của provider (dancer/choreographer).
 */
public interface JobPostService {

    // ===== Job Post Management (Customer) =====

    /**
     * Tạo Job Post mới (generic - dùng cho internal).
     *
     * @param request thông tin job post
     * @return JobPostResponse
     */
    JobPostResponse createJobPost(JobPostCreateRequest request);

    /**
     * Cập nhật Job Post (chỉ khi status = OPEN) - generic method dùng cho internal.
     *
     * @param jobPostId ID của job post
     * @param request thông tin cần cập nhật
     * @return JobPostResponse
     */
    JobPostResponse updateJobPost(Long jobPostId, JobPostUpdateRequest request);

    /**
     * Xóa/Hủy Job Post (chuyển status sang DELETED_BY_CUSTOMER).
     *
     * @param jobPostId ID của job post
     * @return JobPostResponse
     */
    JobPostResponse cancelJobPost(Long jobPostId);

    /**
     * Lấy danh sách Job Post của customer hiện tại.
     *
     * @param status filter theo status (optional)
     * @param pageable pagination
     * @return JobPostPageResponse
     */
    JobPostPageResponse getMyJobPosts(String status, Pageable pageable);

    /**
     * Lấy chi tiết Job Post (bao gồm danh sách applications).
     *
     * @param jobPostId ID của job post
     * @return JobPostDetailResponse
     */
    JobPostDetailResponse getJobPostDetail(Long jobPostId);

    /**
     * Lấy danh sách ứng viên của một Job Post.
     *
     * @param jobPostId ID của job post
     * @return List<JobApplicationResponse>
     */
    List<JobApplicationResponse> getJobPostApplications(Long jobPostId);

    /**
     * Chấp nhận một ứng viên → Tạo Booking PENDING.
     *
     * @param jobPostId ID của job post
     * @param applicationId ID của application
     * @param request Request chứa lựa chọn giá (useProposedPrice). Có thể null để backward compatible.
     * @return AcceptApplicationResponse (bao gồm booking info)
     */
    AcceptApplicationResponse acceptApplication(Long jobPostId, Long applicationId, AcceptApplicationRequest request);

    /**
     * Từ chối một ứng viên.
     *
     * @param jobPostId ID của job post
     * @param applicationId ID của application
     * @return JobApplicationResponse
     */
    JobApplicationResponse rejectApplication(Long jobPostId, Long applicationId);

    // ===== Job Post Search (Provider) =====

    /**
     * Lấy danh sách Job Post đang mở (cho provider xem).
     * Bao gồm check xem provider có thể apply không (dựa trên schedule).
     *
     * @param providerType filter theo loại provider (DANCER/CHOREOGRAPHER)
     * @param areaId filter theo khu vực (optional)
     * @param pageable pagination
     * @return JobPostPageResponse
     */
    JobPostPageResponse getOpenJobPosts(String providerType, Long areaId, Pageable pageable);

    /**
     * Lấy chi tiết Job Post (cho provider xem).
     *
     * @param jobPostId ID của job post
     * @return JobPostResponse (bao gồm canApply info)
     */
    JobPostResponse getJobPostForProvider(Long jobPostId);

    // ===== Job Application (Provider) =====

    /**
     * Provider ứng tuyển vào Job Post.
     *
     * @param jobPostId ID của job post
     * @param request thông tin ứng tuyển (coverNote, proposedPrice)
     * @return JobApplicationResponse
     */
    JobApplicationResponse applyToJobPost(Long jobPostId, JobApplicationCreateRequest request);

    /**
     * Provider rút đơn ứng tuyển.
     *
     * @param applicationId ID của application
     * @return JobApplicationResponse
     */
    JobApplicationResponse withdrawApplication(Long applicationId);

    /**
     * Lấy danh sách đơn ứng tuyển của provider hiện tại.
     *
     * @param status filter theo status (optional)
     * @param pageable pagination
     * @return JobApplicationPageResponse
     */
    JobApplicationPageResponse getMyApplications(String status, Pageable pageable);

    /**
     * Provider xem chi tiết application của mình.
     *
     * @param applicationId ID của application
     * @return JobApplicationResponse
     */
    JobApplicationResponse getApplicationForProvider(Long applicationId);

    /**
     * Provider cập nhật application (coverNote/proposedPrice) khi còn APPLIED và job post còn OPEN.
     *
     * @param applicationId ID của application
     * @param request dữ liệu cập nhật
     * @return JobApplicationResponse
     */
    JobApplicationResponse updateApplication(Long applicationId, JobApplicationCreateRequest request);

    /**
     * Customer xem chi tiết application thuộc job post của mình.
     *
     * @param jobPostId ID job post
     * @param applicationId ID application
     * @return JobApplicationResponse
     */
    JobApplicationResponse getApplicationForCustomer(Long jobPostId, Long applicationId);

    /**
     * Lấy danh sách Job Posts CHOREOGRAPHER mà biên đạo đã apply.
     *
     * @param status filter theo application status (optional)
     * @param pageable pagination
     * @return ChoreographerAppliedJobPostPageResponse
     */
    capstone.dhop.site.dto.response.booking.ChoreographerAppliedJobPostPageResponse
            getMyAppliedJobPostsForChoreographer(String status, Pageable pageable);

    /**
     * Lấy danh sách Job Posts DANCER mà nhóm nhảy đã apply.
     *
     * @param status filter theo application status (optional)
     * @param pageable pagination
     * @return DancerAppliedJobPostPageResponse
     */
    capstone.dhop.site.dto.response.booking.DancerAppliedJobPostPageResponse getMyAppliedJobPostsForDancer(
            String status, Pageable pageable);

    // ===== NEW METHODS WITH SEPARATED RESPONSES =====

    /**
     * Tạo Job Post mới cho DANCER (trả về DancerJobPostResponse).
     *
     * @param request thông tin job post
     * @return DancerJobPostResponse
     */
    DancerJobPostResponse createDancerJobPostV2(DancerJobPostCreateRequest request);

    /**
     * Tạo Job Post mới cho CHOREOGRAPHER (trả về ChoreographerJobPostResponse).
     *
     * @param request thông tin job post
     * @return ChoreographerJobPostResponse
     */
    ChoreographerJobPostResponse createChoreographerJobPostV2(ChoreographerJobPostCreateRequest request);

    /**
     * Lấy chi tiết Job Post DANCER (bao gồm danh sách applications).
     *
     * @param jobPostId ID của job post
     * @return DancerJobPostDetailResponse
     */
    DancerJobPostDetailResponse getDancerJobPostDetail(Long jobPostId);

    /**
     * Lấy chi tiết Job Post CHOREOGRAPHER (bao gồm danh sách applications).
     *
     * @param jobPostId ID của job post
     * @return ChoreographerJobPostDetailResponse
     */
    ChoreographerJobPostDetailResponse getChoreographerJobPostDetail(Long jobPostId);

    /**
     * Lấy danh sách Job Post DANCER đang mở (cho provider xem).
     *
     * @param areaId filter theo khu vực (optional)
     * @param pageable pagination
     * @return DancerJobPostPageResponse
     */
    DancerJobPostPageResponse getOpenDancerJobPosts(Long areaId, Pageable pageable);

    /**
     * Lấy danh sách Job Post CHOREOGRAPHER đang mở (cho provider xem).
     *
     * @param areaId filter theo khu vực (optional)
     * @param pageable pagination
     * @return ChoreographerJobPostPageResponse
     */
    ChoreographerJobPostPageResponse getOpenChoreographerJobPosts(Long areaId, Pageable pageable);

    /**
     * Lấy chi tiết Job Post DANCER (cho provider xem).
     *
     * @param jobPostId ID của job post
     * @return DancerJobPostResponse (bao gồm canApply info)
     */
    DancerJobPostResponse getDancerJobPostForProvider(Long jobPostId);

    /**
     * Lấy chi tiết Job Post CHOREOGRAPHER (cho provider xem).
     *
     * @param jobPostId ID của job post
     * @return ChoreographerJobPostResponse (bao gồm canApply info)
     */
    ChoreographerJobPostResponse getChoreographerJobPostForProvider(Long jobPostId);

    /**
     * Cập nhật Job Post DANCER (trả về DancerJobPostResponse).
     *
     * @param jobPostId ID của job post
     * @param request thông tin cần cập nhật
     * @return DancerJobPostResponse
     */
    DancerJobPostResponse updateDancerJobPostV2(Long jobPostId, DancerJobPostUpdateRequest request);

    /**
     * Cập nhật Job Post CHOREOGRAPHER (trả về ChoreographerJobPostResponse).
     *
     * @param jobPostId ID của job post
     * @param request thông tin cần cập nhật
     * @return ChoreographerJobPostResponse
     */
    ChoreographerJobPostResponse updateChoreographerJobPostV2(
            Long jobPostId, ChoreographerJobPostUpdateRequest request);
}
