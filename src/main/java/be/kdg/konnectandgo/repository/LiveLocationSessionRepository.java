package be.kdg.konnectandgo.repository;

import be.kdg.konnectandgo.domain.LiveLocationSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface LiveLocationSessionRepository extends JpaRepository<LiveLocationSession, Long> {

    @Query("""
            select s from LiveLocationSession s
            join fetch s.user
            where s.groupChat.groupChatId = :groupChatId and s.active = true
            """)
    List<LiveLocationSession> findActiveByGroupChatId(@Param("groupChatId") Long groupChatId);

    Optional<LiveLocationSession> findByIdAndUser_UserIdAndActiveTrue(Long id, Long userId);

    @Query("select s from LiveLocationSession s where s.active = true and s.endTime <= :now")
    List<LiveLocationSession> findExpired(@Param("now") LocalDateTime now);

    Optional<LiveLocationSession> findFirstByUser_UserIdAndGroupChat_GroupChatIdAndActiveTrue(Long userId, Long groupChatId);
}
