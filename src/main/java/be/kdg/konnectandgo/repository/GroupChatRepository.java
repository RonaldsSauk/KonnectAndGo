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

    @Query("SELECT gc FROM GroupChat gc WHERE gc.isDirect = false " +
           "AND EXISTS (SELECT m FROM GroupChatMember m WHERE m.groupChat = gc AND LOWER(m.user.email) = LOWER(:email) AND m.isHidden = false)")
    List<GroupChat> findGroupChatsForUser(@Param("email") String email);

    @Query("SELECT gc FROM GroupChat gc WHERE gc.isDirect = true " +
           "AND EXISTS (SELECT m FROM GroupChatMember m WHERE m.groupChat = gc AND LOWER(m.user.email) = LOWER(:email) AND m.isHidden = false)")
    List<GroupChat> findDirectChatsForUser(@Param("email") String email);

    @Query("SELECT CASE WHEN COUNT(m) = 0 THEN true ELSE false END FROM GroupChatMember m WHERE m.groupChat.groupChatId = :chatId AND m.isHidden = false")
    boolean areAllMembersHidden(@Param("chatId") Long chatId);
}
