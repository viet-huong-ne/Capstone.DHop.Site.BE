package capstone.dhop.site.repository.nosql;

import capstone.dhop.site.model.nosql.Conversation;
import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface ConversationRepository extends MongoRepository<Conversation, String> {

    Optional<Conversation> findByParticipantsHash(String participantsHash);

    @Query("{'participants.userUUID' :  ?0}")
    List<Conversation> findAllByParticipantsIdContains(String userUUID);

    @Query("{'report' :  true}")
    List<Conversation> findAllByReport();

    @Query("{'participants.userUUID' :  ?0, 'report' :  true}")
    Optional<Conversation> findConversationByUserUUID(String userUUID);
}
