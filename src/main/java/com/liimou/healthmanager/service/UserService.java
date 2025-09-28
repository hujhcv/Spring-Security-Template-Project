package com.liimou.healthmanager.service;

import com.liimou.healthmanager.model.User;

public interface UserService {

    User getUserByUsername(String username);

    User getUserByUserID(Long userID);

    void addUser(User user);
}
