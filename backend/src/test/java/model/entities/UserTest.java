package model.entities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

import es.udc.paproject.backend.model.entities.User;

class UserTest {

    @Test
    void testSetIdAndGetId() {
        User user = new User();
        user.setId(17L);

        assertEquals(17L, user.getId());
    }

    @Test
    void testSetIdToNullAndGetId() {
        User user = new User();
        user.setId(null);

        assertNull(user.getId());
    }

    @Test
    void testSetUserNameAndGetUserName() {
        User user = new User();
        user.setUserName("alice");

        assertEquals("alice", user.getUserName());
    }

    @Test
    void testSetUserNameToNullAndGetUserName() {
        User user = new User();
        user.setUserName(null);

        assertNull(user.getUserName());
    }

    @Test
    void testSetPasswordAndGetPassword() {
        User user = new User();
        user.setPassword("password");

        assertEquals("password", user.getPassword());
    }

    @Test
    void testSetPasswordToNullAndGetPassword() {
        User user = new User();
        user.setPassword(null);

        assertNull(user.getPassword());
    }

    @Test
    void testSetFirstNameAndGetFirstName() {
        User user = new User();
        user.setFirstName("Alice");

        assertEquals("Alice", user.getFirstName());
    }

    @Test
    void testSetFirstNameToNullAndGetFirstName() {
        User user = new User();
        user.setFirstName(null);

        assertNull(user.getFirstName());
    }

    @Test
    void testSetLastNameAndGetLastName() {
        User user = new User();
        user.setLastName("Smith");

        assertEquals("Smith", user.getLastName());
    }

    @Test
    void testSetLastNameToNullAndGetLastName() {
        User user = new User();
        user.setLastName(null);

        assertNull(user.getLastName());
    }

    @Test
    void testSetEmailAndGetEmail() {
        User user = new User();
        user.setEmail("alice@example.com");

        assertEquals("alice@example.com", user.getEmail());
    }

    @Test
    void testSetEmailToNullAndGetEmail() {
        User user = new User();
        user.setEmail(null);

        assertNull(user.getEmail());
    }

    @Test
    void testSetRoleAndGetRole() {
        User user = new User();
        user.setRole(User.RoleType.USER);

        assertEquals(User.RoleType.USER, user.getRole());
    }

    @Test
    void testSetRoleToNullAndGetRole() {
        User user = new User();
        user.setRole(null);

        assertNull(user.getRole());
    }
}
