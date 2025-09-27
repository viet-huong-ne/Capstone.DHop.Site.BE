package capstone.dhop.site.repository.nosql;

import capstone.dhop.site.model.nosql.Session;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface SessionRepository extends MongoRepository<Session, String> {
    void deleteBySessionId(String sessionId);

    List<Session> findAllByUserUUIDIn(List<String> userUUIDs);
}
