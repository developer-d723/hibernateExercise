package org.example.service;

import org.example.dao.UserDao;
import org.example.entity.User;

import java.util.List;
import java.util.Optional;


public class UserService {

    private final UserDao userDao;

    public UserService(UserDao userDao) {
        this.userDao = userDao;
    }


    public User createUser(String name, String email, int age) {
        validate(name, email, age);
        User newUser = new User(name, email, age);
        userDao.save(newUser);
        return newUser;
    }


    public Optional<User> findUserById(Long id) {
        return userDao.findById(id);
    }


    public List<User> findAllUsers() {
        return userDao.findAll();
    }


    public User updateUser(Long id, String newName, String newEmail, int newAge) {
        Optional<User> userOptional = userDao.findById(id);
        if (userOptional.isEmpty()) {
            throw new IllegalArgumentException("User with ID " + id + " not found.");
        }

        validate(newName, newEmail, newAge);

        User userToUpdate = userOptional.get();
        userToUpdate.setName(newName);
        userToUpdate.setEmail(newEmail);
        userToUpdate.setAge(newAge);

        userDao.update(userToUpdate);
        return userToUpdate;
    }


    public boolean deleteUser(Long id) {
        Optional<User> userOptional = userDao.findById(id);
        if (userOptional.isPresent()) {
            userDao.delete(userOptional.get());
            return true;
        }
        return false;
    }

    private void validate(String name, String email, int age) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Invalid email format.");
        }
        if (age <= 0) {
            throw new IllegalArgumentException("Age must be positive.");
        }
    }

}