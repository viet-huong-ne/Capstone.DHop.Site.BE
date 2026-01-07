package capstone.dhop.site.repository;

import capstone.dhop.site.model.JobApplication;
import capstone.dhop.site.model.JobPost;
import capstone.dhop.site.model.User;
import capstone.dhop.site.model.enums.JobApplicationStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {

    @Query(
            """
                 SELECT DISTINCT ja
                    FROM JobApplication ja
                    JOIN FETCH ja.jobPost jp
                    JOIN FETCH jp.postedBy
                    JOIN FETCH ja.providerUser u
                    LEFT JOIN FETCH u.roles
                    LEFT JOIN FETCH u.wallet

                    LEFT JOIN FETCH u.dancer d
                    LEFT JOIN FETCH d.areas
                    LEFT JOIN FETCH d.danceTypes ddt
                    LEFT JOIN FETCH ddt.status
                    LEFT JOIN FETCH d.crewDanceGroups cd
                    LEFT JOIN FETCH cd.status
                    LEFT JOIN FETCH d.extraServices
                    LEFT JOIN FETCH d.profiles

                    LEFT JOIN FETCH u.choreography ch
                    LEFT JOIN FETCH ch.status
                    LEFT JOIN FETCH ch.areas
                    LEFT JOIN FETCH ch.danceTypes chdt
                    LEFT JOIN FETCH chdt.status
                    LEFT JOIN FETCH ch.profiles

                WHERE jp.id = :jobPostId
            """)
    List<JobApplication> findByJobPost(Long jobPostId);

    @Query(
            """
               SELECT ja FROM JobApplication ja
                    JOIN FETCH ja.jobPost jp
                    JOIN FETCH jp.postedBy
                    JOIN FETCH ja.providerUser u
                    LEFT JOIN FETCH u.roles
                    LEFT JOIN FETCH u.wallet

                    LEFT JOIN FETCH u.dancer d
                    LEFT JOIN FETCH d.areas
                    LEFT JOIN FETCH d.danceTypes ddt
                    LEFT JOIN FETCH ddt.status
                    LEFT JOIN FETCH d.crewDanceGroups cd
                    LEFT JOIN FETCH cd.status
                    LEFT JOIN FETCH d.extraServices
                    LEFT JOIN FETCH d.profiles

                    LEFT JOIN FETCH u.choreography ch
                    LEFT JOIN FETCH ch.status
                    LEFT JOIN FETCH ch.areas
                    LEFT JOIN FETCH ch.danceTypes chdt
                    LEFT JOIN FETCH chdt.status
                    LEFT JOIN FETCH ch.profiles
               WHERE u = :providerUser
            """)
    List<JobApplication> findByProviderUser(User providerUser);

    @Query(
            """
               SELECT ja FROM JobApplication ja
                    JOIN FETCH ja.jobPost jp
                    JOIN FETCH jp.postedBy
                    JOIN FETCH ja.providerUser u
                    LEFT JOIN FETCH u.roles
                    LEFT JOIN FETCH u.wallet

                    LEFT JOIN FETCH u.dancer d
                    LEFT JOIN FETCH d.areas
                    LEFT JOIN FETCH d.danceTypes ddt
                    LEFT JOIN FETCH ddt.status
                    LEFT JOIN FETCH d.crewDanceGroups cd
                    LEFT JOIN FETCH cd.status
                    LEFT JOIN FETCH d.extraServices
                    LEFT JOIN FETCH d.profiles

                    LEFT JOIN FETCH u.choreography ch
                    LEFT JOIN FETCH ch.status
                    LEFT JOIN FETCH ch.areas
                    LEFT JOIN FETCH ch.danceTypes chdt
                    LEFT JOIN FETCH chdt.status
                    LEFT JOIN FETCH ch.profiles
               WHERE u = :providerUser AND ja.status IN :statuses
            """)
    List<JobApplication> findByProviderUserAndStatusIn(User providerUser, List<JobApplicationStatus> statuses);

    @Query(
            """
               SELECT ja FROM JobApplication ja
               JOIN FETCH ja.jobPost jp
               JOIN FETCH jp.postedBy
                    JOIN FETCH ja.providerUser u
                    LEFT JOIN FETCH u.roles
                    LEFT JOIN FETCH u.wallet

                    LEFT JOIN FETCH u.dancer d
                    LEFT JOIN FETCH d.areas
                    LEFT JOIN FETCH d.danceTypes ddt
                    LEFT JOIN FETCH ddt.status
                    LEFT JOIN FETCH d.crewDanceGroups cd
                    LEFT JOIN FETCH cd.status
                    LEFT JOIN FETCH d.extraServices
                    LEFT JOIN FETCH d.profiles

                    LEFT JOIN FETCH u.choreography ch
                    LEFT JOIN FETCH ch.status
                    LEFT JOIN FETCH ch.areas
                    LEFT JOIN FETCH ch.danceTypes chdt
                    LEFT JOIN FETCH chdt.status
                    LEFT JOIN FETCH ch.profiles
                WHERE ja.jobPost = :jobPost AND ja.providerUser = :providerUser
            """)
    Optional<JobApplication> findByJobPostAndProviderUser(JobPost jobPost, User providerUser);

    @Query(
            """
               SELECT ja FROM JobApplication ja
               JOIN FETCH ja.jobPost jp
               JOIN FETCH jp.postedBy
                    JOIN FETCH ja.providerUser u
                    LEFT JOIN FETCH u.roles
                    LEFT JOIN FETCH u.wallet

                    LEFT JOIN FETCH u.dancer d
                    LEFT JOIN FETCH d.areas
                    LEFT JOIN FETCH d.danceTypes ddt
                    LEFT JOIN FETCH ddt.status
                    LEFT JOIN FETCH d.crewDanceGroups cd
                    LEFT JOIN FETCH cd.status
                    LEFT JOIN FETCH d.extraServices
                    LEFT JOIN FETCH d.profiles

                    LEFT JOIN FETCH u.choreography ch
                    LEFT JOIN FETCH ch.status
                    LEFT JOIN FETCH ch.areas
                    LEFT JOIN FETCH ch.danceTypes chdt
                    LEFT JOIN FETCH chdt.status
                    LEFT JOIN FETCH ch.profiles
                WHERE ja.id = :applicationId
            """)
    Optional<JobApplication> findByIdWithFullProfile(Long applicationId);

    /**
     * Kiểm tra nhanh xem provider hiện tại đã apply vào job post hay chưa.
     *
     * Sử dụng query tối giản (không FETCH JOIN) để tránh overhead lớn khi được gọi nhiều lần
     * trong danh sách job posts cho provider.
     */
    boolean existsByJobPostIdAndProviderUserId(Long jobPostId, Long userId);

    /**
     * Batch query: Lấy tất cả applications của user cho nhiều job posts cùng lúc.
     *
     * Sử dụng để tối ưu hiệu năng khi hiển thị danh sách job posts, tránh N+1 query.
     * Chỉ lấy minimal fields (jobPost.id) để performance tốt nhất.
     *
     * @param jobPostIds Danh sách ID của các job posts
     * @param providerUserId ID của provider user
     * @return Danh sách applications (chỉ có jobPost.id)
     */
    @Query(
            """
               SELECT ja FROM JobApplication ja
               JOIN FETCH ja.jobPost jp
               WHERE jp.id IN :jobPostIds AND ja.providerUser.id = :providerUserId
            """)
    List<JobApplication> findByJobPostIdInAndProviderUserId(List<Long> jobPostIds, Long providerUserId);
}
