package com.liimou.healthmanager.security;

import com.liimou.healthmanager.entity.JwtUserInfo;
import com.liimou.healthmanager.model.User;
import com.liimou.healthmanager.security.jwt.JwtUtil;
import com.liimou.healthmanager.service.UserService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collection;
import java.util.Collections;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final static String AUTHORIZATION_HEADER = "Authorization";
    private final static String BEARER_TOKEN = "Bearer ";

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

//        log.debug("➡️ Processing: {} {}", request.getMethod(), request.getRequestURI());

        String authorizationHeader = request.getHeader(AUTHORIZATION_HEADER);
        if (Objects.isNull(authorizationHeader) || !authorizationHeader.startsWith(BEARER_TOKEN)) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authorizationHeader.substring(BEARER_TOKEN.length());
        if (token.isBlank()) {
            filterChain.doFilter(request, response);
            return;
        }

        JwtUserInfo jwtUserInfo = jwtUtil.extractUserInfo(token);
        if(jwtUserInfo==null){
            filterChain.doFilter(request, response);
            return;
        }

        // 验证是否过期
        if(jwtUtil.isTokenExpired(jwtUserInfo.getExpiresAt())) {
            filterChain.doFilter(request, response);
            return;
        }


//        String userID = jwtUtil.extractUserID(token);
//
//        User user = userService.getUserByUserID(Long.parseLong(userID));
//
//        if(Objects.isNull(user)){
//            filterChain.doFilter(request, response);
//            return;
//        }
//        UserDetailsImpl userDetails=new UserDetailsImpl(user);

        // 注意，这里使用的是3个参数的构造方法，此构造方法将认证状态设置为true
//        UsernamePasswordAuthenticationToken authentication =
//                new UsernamePasswordAuthenticationToken(
//                        userDetails.getUsername(), userDetails.getPassword(), userDetails.getAuthorities());

        Collection<? extends GrantedAuthority> authorities = (jwtUserInfo.getRoles()!=null)
                ? jwtUserInfo.getRoles().stream()
                .map(SimpleGrantedAuthority::new) // ✅ String → SimpleGrantedAuthority
                .collect(Collectors.toList())  // 返回的是 List<SimpleGrantedAuthority>
                : Collections.emptyList();

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                       jwtUserInfo.getUserID(), null, authorities);

        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

        //将认证过了凭证保存到security的上下文中以便于在程序中使用
        SecurityContextHolder.getContext().setAuthentication(authentication);

        filterChain.doFilter(request, response);
    }
}
