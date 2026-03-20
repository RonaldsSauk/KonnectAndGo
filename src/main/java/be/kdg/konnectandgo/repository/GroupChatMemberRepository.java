package be.kdg.konnectandgo.repository;

import be.kdg.konnectandgo.domain.GroupChatMember;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GroupChatMemberRepository extends JpaRepository<GroupChatMember, Long> {

    boolean existsByGroupChat_GroupChatIdAndUser_UserId(Long groupChatId, Long userId);

    void deleteByGroupChat_GroupChatIdAndUser_UserId(Long groupChatId, Long userId);
}
