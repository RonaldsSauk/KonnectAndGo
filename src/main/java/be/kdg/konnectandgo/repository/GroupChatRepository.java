package be.kdg.konnectandgo.repository;

import be.kdg.konnectandgo.domain.GroupChat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GroupChatRepository extends JpaRepository<GroupChat, Long> {

    List<GroupChat> findByMembers_User_EmailIgnoreCase(String email);

    boolean existsByGroupChatIdAndMembers_User_EmailIgnoreCase(Long groupChatId, String email);
}
