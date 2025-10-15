package capstone.dhop.site.repository.nosql;

import capstone.dhop.site.model.nosql.OTP;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OtpRepository extends MongoRepository<OTP, String> {
    void deleteByEmail(String email);

    Optional<OTP> findByEmail(String email);
}
