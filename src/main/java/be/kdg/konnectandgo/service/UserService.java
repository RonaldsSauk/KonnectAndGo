package be.kdg.konnectandgo.service;

import be.kdg.konnectandgo.domain.User;
import be.kdg.konnectandgo.repository.TravelGroupRepository;
import be.kdg.konnectandgo.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final TravelGroupRepository travelGroupRepository;

    public UserService(UserRepository userRepository, TravelGroupRepository travelGroupRepository) {
        this.userRepository = userRepository;
        this.travelGroupRepository = travelGroupRepository;
    }

    public User registerUser(User user) {
        return null;
    }

    public User updateUser(Long userId, User updatedUser) {
        return null;
    }

    public void deleteUser(Long userId) {
    }

    public void suspendUser(Long userId) {
    }

    public double calculateUserCO2(Long userId) {
        return 0;
    }
}
