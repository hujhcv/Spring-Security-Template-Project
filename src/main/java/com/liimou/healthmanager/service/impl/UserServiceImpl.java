package com.liimou.healthmanager.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.liimou.healthmanager.mapper.UserMapper;
import com.liimou.healthmanager.model.Role;
import com.liimou.healthmanager.model.User;
import com.liimou.healthmanager.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Override
    public User getUserByUsername(String username) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username);

        User user = userMapper.selectOne(queryWrapper);

        if (user != null) {
            List<Role> roles = userMapper.selectRolesByUserID(user.getId());
            user.setRoles(roles);
        }

        return user;
    }

    @Override
    public User getUserByUserID(Long userID) {
        User user = userMapper.selectById(userID);

        if (user != null) {
            List<Role> roles = userMapper.selectRolesByUserID(user.getId());
        }

        return user;
    }

    @Override
    public void addUser(User user) {
        userMapper.insert(user);
    }
}
