package rest.dtos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import es.udc.paproject.backend.model.entities.EstadosPuja;
import es.udc.paproject.backend.rest.dtos.VerPujaDto;

class VerPujaDtoTest {

    @Test
    void testConstructorVacio() {
        VerPujaDto dto = new VerPujaDto();
        assertNotNull(dto);
    }

    @Test
    void testSetYGetFechaConValor() {
        VerPujaDto dto = new VerPujaDto();
        LocalDateTime fecha = LocalDateTime.of(2026, 11, 30, 18, 0);
        dto.setFecha(fecha);
        assertEquals(fecha, dto.getFecha());
    }

    @Test
    void testSetYGetFechaConNull() {
        VerPujaDto dto = new VerPujaDto("Bici", EstadosPuja.GANANDO, LocalDateTime.now(), 50.0, "/prod/1");
        dto.setFecha(null);
        assertNull(dto.getFecha());
    }

    @Test
    void testSetYGetEnlaceConValor() {
        VerPujaDto dto = new VerPujaDto();
        dto.setEnlace("/catalog/productos/10");
        assertEquals("/catalog/productos/10", dto.getEnlace());
    }

    @Test
    void testSetYGetEnlaceConNull() {
        VerPujaDto dto = new VerPujaDto("Bici", EstadosPuja.GANANDO, LocalDateTime.now(), 50.0, "/prod/1");
        dto.setEnlace(null);
        assertNull(dto.getEnlace());
    }

    @Test
    void testSetYGetNombreProductoConValor() {
        VerPujaDto dto = new VerPujaDto();
        dto.setNombreProducto("Cámara Sony");
        assertEquals("Cámara Sony", dto.getNombreProducto());
    }

    @Test
    void testSetYGetNombreProductoConNull() {
        VerPujaDto dto = new VerPujaDto("Bici", EstadosPuja.GANANDO, LocalDateTime.now(), 50.0, "/prod/1");
        dto.setNombreProducto(null);
        assertNull(dto.getNombreProducto());
    }

    @Test
    void testSetYGetEstadoConValor() {
        VerPujaDto dto = new VerPujaDto();
        dto.setEstado(EstadosPuja.GANADORA);
        assertEquals(EstadosPuja.GANADORA, dto.getEstado());
    }

    @Test
    void testSetYGetEstadoConNull() {
        VerPujaDto dto = new VerPujaDto("Bici", EstadosPuja.GANANDO, LocalDateTime.now(), 50.0, "/prod/1");
        dto.setEstado(null);
        assertNull(dto.getEstado());
    }

    @Test
    void testSetYGetMaxPujadoConValor() {
        VerPujaDto dto = new VerPujaDto();
        dto.setMaxPujado(125.5);
        assertEquals(125.5, dto.getMaxPujado());
    }

    @Test
    void testSetYGetMaxPujadoConNull() {
        VerPujaDto dto = new VerPujaDto("Bici", EstadosPuja.GANANDO, LocalDateTime.now(), 50.0, "/prod/1");
        dto.setMaxPujado(null);
        assertNull(dto.getMaxPujado());
    }
}