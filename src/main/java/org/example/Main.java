package org.example;

import org.example.dao.UserDao;
import org.example.dao.UserDaoImpl;
import org.example.entity.User;
import org.example.service.UserService;
import org.example.utility.HibernateUtility;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Main {
    private static final UserDao userDao = new UserDaoImpl();
    private static final UserService userService = new UserService(userDao);
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        while (true) {
            printMenu();
            int choice = readIntInput();
            scanner.nextLine();
            switch (choice) {
                case 1:
                    createUser();
                    break;
                case 2:
                    findUserById();
                    break;
                case 3:
                    updateUser();
                    break;
                case 4:
                    deleteUser();
                    break;
                case 5:
                    findAllUsers();
                    break;
                case 0:
                    System.out.println("Exiting application.");
                    HibernateUtility.shutdown();
                    scanner.close();
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n --- Menu ---");
        System.out.println("1. Create User");
        System.out.println("2. Find User by ID");
        System.out.println("3. Update User");
        System.out.println("4. Delete User");
        System.out.println("5. Find All Users");
        System.out.println("0. Exit");
        System.out.print("Enter your choice: ");
    }

    private static void createUser() {
        try {
            System.out.print("Enter name: ");
            String name = scanner.nextLine();
            System.out.print("Enter email: ");
            String email = scanner.nextLine();
            System.out.print("Enter age: ");
            int age = readIntInput();
            scanner.nextLine();

            userService.createUser(name, email, age);
            System.out.println("User created successfully!");
        } catch (IllegalArgumentException e) {

            System.out.println("Error creating user: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("An unexpected error occurred: " + e.getMessage());
        }
    }

    private static void findUserById() {
        System.out.print("Enter user ID to find: ");
        long id = readLongInput();
        scanner.nextLine();

        Optional<User> userOptional = userService.findUserById(id);
        if (userOptional.isPresent()) {
            System.out.println("User found: " + userOptional.get());
        } else {
            System.out.println("User with ID " + id + " not found.");
        }
    }

    private static void updateUser() {
        try {
            System.out.print("Enter user ID to update: ");
            long id = readLongInput();
            scanner.nextLine();

            System.out.print("Enter new name: ");
            String newName = scanner.nextLine();
            System.out.print("Enter new email: ");
            String newEmail = scanner.nextLine();
            System.out.print("Enter new age: ");
            int newAge = readIntInput();
            scanner.nextLine();

            userService.updateUser(id, newName, newEmail, newAge);
            System.out.println("User updated successfully!");
        } catch (IllegalArgumentException e) {
            System.out.println("Error updating user: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("An unexpected error occurred: " + e.getMessage());
        }
    }

    private static void deleteUser() {
        System.out.print("Enter user ID to delete: ");
        long id = readLongInput();
        scanner.nextLine();
        boolean isDeleted = userService.deleteUser(id);
        if (isDeleted) {
            System.out.println("User deleted successfully.");
        } else {
            System.out.println("User with ID " + id + " not found.");
        }
    }

    private static void findAllUsers() {
        List<User> users = userService.findAllUsers();
        if (users.isEmpty()) {
            System.out.println("No users found.");
        } else {
            System.out.println("--- All Users ---");
            users.forEach(System.out::println);
        }
    }

    private static int readIntInput() {
        while (!scanner.hasNextInt()) {
            System.out.println("That's not a valid number. Please try again.");
            scanner.next();
        }
        return scanner.nextInt();
    }

    private static long readLongInput() {
        while (!scanner.hasNextLong()) {
            System.out.println("That's not a valid ID. Please try again.");
            scanner.next();
        }
        return scanner.nextLong();
    }
}