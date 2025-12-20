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
           LEFT JOIN FETCH u.wallet
           LEFT JOIN FETCH u.dancer d
           LEFT JOIN FETCH d.areas
           LEFT JOIN FETCH d.danceTypes ddt
           LEFT JOIN FETCH ddt.status
           LEFT JOIN FETCH d.crewDanceGroups
           LEFT JOIN FETCH d.extraServices
           LEFT JOIN FETCH d.profiles dp
           LEFT JOIN FETCH dp.videos
           LEFT JOIN FETCH dp.images
           LEFT JOIN FETCH dp.achievements
           LEFT JOIN FETCH dp.experiences
           LEFT JOIN FETCH d.areas
           LEFT JOIN FETCH d.danceTypes
           LEFT JOIN FETCH d.crewDanceGroups cd
           LEFT JOIN FETCH cd.status
           LEFT JOIN FETCH u.choreography ch
           LEFT JOIN FETCH ch.status
           LEFT JOIN FETCH ch.areas
           LEFT JOIN FETCH ch.danceTypes chdt
           LEFT JOIN FETCH chdt.status
           LEFT JOIN FETCH ch.performances chp
           LEFT JOIN FETCH chp.videos
           LEFT JOIN FETCH chp.images
           LEFT JOIN FETCH chp.status
           LEFT JOIN FETCH ch.profiles chps
           LEFT JOIN FETCH chps.videos
           LEFT JOIN FETCH chps.images
           LEFT JOIN FETCH chps.achievements
           LEFT JOIN FETCH chps.experiences
           WHERE jp = :jobPost
        """)
    List<JobApplication> findByJobPost(JobPost jobPost);


    @Query("""
           SELECT ja FROM JobApplication ja
           LEFT JOIN FETCH ja.jobPost jp
           LEFT JOIN FETCH jp.postedBy
           LEFT JOIN FETCH ja.providerUser u
           LEFT JOIN FETCH u.roles
           LEFT JOIN FETCH u.wallet
           LEFT JOIN FETCH u.dancer d
           LEFT JOIN FETCH d.areas
           LEFT JOIN FETCH d.danceTypes ddt
           LEFT JOIN FETCH ddt.status
           LEFT JOIN FETCH d.crewDanceGroups
           LEFT JOIN FETCH d.extraServices
           LEFT JOIN FETCH d.profiles dp
           LEFT JOIN FETCH dp.videos
           LEFT JOIN FETCH dp.images
           LEFT JOIN FETCH dp.achievements
           LEFT JOIN FETCH dp.experiences
           LEFT JOIN FETCH d.areas
           LEFT JOIN FETCH d.danceTypes
           LEFT JOIN FETCH d.crewDanceGroups cd
           LEFT JOIN FETCH cd.status
           LEFT JOIN FETCH u.choreography ch
           LEFT JOIN FETCH ch.status
           LEFT JOIN FETCH ch.areas
           LEFT JOIN FETCH ch.danceTypes chdt
           LEFT JOIN FETCH chdt.status
           LEFT JOIN FETCH ch.performances chp
           LEFT JOIN FETCH chp.videos
           LEFT JOIN FETCH chp.images
           LEFT JOIN FETCH chp.status
           LEFT JOIN FETCH ch.profiles chps
           LEFT JOIN FETCH chps.videos
           LEFT JOIN FETCH chps.images
           LEFT JOIN FETCH chps.achievements
           LEFT JOIN FETCH chps.experiences
           WHERE u = :providerUser
        """)
    List<JobApplication> findByProviderUser(User providerUser);

    @Query("""
           SELECT ja FROM JobApplication ja
           LEFT JOIN FETCH ja.jobPost jp
           LEFT JOIN FETCH jp.postedBy
           LEFT JOIN FETCH ja.providerUser u
           LEFT JOIN FETCH u.roles
           LEFT JOIN FETCH u.wallet
           LEFT JOIN FETCH u.dancer d
           LEFT JOIN FETCH d.areas
           LEFT JOIN FETCH d.danceTypes ddt
           LEFT JOIN FETCH ddt.status
           LEFT JOIN FETCH d.crewDanceGroups
           LEFT JOIN FETCH d.extraServices
           LEFT JOIN FETCH d.profiles dp
           LEFT JOIN FETCH dp.videos
           LEFT JOIN FETCH dp.images
           LEFT JOIN FETCH dp.achievements
           LEFT JOIN FETCH dp.experiences
           LEFT JOIN FETCH d.areas
           LEFT JOIN FETCH d.danceTypes
           LEFT JOIN FETCH d.crewDanceGroups cd
           LEFT JOIN FETCH cd.status
           LEFT JOIN FETCH u.choreography ch
           LEFT JOIN FETCH ch.status
           LEFT JOIN FETCH ch.areas
           LEFT JOIN FETCH ch.danceTypes chdt
           LEFT JOIN FETCH chdt.status
           LEFT JOIN FETCH ch.performances chp
           LEFT JOIN FETCH chp.videos
           LEFT JOIN FETCH chp.images
           LEFT JOIN FETCH chp.status
           LEFT JOIN FETCH ch.profiles chps
           LEFT JOIN FETCH chps.videos
           LEFT JOIN FETCH chps.images
           LEFT JOIN FETCH chps.achievements
           LEFT JOIN FETCH chps.experiences
           WHERE u = :providerUser AND ja.status IN :statuses
        """)
    List<JobApplication> findByProviderUserAndStatusIn(User providerUser, List<JobApplicationStatus> statuses);


    @Query("""
           SELECT ja FROM JobApplication ja
           LEFT JOIN FETCH ja.jobPost jp
           LEFT JOIN FETCH jp.postedBy
           LEFT JOIN FETCH ja.providerUser u
           LEFT JOIN FETCH u.roles
           LEFT JOIN FETCH u.wallet
           LEFT JOIN FETCH u.dancer d
           LEFT JOIN FETCH d.areas
           LEFT JOIN FETCH d.danceTypes ddt
           LEFT JOIN FETCH ddt.status
           LEFT JOIN FETCH d.crewDanceGroups
           LEFT JOIN FETCH d.extraServices
           LEFT JOIN FETCH d.profiles dp
           LEFT JOIN FETCH dp.videos
           LEFT JOIN FETCH dp.images
           LEFT JOIN FETCH dp.achievements
           LEFT JOIN FETCH dp.experiences
           LEFT JOIN FETCH d.areas
           LEFT JOIN FETCH d.danceTypes
           LEFT JOIN FETCH d.crewDanceGroups cd
           LEFT JOIN FETCH cd.status
           LEFT JOIN FETCH u.choreography ch
           LEFT JOIN FETCH ch.status
           LEFT JOIN FETCH ch.areas
           LEFT JOIN FETCH ch.danceTypes chdt
           LEFT JOIN FETCH chdt.status
           LEFT JOIN FETCH ch.performances chp
           LEFT JOIN FETCH chp.videos
           LEFT JOIN FETCH chp.images
           LEFT JOIN FETCH chp.status
           LEFT JOIN FETCH ch.profiles chps
           LEFT JOIN FETCH chps.videos
           LEFT JOIN FETCH chps.images
           LEFT JOIN FETCH chps.achievements
           LEFT JOIN FETCH chps.experiences
           WHERE ja.jobPost = :jobPost AND ja.providerUser = :providerUser
        """)
    Optional<JobApplication> findByJobPostAndProviderUser(JobPost jobPost, User providerUser);
}
