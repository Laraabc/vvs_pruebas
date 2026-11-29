package rest.dtos;

import es.udc.paproject.backend.rest.dtos.DetallesProductoDto;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class DetallesProductoDtoTest {

    @Test
    void setIdAndGetId() {
        DetallesProductoDto dto = new DetallesProductoDto();
        dto.setId(1L);
        assertEquals(1L, dto.getId());
    }

    @Test
    void setNullIdAndGetId() {
        DetallesProductoDto dto = new DetallesProductoDto();
        dto.setId(null);
        assertNull(dto.getId());
    }

    @Test
    void setNombreAndGetNombre() {
        DetallesProductoDto dto = new DetallesProductoDto();
        dto.setNombre("Producto");
        assertEquals("Producto", dto.getNombre());
    }

    @Test
    void setNullNombreAndGetNombre() {
        DetallesProductoDto dto = new DetallesProductoDto();
        dto.setNombre(null);
        assertNull(dto.getNombre());
    }

    @Test
    void setDescripcionAndGetDescripcion() {
        DetallesProductoDto dto = new DetallesProductoDto();
        dto.setDescripcion("Descripción");
        assertEquals("Descripción", dto.getDescripcion());
    }

    @Test
    void setNullDescripcionAndGetDescripcion() {
        DetallesProductoDto dto = new DetallesProductoDto();
        dto.setDescripcion(null);
        assertNull(dto.getDescripcion());
    }

    @Test
    void setIdCategoriaAndGetIdCategoria() {
        DetallesProductoDto dto = new DetallesProductoDto();
        dto.setIdCategoria(2L);
        assertEquals(2L, dto.getIdCategoria());
    }

    @Test
    void setNullIdCategoriaAndGetIdCategoria() {
        DetallesProductoDto dto = new DetallesProductoDto();
        dto.setIdCategoria(null);
        assertNull(dto.getIdCategoria());
    }

    @Test
    void setPublicadorAndGetPublicador() {
        DetallesProductoDto dto = new DetallesProductoDto();
        dto.setPublicador("vendedor");
        assertEquals("vendedor", dto.getPublicador());
    }

    @Test
    void setNullPublicadorAndGetPublicador() {
        DetallesProductoDto dto = new DetallesProductoDto();
        dto.setPublicador(null);
        assertNull(dto.getPublicador());
    }

    @Test
    void setFechaPublicacionAndGetFechaPublicacion() {
        DetallesProductoDto dto = new DetallesProductoDto();
        LocalDateTime fecha = LocalDateTime.of(2026, 1, 1, 10, 0);
        dto.setFechaPublicacion(fecha);
        assertEquals(fecha, dto.getFechaPublicacion());
    }

    @Test
    void setNullFechaPublicacionAndGetFechaPublicacion() {
        DetallesProductoDto dto = new DetallesProductoDto();
        dto.setFechaPublicacion(null);
        assertNull(dto.getFechaPublicacion());
    }

    @Test
    void setTiempoRestanteAndGetTiempoRestante() {
        DetallesProductoDto dto = new DetallesProductoDto();
        dto.setTiempoRestante(30L);
        assertEquals(30L, dto.getTiempoRestante());
    }

    @Test
    void setNullTiempoRestanteAndGetTiempoRestante() {
        DetallesProductoDto dto = new DetallesProductoDto();
        dto.setTiempoRestante(null);
        assertNull(dto.getTiempoRestante());
    }

    @Test
    void setPrecioSalidaAndGetPrecioSalida() {
        DetallesProductoDto dto = new DetallesProductoDto();
        dto.setPrecioSalida(10.5);
        assertEquals(10.5, dto.getPrecioSalida());
    }

    @Test
    void setNullPrecioSalidaAndGetPrecioSalida() {
        DetallesProductoDto dto = new DetallesProductoDto();
        dto.setPrecioSalida(null);
        assertNull(dto.getPrecioSalida());
    }

    @Test
    void setValorActualAndGetValorActual() {
        DetallesProductoDto dto = new DetallesProductoDto();
        dto.setValorActual(12.5);
        assertEquals(12.5, dto.getValorActual());
    }

    @Test
    void setNullValorActualAndGetValorActual() {
        DetallesProductoDto dto = new DetallesProductoDto();
        dto.setValorActual(null);
        assertNull(dto.getValorActual());
    }

    @Test
    void setInformacionEnvioAndGetInformacionEnvio() {
        DetallesProductoDto dto = new DetallesProductoDto();
        dto.setInformacionEnvio("Envío incluido");
        assertEquals("Envío incluido", dto.getInformacionEnvio());
    }

    @Test
    void setNullInformacionEnvioAndGetInformacionEnvio() {
        DetallesProductoDto dto = new DetallesProductoDto();
        dto.setInformacionEnvio(null);
        assertNull(dto.getInformacionEnvio());
    }

    @Test
    void setTienePujasAndGetTienePujas() {
        DetallesProductoDto dto = new DetallesProductoDto();
        dto.setTienePujas(true);
        assertEquals(true, dto.getTienePujas());
    }

    @Test
    void setNullTienePujasAndGetTienePujas() {
        DetallesProductoDto dto = new DetallesProductoDto();
        dto.setTienePujas(null);
        assertNull(dto.getTienePujas());
    }
}
