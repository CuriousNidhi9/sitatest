package com.nidhichandna.userservice.service;

import com.nidhichandna.userservice.dto.UserDTO;
import com.nidhichandna.userservice.exception.UserNotFoundException;
import com.nidhichandna.userservice.model.User;
import com.nidhichandna.userservice.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User createUser(UserDTO dto) {
        User user = new User(dto.username(), dto.password(), dto.email());
        return userRepository.save(user);
    }

    public User getUserById(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new UserNotFoundException(id));
    }

    public User updateUser(Long id, UserDTO dto) {
        User user = getUserById(id);
        user.setUsername(dto.username());
        user.setPassword(dto.password());
        user.setEmail(dto.email());
        return userRepository.save(user);
    }

    public void deleteUser(Long id) {
        User user = getUserById(id);
        userRepository.delete(user);
    }
}
