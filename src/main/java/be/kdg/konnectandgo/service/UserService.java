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


    public User RegisterUser(User user) {
        return null;
    }

    public User updateuser(Long id, User updatedUser) {
        return null;
    }

    public void deleteUser(Long id) {

    }

    public void suspendUser(Long id) {

    }

    public double calculateUserCO2(Long id) {
        return 0;
    }
}
