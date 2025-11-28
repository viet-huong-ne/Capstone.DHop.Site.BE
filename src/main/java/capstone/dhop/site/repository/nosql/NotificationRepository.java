package capstone.dhop.site.repository.nosql;

import capstone.dhop.site.model.nosql.Notification;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface NotificationRepository extends MongoRepository<Notification, String> {
    @Query("{ 'userUUID': ?0 }")
    Page<Notification> findAllByUserUUID(String userUUID, Pageable pageable);

    @Query("{ 'userUUID': ?0, 'read': false }")
    Page<Notification> findAllByUserUUIDRead(String userUUID, Pageable pageable);

    long countByUserUUIDAndReadFalse(String userUUID);

    void deleteAllByUserUUID(String userUUID);

    @Query("{ 'userUUID': ?0 }")
    List<Notification> findAllByUserUUID(String userUUID);
}
