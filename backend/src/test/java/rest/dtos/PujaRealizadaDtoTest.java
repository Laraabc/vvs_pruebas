package rest.dtos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

import es.udc.paproject.backend.model.entities.EstadosPuja;
import es.udc.paproject.backend.rest.dtos.PujaRealizadaDto;

class PujaRealizadaDtoTest {

    private PujaRealizadaDto createDto() {
        return new PujaRealizadaDto(1L, EstadosPuja.GANANDO, 60L, 150.0);
    }

    @Test
    void testSetPujaIdUpdatesPujaId() {
        PujaRealizadaDto dto = new PujaRealizadaDto();

        dto.setPujaId(42L);

        assertEquals(42L, dto.getPujaId());
    }

    @Test
    void testSetPujaIdAcceptsNull() {
        PujaRealizadaDto dto = createDto();

        dto.setPujaId(null);

        assertNull(dto.getPujaId());
    }

    @Test
    void testSetEstadoPujaUpdatesEstadoPuja() {
        PujaRealizadaDto dto = new PujaRealizadaDto();

        dto.setEstadoPuja(EstadosPuja.PERDEDORA);

        assertEquals(EstadosPuja.PERDEDORA, dto.getEstadoPuja());
    }

    @Test
    void testSetEstadoPujaAcceptsNull() {
        PujaRealizadaDto dto = createDto();

        dto.setEstadoPuja(null);

        assertNull(dto.getEstadoPuja());
    }

    @Test
    void testSetTiempoRestanteUpdatesTiempoRestante() {
        PujaRealizadaDto dto = new PujaRealizadaDto();

        dto.setTiempoRestante(15L);

        assertEquals(15L, dto.getTiempoRestante());
    }

    @Test
    void testSetTiempoRestanteAcceptsNull() {
        PujaRealizadaDto dto = createDto();

        dto.setTiempoRestante(null);

        assertNull(dto.getTiempoRestante());
    }

    @Test
    void testSetPrecioActualUpdatesPrecioActual() {
        PujaRealizadaDto dto = new PujaRealizadaDto();

        dto.setPrecioActual(200.5);

        assertEquals(200.5, dto.getPrecioActual());
    }

    @Test
    void testSetPrecioActualAcceptsNull() {
        PujaRealizadaDto dto = createDto();

        dto.setPrecioActual(null);

        assertNull(dto.getPrecioActual());
    }

}
