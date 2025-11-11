package capstone.dhop.site.repository.specification;

import capstone.dhop.site.dto.response.chat.ConversationSearchResult;
import java.util.List;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.MatchOperation;
import org.springframework.data.mongodb.core.aggregation.ProjectionOperation;
import org.springframework.data.mongodb.core.aggregation.UnwindOperation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class ConversationSpecification {
    private final MongoTemplate mongoTemplate;

    public List<ConversationSearchResult> searchConversationOfUser(String currentUserUUID, String keyword) {
        String safeKeyword = Pattern.quote(keyword);

        MatchOperation matchUser =
                Aggregation.match(Criteria.where("participants.userUUID").is(currentUserUUID));

        UnwindOperation unwind = Aggregation.unwind("participants");

        MatchOperation matchKeyword = Aggregation.match(Criteria.where("participants.userUUID")
                .ne(currentUserUUID)
                .and("participants.name")
                .regex(".*" + safeKeyword + ".*", "i"));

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

        return mongoTemplate
                .aggregate(pipeline, "conversation", ConversationSearchResult.class)
                .getMappedResults();
    }
}
