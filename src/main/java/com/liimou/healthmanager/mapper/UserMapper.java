package com.liimou.healthmanager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.liimou.healthmanager.model.Role;
import com.liimou.healthmanager.model.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface UserMapper extends BaseMapper<User> {

    @Select("SELECT r.* FROM roles r "+
            "JOIN users_roles ur ON r.id = ur.role_id "+
            "WHERE ur.user_id = #{userID}")
    List<Role> selectRolesByUserID(Long userID);

    @Select("SELECT u.* FROM users u WHERE u.name = #{username}")
    User selectByUserName(String username);
}
