package rest.dtos;

import es.udc.paproject.backend.rest.dtos.DetallesProductoDto;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class DetallesProductoDtoTest {

    @Test
    void testDefaultConstructor() {
        assertNotNull(new DetallesProductoDto());
    }
}
