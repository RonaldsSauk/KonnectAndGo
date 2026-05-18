package be.kdg.konnectandgo.repository;

import be.kdg.konnectandgo.domain.GroupChatMember;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GroupChatMemberRepository extends JpaRepository<GroupChatMember, Long> {

    boolean existsByGroupChat_GroupChatIdAndUser_UserId(Long groupChatId, Long userId);

    void deleteByGroupChat_GroupChatIdAndUser_UserId(Long groupChatId, Long userId);

    Optional<GroupChatMember> findByGroupChat_GroupChatIdAndUser_UserId(Long groupChatId, Long userId);

    List<GroupChatMember> findByGroupChat_GroupChatId(Long groupChatId);

    List<GroupChatMember> findByUser_UserId(Long userId);
}
