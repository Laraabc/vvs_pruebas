package rest.dtos;

import es.udc.paproject.backend.rest.dtos.ResumenProductoDto;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class ResumenProductoDtoTest {

    @Test
    void testDefaultConstructor() {
        assertNotNull(new ResumenProductoDto());
    }
}
