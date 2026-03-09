package be.kdg.konnectandgo.service;

import be.kdg.konnectandgo.domain.User;

public interface UserService {

    User RegisterUser(User user);
    User updateuser(Long id, User updatedUser);
    void deleteUser(Long id);
    void suspendUser(Long id);
    double calculateUserCO2(Long id);
}
