package be.kdg.konnectandgo.service;

import be.kdg.konnectandgo.domain.TravelGroup;
import be.kdg.konnectandgo.domain.User;
import be.kdg.konnectandgo.domain.UserRole;
import be.kdg.konnectandgo.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;


@Service
public class UserService {

    private final UserRepository userRepository;
    private final TravelGroupRepository travelGroupRepository;
    private final TravelGroupMemberRepository travelGroupMemberRepository;
    private final MessageRepository messageRepository;
    private final ReportRepository reportRepository;
    private final JoinRequestRepository joinRequestRepository;

    public UserService(UserRepository userRepository,
                       TravelGroupRepository travelGroupRepository,
                       TravelGroupMemberRepository travelGroupMemberRepository,
                       MessageRepository messageRepository,
                       ReportRepository reportRepository,
                       JoinRequestRepository joinRequestRepository) {
        this.userRepository = userRepository;
        this.travelGroupRepository = travelGroupRepository;
        this.travelGroupMemberRepository = travelGroupMemberRepository;
        this.messageRepository = messageRepository;
        this.reportRepository = reportRepository;
        this.joinRequestRepository = joinRequestRepository;
    }

    public long getUserCount() {
        return userRepository.count();
    }

    @Transactional
    public boolean updateUserRole(Long userId, UserRole role) {
        return getUserById(userId).map(user -> {
            user.setRole(role);
            userRepository.save(user);
            return true;
        }).orElse(false);
    }

    @Transactional
    public boolean updateUserRole(Long userId, String roleStr) {
        try {
            return updateUserRole(userId, UserRole.valueOf(roleStr.toUpperCase()));
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    public void completeUserProfile(String email, LocalDate birthday, String program) {
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found with email: " + email));

        user.setBirthday(birthday);
        user.setProgram(program);
        userRepository.save(user);
    }

    public void updateUserProfile(Long userId, String firstName, String lastName, LocalDate birthday) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("No user found with ID: " + userId));
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setBirthday(birthday);
        userRepository.save(user);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public Optional<User> getUserByEmail(String username) {
        return userRepository.findByEmailIgnoreCase(username);
    }

    public Optional<User> getUserByOriginalId(String originalId) {
        return userRepository.findByOriginalId(originalId);
    }

    public Optional<User> getUserById(Long userId) {
        return userRepository.findById(userId);
    }

    @Transactional
    public void deleteUser(Long userId) {
        // Remove reports involving this user
        reportRepository.deleteByReportedUserUserId(userId);
        reportRepository.deleteByReportedByUserId(userId);

        // Remove join requests made by this user
        joinRequestRepository.deleteByRequesterUserId(userId);

        // Remove messages sent by this user
        messageRepository.deleteBySenderUserId(userId);

        // Remove memberships in travel groups where user is a member
        travelGroupMemberRepository.deleteByUserUserId(userId);

        // Delete travel groups hosted by this user (cascades to group chat → messages + members)
        List<TravelGroup> hostedGroups = travelGroupRepository.findByHostUserId(userId);
        travelGroupRepository.deleteAll(hostedGroups);

        // Delete the user (DB cascade removes group_chat_members)
        userRepository.deleteById(userId);
    }

    public void suspendUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));
        user.suspend();
        userRepository.save(user);
    }

    public void blockUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));
        user.block();
        userRepository.save(user);
    }

    public void activateUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));
        user.activate();
        userRepository.save(user);
    }

    public void saveUser(User user) {
        userRepository.save(user);
    }

}
