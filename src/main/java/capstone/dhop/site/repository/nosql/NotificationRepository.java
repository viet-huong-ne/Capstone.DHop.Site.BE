package capstone.dhop.site.repository.nosql;

import capstone.dhop.site.model.nosql.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends MongoRepository<Notification, String> {
    @Query("SELECT n FROM Notification n WHERE n.userUUID = userUUID AND n.read = false")
    Page<Notification> findAllByUserUUID(String userUUID, Pageable pageable);

    long countByUserUUIDAndReadFalse(String userUUID);

    void deleteAllByUserUUID(String userUUID);

    List<Notification> findAllByUserUUID(String userUUID);

}
