package com.sim.classroom_companion.service;

import com.sim.classroom_companion.entity.User;
import com.sim.classroom_companion.repository.UserRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public void saveUser(Long telegramId, String username, String role) {

        User user = userRepository.findByTelegramId(telegramId)
                .orElse(new User());

        user.setTelegramId(telegramId);
        user.setUsername(username);
        user.setRole(role);

        userRepository.save(user);
    }
    public void addStudent(String username) {

        User user = new User();

        user.setUsername(username);

        user.setRole("STUDENT");

        user.setTelegramId(0L);

        userRepository.save(user);
    }
    public List<User> getAllStudents() {

        return userRepository.findAll()
                .stream()
                .filter(user ->
                        "STUDENT".equals(user.getRole()))
                .toList();
    }
}
