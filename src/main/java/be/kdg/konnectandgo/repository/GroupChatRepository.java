package be.kdg.konnectandgo.repository;

import be.kdg.konnectandgo.domain.GroupChat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface GroupChatRepository extends JpaRepository<GroupChat, Long> {

    List<GroupChat> findByMembers_User_EmailIgnoreCase(String email);

    boolean existsByGroupChatIdAndMembers_User_EmailIgnoreCase(Long groupChatId, String email);

    @Query("SELECT gc FROM GroupChat gc WHERE gc.isDirect = true " +
           "AND EXISTS (SELECT m FROM GroupChatMember m WHERE m.groupChat = gc AND m.user.userId = :userIdA) " +
           "AND EXISTS (SELECT m FROM GroupChatMember m WHERE m.groupChat = gc AND m.user.userId = :userIdB)")
    Optional<GroupChat> findDmChatBetweenUsers(@Param("userIdA") Long userIdA, @Param("userIdB") Long userIdB);
}
