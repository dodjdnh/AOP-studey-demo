package com.cl0.aop_demo.repository;

import com.cl0.aop_demo.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
}
