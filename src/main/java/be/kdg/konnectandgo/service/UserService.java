package be.kdg.konnectandgo.service;

import be.kdg.konnectandgo.controller.api.dto.RegisterUserRequest;
import be.kdg.konnectandgo.domain.User;
import be.kdg.konnectandgo.domain.UserRole;
import be.kdg.konnectandgo.repository.TravelGroupRepository;
import be.kdg.konnectandgo.repository.UserRepository;
import org.springframework.stereotype.Service;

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

    public void registerUser(RegisterUserRequest request) {
        String normalizedEmail = normalizeEmail(request.email());

        if (!request.password().equals(request.confirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match");
        }
        if (isAllowedStudentEmail(normalizedEmail)) {
            throw new IllegalArgumentException("Email must end with " + ALLOWED_EMAIL_DOMAIN);
        }
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new IllegalArgumentException("Email is already in use");
        }

        User user = new User();
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setBirthday(request.birthday());
        user.setEmail(normalizedEmail);
        user.setProgram(request.program());
        user.setPasswordHash(request.password());
        user.setRole(UserRole.USER);

        userRepository.save(user);
    }

    public User updateuser(Long id, User updatedUser) {
        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("No user found: "));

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

    public Optional<User> getUserById(Long userId) {
        return userRepository.findById(userId);
    }

    public void deleteUser(Long userId) {
        userRepository.deleteById(userId);
    }

    public void suspendUser(Long userId) {
    }

    public double calculateUserCO2(Long userId) {
        return 0;
    }

    public boolean isAllowedStudentEmail(String email) {
        return email == null || !email.toLowerCase(Locale.ROOT).endsWith(ALLOWED_EMAIL_DOMAIN);
    }

    private String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }
}
