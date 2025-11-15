package capstone.dhop.site.repository.nosql;

import capstone.dhop.site.model.nosql.ChatMessage;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ChatRepository extends MongoRepository<ChatMessage, String> {
    List<ChatMessage> findAllByConversationIdOrderByCreatedDateAsc(String conversationId);

    List<ChatMessage> findTopByConversationIdOrderByCreatedDateDesc(String conversationId);
}
