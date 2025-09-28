package com.liimou.healthmanager.model;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("users_roles")
public class UserRole {
    private Long userID;
    private Long roleID;
}
