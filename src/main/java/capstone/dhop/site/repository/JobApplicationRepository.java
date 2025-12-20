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

    @Query("""
           SELECT ja FROM JobApplication ja
           LEFT JOIN FETCH ja.jobPost jp
           LEFT JOIN FETCH jp.postedBy
           LEFT JOIN FETCH ja.providerUser u
           LEFT JOIN FETCH u.roles
           LEFT JOIN FETCH u.roles.permissions
           LEFT JOIN FETCH u.wallet
           LEFT JOIN FETCH u.dancer d
           LEFT JOIN FETCH d.status
           LEFT JOIN FETCH d.profiles
           LEFT JOIN FETCH d.areas
           LEFT JOIN FETCH d.danceTypes
           LEFT JOIN FETCH d.crewDanceGroups cd
           LEFT JOIN FETCH cd.status
           LEFT JOIN FETCH u.choreography ch
           LEFT JOIN FETCH ch.status
           LEFT JOIN FETCH ch.profiles
           LEFT JOIN FETCH ch.areas
           LEFT JOIN FETCH ch.danceTypes
           LEFT JOIN FETCH ja.status
           WHERE jp = :jobPost
        """)
    List<JobApplication> findByJobPost(JobPost jobPost);


    @Query("""
           SELECT ja FROM JobApplication ja
           LEFT JOIN FETCH ja.jobPost jp
           LEFT JOIN FETCH jp.postedBy
           LEFT JOIN FETCH ja.providerUser u
           LEFT JOIN FETCH u.roles
           LEFT JOIN FETCH u.roles.permissions
           LEFT JOIN FETCH u.wallet
           LEFT JOIN FETCH u.dancer d
           LEFT JOIN FETCH d.status
           LEFT JOIN FETCH d.profiles
           LEFT JOIN FETCH d.areas
           LEFT JOIN FETCH d.danceTypes
           LEFT JOIN FETCH d.crewDanceGroups cd
           LEFT JOIN FETCH cd.status
           LEFT JOIN FETCH u.choreography ch
           LEFT JOIN FETCH ch.status
           LEFT JOIN FETCH ch.profiles
           LEFT JOIN FETCH ch.areas
           LEFT JOIN FETCH ch.danceTypes
           LEFT JOIN FETCH ja.status
           WHERE u = :providerUser
        """)
    List<JobApplication> findByProviderUser(User providerUser);

    @Query("""
           SELECT ja FROM JobApplication ja
           LEFT JOIN FETCH ja.jobPost jp
           LEFT JOIN FETCH jp.postedBy
           LEFT JOIN FETCH ja.providerUser u
           LEFT JOIN FETCH u.roles
           LEFT JOIN FETCH u.roles.permissions
           LEFT JOIN FETCH u.wallet
           LEFT JOIN FETCH u.dancer d
           LEFT JOIN FETCH d.status
           LEFT JOIN FETCH d.profiles
           LEFT JOIN FETCH d.areas
           LEFT JOIN FETCH d.danceTypes
           LEFT JOIN FETCH d.crewDanceGroups cd
           LEFT JOIN FETCH cd.status
           LEFT JOIN FETCH u.choreography ch
           LEFT JOIN FETCH ja.status
           WHERE u = :providerUser AND ja.status IN :statuses
        """)
    List<JobApplication> findByProviderUserAndStatusIn(User providerUser, List<JobApplicationStatus> statuses);


    @Query("""
           SELECT ja FROM JobApplication ja
           LEFT JOIN FETCH ja.jobPost jp
           LEFT JOIN FETCH jp.postedBy
           LEFT JOIN FETCH ja.providerUser u
           LEFT JOIN FETCH u.roles
           LEFT JOIN FETCH u.roles.permissions
           LEFT JOIN FETCH u.wallet
           LEFT JOIN FETCH u.dancer d
           LEFT JOIN FETCH d.status
           LEFT JOIN FETCH d.profiles
           LEFT JOIN FETCH d.areas
           LEFT JOIN FETCH d.danceTypes
           LEFT JOIN FETCH d.crewDanceGroups cd
           LEFT JOIN FETCH cd.status
           LEFT JOIN FETCH u.choreography ch
           LEFT JOIN FETCH ja.status
           WHERE ja.jobPost = :jobPost AND ja.providerUser = :providerUser
        """)
    Optional<JobApplication> findByJobPostAndProviderUser(JobPost jobPost, User providerUser);
}
