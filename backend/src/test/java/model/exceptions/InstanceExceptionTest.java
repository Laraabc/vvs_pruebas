package model.exceptions;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import es.udc.paproject.backend.model.exceptions.InstanceException;
import es.udc.paproject.backend.model.exceptions.InstanceNotFoundException;

class InstanceExceptionTest {

    @Test
    void testGetNameReturnsUserEntityName() {
        InstanceException exception = new InstanceNotFoundException("project.entities.user", 7L);

        assertEquals("project.entities.user", exception.getName());
    }

    @Test
    void testGetNameReturnsProductoEntityName() {
        InstanceException exception = new InstanceNotFoundException("project.entities.producto", 7L);

        assertEquals("project.entities.producto", exception.getName());
    }

    @Test
    void testGetKeyReturnsLongKey() {
        InstanceException exception = new InstanceNotFoundException("project.entities.user", 7L);

        assertEquals(7L, exception.getKey());
    }

    @Test
    void testGetKeyReturnsStringKey() {
        InstanceException exception = new InstanceNotFoundException("project.entities.user", "alice");

        assertEquals("alice", exception.getKey());
    }

}
