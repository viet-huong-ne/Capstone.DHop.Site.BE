package capstone.dhop.site.repository.nosql;

import capstone.dhop.site.model.nosql.OTP;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface OtpRepository extends MongoRepository<OTP, String> {
    void deleteByEmail(String email);

    Optional<OTP> findByEmail(String email);
}
