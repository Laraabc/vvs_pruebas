package model.exceptions;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

import es.udc.paproject.backend.model.exceptions.PujaValorNoValidoException;

class PujaValorNoValidoExceptionTest {

    @Test
    void testGetValorPujaConValor() {
        PujaValorNoValidoException ex = new PujaValorNoValidoException(25.5, 1L, 30.0);
        assertEquals(25.5, ex.getValorPuja());
    }

    @Test
    void testGetValorPujaConNull() {
        PujaValorNoValidoException ex = new PujaValorNoValidoException(null, 1L, 30.0);
        assertNull(ex.getValorPuja());
    }

    @Test
    void testGetProductoIdConValor() {
        PujaValorNoValidoException ex = new PujaValorNoValidoException(25.5, 7L, 30.0);
        assertEquals(7L, ex.getProductoId());
    }

    @Test
    void testGetProductoIdConNull() {
        PujaValorNoValidoException ex = new PujaValorNoValidoException(25.5, null, 30.0);
        assertNull(ex.getProductoId());
    }

    @Test
    void testGetValorActualProductoConValor() {
        PujaValorNoValidoException ex = new PujaValorNoValidoException(25.5, 1L, 40.0);
        assertEquals(40.0, ex.getValorActualProducto());
    }

    @Test
    void testGetValorActualProductoConNull() {
        PujaValorNoValidoException ex = new PujaValorNoValidoException(25.5, 1L, null);
        assertNull(ex.getValorActualProducto());
    }
}