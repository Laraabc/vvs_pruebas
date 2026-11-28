package rest.dtos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

import es.udc.paproject.backend.rest.dtos.AddPujaParamsDto;

class AddPujaParamsDtoTest {

    @Test
    void testSetValorUpdatesValor() {
        AddPujaParamsDto dto = new AddPujaParamsDto();

        dto.setValor(150.0);

        assertEquals(150.0, dto.getValor());
    }

    @Test
    void testSetValorAcceptsNull() {
        AddPujaParamsDto dto = new AddPujaParamsDto(150.0, 10L);

        dto.setValor(null);

        assertNull(dto.getValor());
    }

    @Test
    void testSetProductoIdUpdatesProductoId() {
        AddPujaParamsDto dto = new AddPujaParamsDto();

        dto.setProductoId(10L);

        assertEquals(10L, dto.getProductoId());
    }

    @Test
    void testSetProductoIdAcceptsNull() {
        AddPujaParamsDto dto = new AddPujaParamsDto(150.0, 10L);

        dto.setProductoId(null);

        assertNull(dto.getProductoId());
    }

}
