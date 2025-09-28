package com.liimou.healthmanager.handler;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component // 一定要加这个注解，才能注入到spring boot中
public class MyBatisPlusMetaObjectHandler implements MetaObjectHandler {

    @Override
    public void insertFill(MetaObject metaObject) {
        // 在所有数据插入过程中都会判断是否有 "createdAt" 和 "updatedAt" 字段，有的话自动填写当前时间
        // 同时"createdAt" 和 "updatedAt" 字段需要使用  @TableField(fill = FieldFill.INSERT) 或 @TableField(fill = FieldFill.INSERT_UPDATE) 注解
        this.strictInsertFill(metaObject, "createdAt", LocalDateTime.class, LocalDateTime.now());
        this.strictInsertFill(metaObject, "updatedAt", LocalDateTime.class, LocalDateTime.now());
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        // 在所有数据更新过程中都会判断是否有 "updatedAt" 字段，有的话自动填写当前时间
        // 同时字段需要使用  @TableField(fill = FieldFill.UPDATE) 或 @TableField(fill = FieldFill.INSERT_UPDATE) 注解
        this.strictUpdateFill(metaObject, "updatedAt", LocalDateTime.class, LocalDateTime.now());
    }
}
