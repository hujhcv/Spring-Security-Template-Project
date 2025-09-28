package com.liimou.healthmanager.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data // Lombok 注解添加 getter/setter 方法
@Builder  // Lombok 注解添加链式构造方法
@NoArgsConstructor  // Lombok 注解添加无参数构造函数
@AllArgsConstructor  // Lombok 注解添加全参数构造函数
@TableName("users")  // MyBatis-Plus 注解，说明该类对应的是哪个表
public class User {
    @TableId(type = IdType.AUTO)  // MyBatis-Plus 注解，说明该字段是自增字段
    private Long id;
    private String username;
    private String password;
    private String email;
    private String phone;
    private Boolean enabled;

    @TableField(fill = FieldFill.INSERT) // MyBatis-Plus 注解，说明该字段在插入时自动填充，需要实现 MetaObjectHandler 接口才能实现自动插入时间
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE) // MyBatis-Plus 注解，说明该字段在更新时自动填充，需要实现 MetaObjectHandler 接口才能实现自动插入时间
    private LocalDateTime updatedAt;

    @TableField(exist = false) // MyBatis-Plus 注解，exist = false 说明以下变量在数据库表中是不存在的，不会在任何自动生成的 SQL 中包含它， 数据库表中没有的字段一定要加 @TableField(exist = false)注解，否则会报错。
    private List<Role> roles;
}
