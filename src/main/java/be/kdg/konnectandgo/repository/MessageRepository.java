package be.kdg.konnectandgo.repository;

import be.kdg.konnectandgo.domain.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Long> {

    @Query("SELECT m FROM Message m JOIN FETCH m.sender WHERE m.groupChat.groupChatId = :groupChatId ORDER BY m.sentAt ASC")
    List<Message> findByGroupChatId(@Param("groupChatId") Long groupChatId);

    @Modifying(clearAutomatically = true)
    @Query("DELETE FROM Message m WHERE m.sender.userId = :userId")
    void deleteBySenderUserId(@Param("userId") Long userId);
}
