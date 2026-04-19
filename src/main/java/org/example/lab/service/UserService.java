package org.example.lab.service;

import org.example.lab.common.PageBean;
import org.example.lab.entity.User;

public interface UserService {
    void register(User user);

    User login(String username, String password);

    void logout();

    User getCurrentUser();

    void updateUser(User user);

    void changePassword(Integer userId, String oldPassword, String newPassword);

    void disableUser(Integer userId);

    void enableUser(Integer userId);

    void deleteUser(Integer userId);

    PageBean getUsersByPage(Integer page, Integer pageSize);

    User getUserById(Integer userId);
}
