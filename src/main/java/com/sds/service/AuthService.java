package com.sds.service;

import com.sds.dao.UserDAO;
import com.sds.model.User;
import org.mindrot.jbcrypt.BCrypt;

import java.util.Optional;

public class AuthService {

    private final UserDAO userDAO;

    public AuthService() {
        this.userDAO = new UserDAO();
    }

    public boolean register(String username, String rawPassword, String email, User.Role role) {
        if (username == null || username.trim().isEmpty()) {
            System.out.println("Username cannot be empty.");
            return false;
        }
        if (rawPassword == null || rawPassword.isEmpty()) {
            System.out.println("Password cannot be empty.");
            return false;
        }
        if (email == null || !email.contains("@")) {
            System.out.println("Invalid email format.");
            return false;
        }
        if (role == null) {
            System.out.println("Role is required.");
            return false;
        }

        if (userDAO.findByUsername(username).isPresent()) {
            System.out.println("Username already exists!");
            return false;
        }

        String hashedPassword = BCrypt.hashpw(rawPassword, BCrypt.gensalt());

        User newUser = new User();
        newUser.setUsername(username.trim());
        newUser.setPassword(hashedPassword);
        newUser.setEmail(email.trim());
        newUser.setRole(role);

        return userDAO.save(newUser);
    }

    public Optional<User> login(String username, String rawPassword) {
        if (username == null || rawPassword == null) {
            System.out.println("Username and password are required.");
            return Optional.empty();
        }
        Optional<User> userOpt = userDAO.findByUsername(username);

        if (userOpt.isPresent()) {
            User user = userOpt.get();
            String storedPassword = user.getPassword();
            if (storedPassword == null) {
                System.out.println("Invalid credentials.");
                return Optional.empty();
            }
            try {
                if (storedPassword.startsWith("$2") && BCrypt.checkpw(rawPassword, storedPassword)) {
                    return Optional.of(user);
                } else if (storedPassword.equals(rawPassword)) {
                    return Optional.of(user);
                } else {
                    System.out.println("Invalid credentials.");
                }
            } catch (Exception e) {
                if (storedPassword.equals(rawPassword)) {
                    return Optional.of(user);
                } else {
                    System.out.println("Invalid credentials.");
                }
            }
        } else {
            System.out.println("User not found.");
        }
        return Optional.empty();
    }
}
