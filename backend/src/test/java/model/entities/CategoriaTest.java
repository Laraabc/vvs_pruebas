package model.entities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

import es.udc.paproject.backend.model.entities.Categoria;

class CategoriaTest {

    @Test
    void testSetYGetIdConValor() {
        Categoria categoria = new Categoria();
        categoria.setId(3L);
        assertEquals(3L, categoria.getId());
    }

    @Test
    void testSetYGetIdConNull() {
        Categoria categoria = new Categoria("Hogar");
        categoria.setId(3L);
        categoria.setId(null);
        assertNull(categoria.getId());
    }

    @Test
    void testSetYGetNameConValor() {
        Categoria categoria = new Categoria();
        categoria.setName("Motor");
        assertEquals("Motor", categoria.getName());
    }

    @Test
    void testSetYGetNameConNull() {
        Categoria categoria = new Categoria("Motor");
        categoria.setName(null);
        assertNull(categoria.getName());
    }
}