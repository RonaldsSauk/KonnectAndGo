package be.kdg.konnectandgo.service;

import be.kdg.konnectandgo.domain.User;
import be.kdg.konnectandgo.repository.TravelGroupRepository;
import be.kdg.konnectandgo.repository.UserRepository;

public class UserServiceImpl implements UserService{

    private final UserRepository userRepository;
    private final TravelGroupRepository travelGroupRepository;

    public UserServiceImpl(UserRepository userRepository, TravelGroupRepository travelGroupRepository) {
        this.userRepository = userRepository;
        this.travelGroupRepository = travelGroupRepository;
    }


    @Override
    public User RegisterUser(User user) {
        return null;
    }

    @Override
    public User updateuser(Long id, User updatedUser) {
        return null;
    }

    @Override
    public void deleteUser(Long id) {

    }

    @Override
    public void suspendUser(Long id) {

    }

    @Override
    public double calculateUserCO2(Long id) {
        return 0;
    }
}
