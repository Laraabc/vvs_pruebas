package model.exceptions;

import es.udc.paproject.backend.model.exceptions.IncorrectLoginException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class IncorrectLoginExceptionTest {

    @Test
    void getUserNameReturnsConstructorValue() {
        IncorrectLoginException exception = new IncorrectLoginException("alice", "secret");
        assertEquals("alice", exception.getUserName());
    }

    @Test
    void getUserNameReturnsDifferentConstructorValue() {
        IncorrectLoginException exception = new IncorrectLoginException("bob", "secret");
        assertEquals("bob", exception.getUserName());
    }

    @Test
    void getPasswordReturnsConstructorValue() {
        IncorrectLoginException exception = new IncorrectLoginException("alice", "secret");
        assertEquals("secret", exception.getPassword());
    }

    @Test
    void getPasswordReturnsDifferentConstructorValue() {
        IncorrectLoginException exception = new IncorrectLoginException("alice", "other-secret");
        assertEquals("other-secret", exception.getPassword());
    }
}
