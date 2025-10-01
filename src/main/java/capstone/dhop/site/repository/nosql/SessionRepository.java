package capstone.dhop.site.repository.nosql;

import capstone.dhop.site.model.nosql.Session;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SessionRepository extends MongoRepository<Session, String> {
    void deleteBySessionId(String sessionId);

    List<Session> findAllByUserUUIDIn(List<String> userUUIDs);
}
