package capstone.dhop.site.repository.nosql;

import capstone.dhop.site.model.nosql.Conversation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ConversationRepository extends MongoRepository<Conversation, String> {

    Optional<Conversation> findByParticipantsHash(String participantsHash);

    @Query("{'participants.userUUID' :  ?0}")
    List<Conversation> findAllByParticipantsIdContains(String userUUID);

    @Query("{'report' :  true}")
    List<Conversation> findAllByReport();
}
