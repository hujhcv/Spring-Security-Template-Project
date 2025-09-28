package com.liimou.healthmanager.controller;

import com.liimou.healthmanager.common.Result;
import com.liimou.healthmanager.entity.JwtUserInfo;
import com.liimou.healthmanager.entity.LoginRequest;
import com.liimou.healthmanager.entity.RegisterRequest;
import com.liimou.healthmanager.model.Role;
import com.liimou.healthmanager.model.User;
import com.liimou.healthmanager.security.jwt.JwtUtil;
import com.liimou.healthmanager.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

//    @Autowired
//    AuthenticationManager authenticationManager;

    @Autowired
    PasswordEncoder  passwordEncoder;

    @Autowired
    UserService userService;

    @Autowired
    JwtUtil jwtUtil;

    @GetMapping("/welcome")
    public Result<Object> welcom(){
        return Result.success("Welcom this endpoint is not secure",null);
    }

//    @PreAuthorize("hasRole('admin')")
//    @GetMapping("/users/{id}")
//    public String getUserDetail(@PathVariable String id){
//        return "用户详情:" + id;
//    }

    @PostMapping("/register")
    public Result<Object> register(@RequestBody RegisterRequest request){

        if(request.getUsername().isEmpty() || request.getPassword().isEmpty()){
            return Result.error("用户名和密码不能为空！");
        }

        User u = userService.getUserByUsername(request.getUsername());
        if(u != null){
            return Result.error("该用户已经注册！");
        }

        String hashedPassword = passwordEncoder.encode(request.getPassword());
        User user = User.builder().username(request.getUsername()).password(hashedPassword).build();

        userService.addUser(user);

        return Result.success("注册成功",null);
    }


    @PostMapping("/login")
    public Result<Object> login(@RequestBody LoginRequest request){
//        UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(user.getName(),user.getPassword());
//        try {
//            authenticationManager.authenticate(authenticationToken);
//        }
//        catch (Exception e){
//            e.printStackTrace();
//        }
//         //上一步没有抛出异常说明认证成功，我们向用户颁发jwt令牌
//        return jwtUtil.generateToken(user.getId().toString());

        if(request.getUsername().isEmpty() || request.getPassword().isEmpty()){
            return Result.error("用户名和密码不能为空！");
        }

        User user = userService.getUserByUsername(request.getUsername());
        if(user == null){
            return Result.error("该用户未注册！");
        }

        if(!passwordEncoder.matches(request.getPassword(),user.getPassword())){
            return Result.error("密码错误！");
        }

//        System.out.println("123");
//        System.out.println(user.getUsername());
//        System.out.println(user.getPassword());
//
//        Authentication authentication = authenticationManager.authenticate(
//                new UsernamePasswordAuthenticationToken(user.getUsername(), user.getPassword())
//        );
//        if (authentication.isAuthenticated()) {
//            return jwtUtil.generateToken(user.getId().toString());
//        } else {
//            throw new UsernameNotFoundException("Invalid user request!");
//        }

        List<String> roles = user.getRoles() != null
                ? user.getRoles().stream()
                .map(Role::getName) // 👈 只取角色名，不要包装成 GrantedAuthority
                .collect(Collectors.toList())
                : Collections.emptyList();

        JwtUserInfo jwtUserInfo = JwtUserInfo.builder()
                .userID(user.getId().toString())
                .roles(roles)
                .build();

        return Result.success("登录成功",jwtUtil.generateToken(jwtUserInfo));
    }

    @GetMapping("/auth_test")
    public Result<Object> authTest(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if(authentication == null){
            return Result.error("JWT 认证失败！");
        }

//        if (authentication != null && authentication.isAuthenticated()) {
//            Object principal = authentication.getPrincipal();
//
//            if (principal instanceof UserDetails) {
//                String username = ((UserDetails) principal).getUsername();
//                return "当前用户: " + username;
//            } else if (principal instanceof String) {
//                return "当前用户: " + principal; // 通常是 "anonymousUser" 或用户名
//            }
//        }

        System.out.println("认证信息： "+authentication.getPrincipal());
        System.out.println("授权信息： "+authentication.getAuthorities());

        return Result.success("JWT 认证成功",null);
    }

    @PreAuthorize("hasRole('admin')") // 用注解的方式要求权限，也可以在 SecurityConfig 中通过.requestMatchers("/user//auth_admin").hasAuthority("ROLE_ADMIN") 配置，不过在这里注解更直观
    @GetMapping("/auth_admin")
    public Result<Object> authAdmin(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if(authentication == null){
            return Result.error("JWT 认证授权失败！");
        }

//        if (authentication != null && authentication.isAuthenticated()) {
//            Object principal = authentication.getPrincipal();
//
//            if (principal instanceof UserDetails) {
//                String username = ((UserDetails) principal).getUsername();
//                return "当前用户: " + username;
//            } else if (principal instanceof String) {
//                return "当前用户: " + principal; // 通常是 "anonymousUser" 或用户名
//            }
//        }

        System.out.println("认证信息： "+authentication.getPrincipal());
        System.out.println("授权信息： "+authentication.getAuthorities());

        return Result.success("JWT 认证授权成功",null);
    }

//    @GetMapping("/welcome")
//    public Result<Object> welcome() {
//
////        // SecurityContextHolder 是一个存储安全上下文的工具类，提供了一个全局访问点，用于获取当前请求的安全上下文。
////// SecurityContext 是当前线程的安全上下文，包含了当前用户的认证信息（即 Authentication 对象）。
////        SecurityContext context = SecurityContextHolder.getContext();
////        Authentication authentication = context.getAuthentication();
////        User user = (User ) authenticate.getPrincipal();
//
//        return Result.success();
//    }

//    @PostMapping("/addNewUser")
//    public String addNewUser(@RequestBody UserInfo userInfo) {
//        return service.addUser(userInfo);
//    }
//
//    // Removed the role checks here as they are already managed in SecurityConfig
//
//    @PostMapping("/generateToken")
//    public String authenticateAndGetToken(@RequestBody AuthRequest authRequest) {
//        Authentication authentication = authenticationManager.authenticate(
//                new UsernamePasswordAuthenticationToken(authRequest.getUsername(), authRequest.getPassword())
//        );
//        if (authentication.isAuthenticated()) {
//            return jwtService.generateToken(authRequest.getUsername());
//        } else {
//            throw new UsernameNotFoundException("Invalid user request!");
//        }
//    }

}
