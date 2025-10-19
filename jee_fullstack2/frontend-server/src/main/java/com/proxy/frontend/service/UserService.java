package com.proxy.frontend.service;

import com.proxy.frontend.dao.UserDao;
import com.proxy.frontend.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.SQLException;
import java.util.List;

@Service
public class UserService {
    
    @Autowired
    private UserDao userDao;
    
    public boolean registerUser(User user) {
        try {
            System.out.println("Attempting to register user: " + user.getUsername());
            // 检查用户名是否已存在
            User existingUser = userDao.findByUsername(user.getUsername());
            if (existingUser != null) {
                System.out.println("Registration failed: Username already exists: " + user.getUsername());
                return false;
            }
            userDao.save(user);
            System.out.println("User registered successfully: " + user.getUsername());
            return true;
        } catch (SQLException e) {
            System.err.println("Registration failed with SQL exception: " + e.getMessage());
            e.printStackTrace();
            return false;
        } catch (Exception e) {
            System.err.println("Registration failed with exception: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    public User authenticateUser(String username, String password) {
        try {
            System.out.println("Attempting to authenticate user: " + username);
            User user = userDao.findByUsername(username);
            if (user != null) {
                System.out.println("User found in database: " + user.getUsername());
                System.out.println("Database password: " + user.getPassword());
                System.out.println("Provided password: " + password);
                System.out.println("User active status: " + user.isActive());
                
                if (user.getPassword().equals(password)) {
                    System.out.println("Password matches");
                    if (user.isActive()) {
                        System.out.println("User is active, authentication successful");
                        return user;
                    } else {
                        System.out.println("User is not active");
                    }
                } else {
                    System.out.println("Password does not match");
                }
            } else {
                System.out.println("User not found in database: " + username);
            }
        } catch (SQLException e) {
            System.err.println("Authentication failed with SQL exception: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("Authentication failed with exception: " + e.getMessage());
            e.printStackTrace();
        }
        System.out.println("Authentication failed for user: " + username);
        return null;
    }
    
    public User getUserById(Long id) {
        try {
            return userDao.findById(id);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }
    
    public List<User> getAllUsers() {
        try {
            return userDao.findAll();
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }
}
