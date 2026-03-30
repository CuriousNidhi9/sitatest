package com.nidhichandna.userservice.repository;

import com.nidhichandna.userservice.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
}
