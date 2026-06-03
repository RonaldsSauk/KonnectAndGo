package be.kdg.konnectandgo.repository;

import be.kdg.konnectandgo.domain.GroupChat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface GroupChatRepository extends JpaRepository<GroupChat, Long> {

    boolean existsByGroupChatIdAndMembers_User_EmailIgnoreCase(Long groupChatId, String email);

    @Query("""
            SELECT gc FROM GroupChat gc WHERE gc.isDirect = true
            AND EXISTS (SELECT m FROM GroupChatMember m WHERE m.groupChat = gc AND m.user.userId = :userIdA)
            AND EXISTS (SELECT m FROM GroupChatMember m WHERE m.groupChat = gc AND m.user.userId = :userIdB)
            """)
    Optional<GroupChat> findDmChatBetweenUsers(@Param("userIdA") Long userIdA, @Param("userIdB") Long userIdB);

    @Query("""
            SELECT DISTINCT gc FROM GroupChat gc
            LEFT JOIN FETCH gc.members m
            LEFT JOIN FETCH m.user
            WHERE gc.isDirect = false
            AND EXISTS (SELECT m2 FROM GroupChatMember m2 WHERE m2.groupChat = gc AND LOWER(m2.user.email) = LOWER(:email) AND m2.isHidden = false)
            """)
    List<GroupChat> findGroupChatsForUser(@Param("email") String email);

    @Query("""
            SELECT DISTINCT gc FROM GroupChat gc
            LEFT JOIN FETCH gc.members m
            LEFT JOIN FETCH m.user
            WHERE gc.isDirect = true
            AND EXISTS (SELECT m2 FROM GroupChatMember m2 WHERE m2.groupChat = gc AND LOWER(m2.user.email) = LOWER(:email) AND m2.isHidden = false)
            """)
    List<GroupChat> findDirectChatsForUser(@Param("email") String email);

    @Query("""
            SELECT DISTINCT gc FROM GroupChat gc
            LEFT JOIN FETCH gc.members m
            LEFT JOIN FETCH m.user
            WHERE gc.groupChatId = :id
            """)
    Optional<GroupChat> findWithMembersById(@Param("id") Long id);

}
