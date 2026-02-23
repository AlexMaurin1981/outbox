package user.outbox.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import user.outbox.model.Outbox;


import java.util.List;
import java.util.UUID;
@Repository
public interface OutboxRepository extends JpaRepository<Outbox, UUID> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT o FROM Outbox o where o.process=false ORDER BY o.createdAt ASC ")
    List<Outbox> findUnprocessedMessages(int limit);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Modifying
    @Query("update Outbox o SET o.process=true WHERE o.id IN : ids")
    void markAsProcessed(@Param("ids") List<UUID>id);


}