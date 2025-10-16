package org.example.service;

import org.example.dao.UserDao;
import org.example.entity.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserDao userDaoMock;

    @InjectMocks
    private UserService userService;

    @Test
    void createUser_whenValidData_shouldCallDaoSaveAndReturnUser() {
        String name = "AB CD";
        String email = "abcd@google.com";
        int age = 30;

        User createdUser = userService.createUser(name, email, age);

        verify(userDaoMock, times(1)).save(any(User.class));

        assertNotNull(createdUser);
        assertEquals(name, createdUser.getName());
        assertEquals(email, createdUser.getEmail());
    }

    @Test
    void createUser_whenNameIsBlank_shouldThrowException() {

        assertThrows(IllegalArgumentException.class, () -> {
            userService.createUser("", "test@google.com", 25);
        });

        verify(userDaoMock, never()).save(any());
    }


    @Test
    void updateUser_whenUserExists_shouldUpdateUser() {
        long userId = 1L;
        User existingUser = new User("Old Name", "old@gmail.com", 20);
        existingUser.setId(userId);

        when(userDaoMock.findById(userId)).thenReturn(Optional.of(existingUser));

        User updatedUser = userService.updateUser(userId, "New Name", "new@gmail.com", 30);

        verify(userDaoMock).findById(userId);
        verify(userDaoMock).update(any(User.class));

        assertEquals("New Name", updatedUser.getName());
        assertEquals(30, updatedUser.getAge());
    }

    @Test
    void updateUser_whenUserDoesNotExist_shouldThrowException() {
        long nonExistentId = 999L;
        when(userDaoMock.findById(nonExistentId)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> {
            userService.updateUser(nonExistentId, "Any Name", "any@gmail.com", 30);
        });

        verify(userDaoMock, never()).update(any());
    }


    @Test
    void deleteUser_whenUserExists_shouldReturnTrue() {
        long userId = 1L;
        User userToDelete = new User();
        userToDelete.setId(userId);
        when(userDaoMock.findById(userId)).thenReturn(Optional.of(userToDelete));

        boolean result = userService.deleteUser(userId);

        assertTrue(result);
        verify(userDaoMock).delete(userToDelete);
    }

    @Test
    void deleteUser_whenUserDoesNotExist_shouldReturnFalse() {
        long nonExistentId = 999L;
        when(userDaoMock.findById(nonExistentId)).thenReturn(Optional.empty());

        boolean result = userService.deleteUser(nonExistentId);
        assertFalse(result);
        verify(userDaoMock, never()).delete(any());
    }

    @Test
    void findAllUsers_shouldCallDaoFindAll() {
        when(userDaoMock.findAll()).thenReturn(List.of(new User(), new User()));

        List<User> users = userService.findAllUsers();

        assertEquals(2, users.size());
        verify(userDaoMock).findAll();
    }
}