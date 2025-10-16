package org.example.dao;

import org.example.entity.User;
import org.example.utility.HibernateUtility;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.junit.jupiter.api.*;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
class UserDaoImplIntegrationTest {

    @Container
    public static PostgreSQLContainer<?> postgreSQLContainer = new PostgreSQLContainer<>("postgres:18-alpine")
            .withDatabaseName("user_db_test")
            .withUsername("myuser_test")
            .withPassword("mypassword_test");

    private static SessionFactory sessionFactory;
    private UserDao userDao;

    @BeforeAll
    static void beforeAll() {

        Configuration configuration = new Configuration()
                .configure("hibernate-test.cfg.xml")
                .setProperty("hibernate.connection.url", postgreSQLContainer.getJdbcUrl())
                .setProperty("hibernate.connection.username", postgreSQLContainer.getUsername())
                .setProperty("hibernate.connection.password", postgreSQLContainer.getPassword());

        sessionFactory = configuration.buildSessionFactory();
        HibernateUtility.setSessionFactory(sessionFactory);
    }


    @BeforeEach
    void setUp() {
        userDao = new UserDaoImpl();

        try (var session = sessionFactory.openSession()) {
            var transaction = session.beginTransaction();
            session.createMutationQuery("DELETE FROM User").executeUpdate();
            transaction.commit();
        }
    }

    @Test
    void saveAndFindById_ShouldSaveAndReturnUser() {
        User user = new User("Abc Defg", "abc@gmail.com", 20);
        userDao.save(user);
        Optional<User> foundUserOpt = userDao.findById(user.getId());

        assertTrue(foundUserOpt.isPresent());
        User foundUser = foundUserOpt.get();
        assertEquals("Abc Defg", foundUser.getName());
        assertEquals("abc@gmail.com", foundUser.getEmail());
    }


    @Test
    void update_ShouldChangeUserDataInDatabase() {
        User originalUser = new User("AA BB", "aabb@gmail.com", 20);
        userDao.save(originalUser);

        originalUser.setName("AAA BBB");
        originalUser.setAge(30);

        userDao.update(originalUser);

        Optional<User> updatedUserOpt = userDao.findById(originalUser.getId());
        assertTrue(updatedUserOpt.isPresent(), "User should be in db after update");
        User updatedUser = updatedUserOpt.get();

        assertEquals("AAA BBB", updatedUser.getName());
        assertEquals(30, updatedUser.getAge());
        assertEquals("aabb@gmail.com", updatedUser.getEmail());
    }


    @Test
    void delete_ShouldRemoveUserFromDatabase() {
        User userToDelete = new User("Some User", "someuser@gmail.com", 20);
        userDao.save(userToDelete);
        Long userId = userToDelete.getId();
        assertNotNull(userId, "ID should present");

        userDao.delete(userToDelete);

        Optional<User> deletedUserOpt = userDao.findById(userId);
        assertFalse(deletedUserOpt.isPresent(), "User should be deleted from db");
    }


    @Test
    void findAll_WhenUsersExist_ShouldReturnListOfUsers() {
        User user1 = new User("A1", "a1@gmail.com", 25);
        User user2 = new User("B2", "b2@gmail.com", 30);
        userDao.save(user1);
        userDao.save(user2);

        List<User> users = userDao.findAll();

        assertNotNull(users);
        assertEquals(2, users.size(), "List should contain 2 users");
        assertTrue(users.stream().anyMatch(u -> u.getEmail().equals("a1@gmail.com")));
        assertTrue(users.stream().anyMatch(u -> u.getEmail().equals("b2@gmail.com")));
    }


    @Test
    void findAll_WhenNoUsersExist_ShouldReturnEmptyList() {
        List<User> users = userDao.findAll();

        assertNotNull(users);
        assertTrue(users.isEmpty(), "List should be empty when there is no users");
    }


    @AfterAll
    static void afterAll() {
        if (sessionFactory != null) {
            sessionFactory.close();
        }
    }
}