package com.liimou.healthmanager.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Collection;
import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class JwtUserInfo {
    private String userID;
    private List<String> roles;
    private List<String> authorities;
    private Date issuedAt;
    private Date expiresAt;
}
