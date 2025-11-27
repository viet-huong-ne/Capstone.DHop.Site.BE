package capstone.dhop.site.repository.specification;

import capstone.dhop.site.model.nosql.Notification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
@Slf4j(topic = "Notification Specification")
public class NotificationSpecification {
    private final MongoTemplate mongoTemplate;

    public void markAllAsReadByUserUUID(String userUUID) {
        Query query = new Query(Criteria.where("userUUID").is(userUUID));
        Update update = new Update().set("read", true);
        mongoTemplate.updateMulti(query, update, Notification.class);
    }
}
