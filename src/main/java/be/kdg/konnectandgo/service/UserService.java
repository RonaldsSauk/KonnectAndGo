package be.kdg.konnectandgo.service;

import be.kdg.konnectandgo.controller.api.dto.RegisterUserRequest;
import be.kdg.konnectandgo.domain.User;
import be.kdg.konnectandgo.domain.UserRole;
import be.kdg.konnectandgo.repository.TravelGroupRepository;
import be.kdg.konnectandgo.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Optional;


@Service
public class UserService {

    private static final String ALLOWED_EMAIL_DOMAIN = "@student.kdg.be";

    private final UserRepository userRepository;
    private final TravelGroupRepository travelGroupRepository;

    public UserService(UserRepository userRepository, TravelGroupRepository travelGroupRepository) {
        this.userRepository = userRepository;
        this.travelGroupRepository = travelGroupRepository;
    }

    public void completeUserProfile(String email, LocalDate birthday, String program) {
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found with email: " + email));

        user.setBirthday(birthday);
        user.setProgram(program);
        userRepository.save(user);
    }

    public User updateuser(Long id, User updatedUser) {
        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("No user found with ID: " + id));

        existingUser.setFirstName(updatedUser.getFirstName());
        existingUser.setLastName(updatedUser.getLastName());
        existingUser.setBirthday(updatedUser.getBirthday());
        existingUser.setProgram(updatedUser.getProgram());

        return userRepository.save(existingUser);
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

    public void deleteUser(Long userId) {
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

    public double calculateUserCO2(Long userId) {
        return 0;
    }

    public boolean isAllowedStudentEmail(String email) {
        return email != null && email.toLowerCase(Locale.ROOT).endsWith(ALLOWED_EMAIL_DOMAIN);
    }

    private String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }
}
