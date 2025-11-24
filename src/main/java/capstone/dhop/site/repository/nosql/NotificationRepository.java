package capstone.dhop.site.repository.nosql;

import capstone.dhop.site.model.nosql.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface NotificationRepository extends MongoRepository<Notification, String> {
    @Query("SELECT n FROM Notification n WHERE n.userUUID = userUUID AND n.read = false")
    Page<Notification> findAllByUserUUID(String userUUID, Pageable pageable);

    long countByUserUUIDAndReadFalse(String userUUID);

    void deleteAllByUserUUID(String userUUID);

    @Modifying
    @Transactional
    @Query("UPDATE Notification n SET n.read = true WHERE n.userUUID = userUUID")
    void markAllAsReadByUserUUID(@Param("userUUID") String userUUID);
}
