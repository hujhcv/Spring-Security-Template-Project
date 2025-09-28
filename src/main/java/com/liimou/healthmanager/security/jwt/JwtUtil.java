package com.liimou.healthmanager.security.jwt;

import com.liimou.healthmanager.entity.JwtUserInfo;
import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

import javax.crypto.SecretKey;
import java.util.*;
import java.util.function.Function;

@Component // 使类可以通过 @Autowired 注入
@ConfigurationProperties(prefix = "jwt") // 可以读取配置文件中的值
@Data // 使用 Lombok 添加geter/seter方法，@ConfigurationProperties 需要用到这些方法
@Validated // 开启参数校验
public class JwtUtil {

    @NotBlank(message = "JWT 密钥不能为空")
    private String secret = "default-secret";

    @Min(value = 1000, message = "过期时间不能小于1秒")
    private long expiration = 86400000L;

    @NotBlank
    private String issuer = "my-spring-boot-app"; // 发行方

    // 获取密钥
    private SecretKey getSignKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secret);
        return Keys.hmacShaKeyFor(keyBytes);
    }

//    public String generateToken(String userID) { // 用户ID
//        Map<String, Object> claims = new HashMap<>();
//        // claims.put("sub", subject);
//        return generateToken(claims, userID);
//    }
//
//    public String generateToken(Map<String, Object> claims, String userID) {
//        return Jwts.builder()
//                .subject(userID)
//                .claims(claims)
//                .issuer(issuer)
//                .issuedAt(new Date(System.currentTimeMillis()))
//                .expiration(new Date(System.currentTimeMillis()+expiration))
//                .signWith(getSignKey())  // 如果是 SecretKey（HMAC）→ 自动用 HS256 / HS384 / HS512
//                .compact();
//    }

//    List<String> roles = Arrays.asList("ROLE_USER", "ROLE_ADMIN");
//    List<String> authorities = Arrays.asList("user:read", "user:write", "admin:delete");

//    public String generateToken(String userID, Collection<String> roles, Collection<String> authorities) {
//
//        return Jwts.builder()
//                .subject(userID)
//                .claim("roles", roles)              // ✅ 写入角色
//                .claim("authorities", authorities)  // ✅ 写入权限
//                .issuedAt(new Date(System.currentTimeMillis()))
//                .expiration(new Date(System.currentTimeMillis()+expiration))
//                .signWith(getSignKey())
//                .compact();
//    }


    public String generateToken(JwtUserInfo jwtUserInfo) {

        return Jwts.builder()
                .subject(jwtUserInfo.getUserID())
                .claim("roles", jwtUserInfo.getRoles())              // ✅ 写入角色
                .claim("authorities", jwtUserInfo.getAuthorities())  // ✅ 写入权限
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis()+expiration))
                .signWith(getSignKey())
                .compact();
    }


    public JwtUserInfo extractUserInfo(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(getSignKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            if(claims ==null){
                return null;
            }

            return JwtUserInfo.builder()
                    .userID(claims.getSubject())
                    .roles(claims.get("roles", List.class))
                    .authorities(claims.get("authorities", List.class))
                    .issuedAt(claims.getIssuedAt())
                    .expiresAt(claims.getExpiration())
                    .build();
        }
        catch (JwtException e) {
            return null;
        }
    }

    public Boolean isTokenExpired(Date date) {
        return date.before(new Date());
    }


//    public List<String> getRolesFromToken(String token) {
//        Claims claims = parseToken(token);
//        return claims.get("roles", List.class); // ✅ 读取角色
//    }
//
//    public List<String> getAuthoritiesFromToken(String token) {
//        Claims claims = parseToken(token);
//        return claims.get("authorities", List.class); // ✅ 读取权限
//    }
//
//    public String getUsernameFromToken(String token) {
//        Claims claims = parseToken(token);
//        return claims.getSubject();
//    }

//    public String extractUserID(String token) {
//        return extractClaim(token, Claims::getSubject);
//    }
//
//    public Date extractExpiration(String token) {
//        return extractClaim(token, Claims::getExpiration);
//    }
//
//    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
//        final Claims claims = extractClaims(token);
//        return claimsResolver.apply(claims);
//    }
//
//    public Claims extractClaims(String token) {
//        try {
//            return Jwts.parser()
//                    .verifyWith(getSignKey())
//                    .build()
//                    .parseSignedClaims(token)
//                    .getPayload();
//        }
//        catch (JwtException e) {
//            return null;
//        }
//    }
//
//    public Boolean isTokenExpired(String token) {
//        return extractExpiration(token).before(new Date());
//    }
//
//    public Boolean validateToken(String token, String userID) {
//        final String extractUserID = extractUserID(token);
//        return (extractUserID.equals(userID) && !isTokenExpired(token));
//    }

}
