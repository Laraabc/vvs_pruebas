package model.entities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import es.udc.paproject.backend.Application;
import es.udc.paproject.backend.model.entities.User;
import es.udc.paproject.backend.model.entities.UserDao;

@SpringBootTest(classes = Application.class)
@ActiveProfiles("test")
@Transactional
class UserDaoIntegrationTest {

    @Autowired
    private UserDao userDao;

    private String userName;
    private String unknownUserName;

    @BeforeEach
    void setUp() {
        userName = "user";
        unknownUserName = "unknownUser";

        User user = new User(userName, "password", "Alice", "Smith", userName + "@example.com");
        user.setRole(User.RoleType.USER);
        userDao.save(user);
    }

    @Test
    void testExistsByUserNameReturnsTrueForAnExistingUser() {
        assertTrue(userDao.existsByUserName(userName));
    }

    @Test
    void testExistsByUserNameReturnsFalseForAnUnknownUser() {
        assertFalse(userDao.existsByUserName(unknownUserName));
    }

    @Test
    void testFindByUserNameReturnsTheMatchingUser() {
        assertEquals(userName, userDao.findByUserName(userName).orElseThrow().getUserName());
    }

    @Test
    void testFindByUserNameReturnsEmptyForAnUnknownUser() {
        assertTrue(userDao.findByUserName(unknownUserName).isEmpty());
    }
}
