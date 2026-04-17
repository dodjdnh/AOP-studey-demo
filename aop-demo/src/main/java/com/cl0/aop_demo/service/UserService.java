package com.cl0.aop_demo.service;

import com.cl0.aop_demo.annotation.RequirePermission;
import com.cl0.aop_demo.model.User;
import com.cl0.aop_demo.repository.UserRepository;

// ✅ 仅保留 Spring 的事务注解，删除 jakarta.transaction.Transactional
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final LogService logService; // 注入 LogService，走代理

    public UserService(UserRepository userRepository, LogService logService) {
        this.userRepository = userRepository;
        this.logService = logService;
    }

    public User getUser(Long id) {
        return userRepository.findById(id).orElse(null);
    }

    public void createUser(User user) {
        userRepository.save(user);
    }

    @RequirePermission("ADMIN")
    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }

    public void createAndGet(User user) {
        createUser(user);
        User result = getUser(user.getId());
        System.out.println("创建并查询结果：" + result);
    }

    @Transactional
    public void createUserWithError(User user) {
        userRepository.save(user);
        if (true)
            throw new RuntimeException("模拟系统崩溃");
    }

    @Transactional
    public void createUserWithLog(User user) {
        userRepository.save(user);
        logService.saveLog("创建用户：" + user.getName()); // 经过代理，REQUIRES_NEW 生效
        if (true)
            throw new RuntimeException("主操作失败");
    }
}