package be.kdg.konnectandgo.repository;

import be.kdg.konnectandgo.domain.TravelGroupMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface TravelGroupMemberRepository extends JpaRepository<TravelGroupMember, Long> {

    @Modifying(clearAutomatically = true)
    @Query("DELETE FROM TravelGroupMember m WHERE m.user.userId = :userId")
    void deleteByUserUserId(@Param("userId") Long userId);

    Optional<TravelGroupMember> findByTravelGroup_TravelGroupIdAndUser_UserId(Long groupId, Long userId);
}
