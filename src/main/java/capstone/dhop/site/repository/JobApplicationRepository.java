package capstone.dhop.site.repository;

import capstone.dhop.site.model.JobApplication;
import capstone.dhop.site.model.JobPost;
import capstone.dhop.site.model.User;
import capstone.dhop.site.model.enums.JobApplicationStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {

    List<JobApplication> findByJobPost(JobPost jobPost);

    List<JobApplication> findByProviderUser(User providerUser);

    List<JobApplication> findByProviderUserAndStatusIn(User providerUser, List<JobApplicationStatus> statuses);

    Optional<JobApplication> findByJobPostAndProviderUser(JobPost jobPost, User providerUser);
}


