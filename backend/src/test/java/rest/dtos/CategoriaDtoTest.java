package rest.dtos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

import es.udc.paproject.backend.rest.dtos.CategoriaDto;

class CategoriaDtoTest {

    @Test
    void testConstructorVacio() {
        CategoriaDto dto = new CategoriaDto();
        assertNotNull(dto);
    }

    @Test
    void testSetYGetIdConValor() {
        CategoriaDto dto = new CategoriaDto();
        dto.setId(5L);
        assertEquals(5L, dto.getId());
    }

    @Test
    void testSetYGetIdConNull() {
        CategoriaDto dto = new CategoriaDto(5L, "Electrónica");
        dto.setId(null);
        assertNull(dto.getId());
    }

    @Test
    void testSetYGetNombreConValor() {
        CategoriaDto dto = new CategoriaDto();
        dto.setNombre("Deportes");
        assertEquals("Deportes", dto.getNombre());
    }

    @Test
    void testSetYGetNombreConNull() {
        CategoriaDto dto = new CategoriaDto(1L, "Deportes");
        dto.setNombre(null);
        assertNull(dto.getNombre());
    }
}