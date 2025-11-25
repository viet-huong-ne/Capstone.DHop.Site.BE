package capstone.dhop.site.repository.specification;

import capstone.dhop.site.dto.response.chat.ConversationSearchResult;
import capstone.dhop.site.model.nosql.ChatMessage;
import capstone.dhop.site.model.nosql.Conversation;
import capstone.dhop.site.model.nosql.ParticipantInfo;
import capstone.dhop.site.repository.nosql.ConversationRepository;
import com.mongodb.client.result.UpdateResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.*;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Repository;

import java.text.Normalizer;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

@Repository
@RequiredArgsConstructor
@Slf4j(topic = "Conversation Specification")
public class ConversationSpecification {
    private final MongoTemplate mongoTemplate;
    private final ConversationRepository conversationRepository;

    public List<ConversationSearchResult> searchConversationOfUser(String currentUserUUID, String keyword) {
        String regexPattern = ".*" + Normalizer.normalize(keyword, Normalizer.Form.NFC) + ".*";

        MatchOperation matchUser =
                Aggregation.match(Criteria.where("participants.userUUID").is(currentUserUUID));

        UnwindOperation unwind = Aggregation.unwind("participants");

        MatchOperation matchKeyword = Aggregation.match(Criteria.where("participants.userUUID")
                .ne(currentUserUUID)
                .and("participants.name")
                .regex(regexPattern, "i"));

        ProjectionOperation project = Aggregation.project()
                .and("_id")
                .as("conversationId")
                .and("participants.userUUID")
                .as("userUUID")
                .and("participants.name")
                .as("name")
                .and("participants.avatar")
                .as("avatar")
                .and("modifiedDate")
                .as("modifiedDate");

        Aggregation pipeline = Aggregation.newAggregation(
                matchUser,
                unwind,
                matchKeyword,
                project,
                Aggregation.sort(Sort.by(Sort.Direction.DESC, "modifiedDate")));

        AggregationResults<ConversationSearchResult> results =
                mongoTemplate.aggregate(pipeline, "conversation", ConversationSearchResult.class);

        return results.getMappedResults();
    }

    public void updateConversationParticipants(String userUUID, String newAvatar, String newName) {
        try {
            Query conversationQuery =
                    new Query(Criteria.where("participants.userUUID").is(userUUID));
            List<Conversation> conversations = mongoTemplate.find(conversationQuery, Conversation.class);

            if (!conversations.isEmpty()) {
                int updatedCount = 0;
                for (Conversation conversation : conversations) {
                    List<ParticipantInfo> participants = conversation.getParticipants();

                    boolean hasChanges = false;
                    for (ParticipantInfo participant : participants) {
                        if (userUUID.equals(participant.getUserUUID())) {
                            if (!Objects.equals(participant.getAvatar(), newAvatar)) {
                                participant.setAvatar(newAvatar);
                                hasChanges = true;
                            }

                            if (!Objects.equals(participant.getName(), newName)) {
                                participant.setName(newName);
                                hasChanges = true;
                            }
                        }
                    }

                    if (hasChanges) {
                        conversation.setParticipants(participants);
                        conversation.setModifiedDate(Instant.now());
                        conversationRepository.save(conversation);
                        updatedCount++;
                    }
                }
                log.info("Successfully updated {} conversations for user: {}", updatedCount, userUUID);
            }

            updateChatMessagesSender(userUUID, newAvatar, newName);

        } catch (Exception e) {
            log.error("Error updating participant info for user {}: {}", userUUID, e.getMessage(), e);
            throw e;
        }
    }

    private void updateChatMessagesSender(String userUUID, String newAvatar, String newName) {
        try {
            Query query = new Query(Criteria.where("sender.userUUID").is(userUUID));

            Update update = new Update().set("sender.avatar", newAvatar).set("sender.name", newName);

            UpdateResult result = mongoTemplate.updateMulti(query, update, ChatMessage.class);

            log.info("Successfully updated {} chat messages for user: {}", result.getModifiedCount(), userUUID);

        } catch (Exception e) {
            log.error("Error updating chat messages for user {}: {}", userUUID, e.getMessage(), e);
            throw e;
        }
    }
}
