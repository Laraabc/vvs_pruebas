package rest.dtos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import es.udc.paproject.backend.rest.dtos.VerProductoDto;

class VerProductoDtoTest {

    private VerProductoDto createDto(int minutosRestantes) {
        return new VerProductoDto("Phone", "/catalog/productos/10", 100.0, minutosRestantes,
                "winner@example.com");
    }

    @Test
    void testSetNombreUpdatesNombre() {
        VerProductoDto dto = new VerProductoDto();

        dto.setNombre("Lamp");

        assertEquals("Lamp", dto.getNombre());
    }

    @Test
    void testSetNombreAcceptsNull() {
        VerProductoDto dto = createDto(60);

        dto.setNombre(null);

        assertNull(dto.getNombre());
    }

    @Test
    void testSetEnlaceUpdatesEnlace() {
        VerProductoDto dto = new VerProductoDto();

        dto.setEnlace("/catalog/productos/42");

        assertEquals("/catalog/productos/42", dto.getEnlace());
    }

    @Test
    void testSetEnlaceAcceptsNull() {
        VerProductoDto dto = createDto(60);

        dto.setEnlace(null);

        assertNull(dto.getEnlace());
    }

    @Test
    void testSetPrecioActualUpdatesPrecioActual() {
        VerProductoDto dto = new VerProductoDto();

        dto.setPrecioActual(25.5);

        assertEquals(25.5, dto.getPrecioActual());
    }

    @Test
    void testSetPrecioActualAcceptsNull() {
        VerProductoDto dto = createDto(60);

        dto.setPrecioActual(null);

        assertNull(dto.getPrecioActual());
    }

    @Test
    void testSetMinutosRestantesPujaUpdatesMinutosRestantesPuja() {
        VerProductoDto dto = new VerProductoDto();

        dto.setMinutosRestantesPuja(30);

        assertEquals(30, dto.getMinutosRestantesPuja());
    }

    @Test
    void testSetMinutosRestantesPujaAcceptsNull() {
        VerProductoDto dto = createDto(60);

        dto.setMinutosRestantesPuja(null);

        assertNull(dto.getMinutosRestantesPuja());
    }

    @Test
    void testSetCorreoGanadorUpdatesCorreoGanador() {
        VerProductoDto dto = new VerProductoDto();

        dto.setCorreoGanador("other@example.com");

        assertEquals("other@example.com", dto.getCorreoGanador());
    }

    @Test
    void testSetCorreoGanadorAcceptsNull() {
        VerProductoDto dto = createDto(60);

        dto.setCorreoGanador(null);

        assertNull(dto.getCorreoGanador());
    }

    @Test
    void testIsFinalizadaFalseWhenMinutosRestantesPositive() {
        VerProductoDto dto = createDto(1);

        assertFalse(dto.isFinalizada());
    }

    @Test
    void testIsFinalizadaTrueWhenMinutosRestantesZero() {
        VerProductoDto dto = createDto(0);

        assertTrue(dto.isFinalizada());
    }

}
