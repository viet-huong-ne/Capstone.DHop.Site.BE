package capstone.dhop.site.repository.nosql;

import capstone.dhop.site.model.nosql.OTP;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OtpRepository extends MongoRepository<OTP, String> {
    void deleteByEmail(String email);

    Optional<OTP> findByEmail(String email);
}
