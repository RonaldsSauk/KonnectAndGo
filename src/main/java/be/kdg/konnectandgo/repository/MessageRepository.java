package be.kdg.konnectandgo.repository;

import be.kdg.konnectandgo.domain.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface MessageRepository extends JpaRepository<Message, Long> {

    @Query("SELECT m FROM Message m JOIN FETCH m.sender WHERE m.groupChat.groupChatId = :groupChatId ORDER BY m.sentAt ASC")
    List<Message> findByGroupChatId(@Param("groupChatId") Long groupChatId);

    @Query("SELECT MAX(m.sentAt) FROM Message m WHERE m.groupChat.groupChatId = :groupChatId")
    Optional<LocalDateTime> findLatestMessageTimeByGroupChatId(@Param("groupChatId") Long groupChatId);

    @Query("SELECT m.groupChat.groupChatId, MAX(m.sentAt) FROM Message m WHERE m.groupChat.groupChatId IN :chatIds GROUP BY m.groupChat.groupChatId")
    List<Object[]> findLatestMessageTimesByGroupChatIds(@Param("chatIds") List<Long> chatIds);

    @Modifying(clearAutomatically = true)
    @Query("DELETE FROM Message m WHERE m.sender.userId = :userId")
    void deleteBySenderUserId(@Param("userId") Long userId);
}
