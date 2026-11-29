package rest.dtos;

import es.udc.paproject.backend.rest.dtos.ResumenProductoDto;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ResumenProductoDtoTest {

    @Test
    void setIdAndGetId() {
        ResumenProductoDto dto = new ResumenProductoDto();
        dto.setId(1L);
        assertEquals(1L, dto.getId());
    }

    @Test
    void setDifferentIdAndGetId() {
        ResumenProductoDto dto = new ResumenProductoDto();
        dto.setId(2L);
        assertEquals(2L, dto.getId());
    }

    @Test
    void setNombreAndGetNombre() {
        ResumenProductoDto dto = new ResumenProductoDto();
        dto.setNombre("Producto");
        assertEquals("Producto", dto.getNombre());
    }

    @Test
    void setDifferentNombreAndGetNombre() {
        ResumenProductoDto dto = new ResumenProductoDto();
        dto.setNombre("Otro producto");
        assertEquals("Otro producto", dto.getNombre());
    }

    @Test
    void setMinutosRestantesAndGetMinutosRestantes() {
        ResumenProductoDto dto = new ResumenProductoDto();
        dto.setMinutosRestantes(30);
        assertEquals(30, dto.getMinutosRestantes());
    }

    @Test
    void setDifferentMinutosRestantesAndGetMinutosRestantes() {
        ResumenProductoDto dto = new ResumenProductoDto();
        dto.setMinutosRestantes(45);
        assertEquals(45, dto.getMinutosRestantes());
    }

    @Test
    void setCategoriaIdAndGetCategoriaId() {
        ResumenProductoDto dto = new ResumenProductoDto();
        dto.setCategoriaId(3L);
        assertEquals(3L, dto.getCategoriaId());
    }

    @Test
    void setDifferentCategoriaIdAndGetCategoriaId() {
        ResumenProductoDto dto = new ResumenProductoDto();
        dto.setCategoriaId(4L);
        assertEquals(4L, dto.getCategoriaId());
    }

    @Test
    void setPrecioActualAndGetPrecioActual() {
        ResumenProductoDto dto = new ResumenProductoDto();
        dto.setPrecioActual(10.5);
        assertEquals(10.5, dto.getPrecioActual());
    }

    @Test
    void setDifferentPrecioActualAndGetPrecioActual() {
        ResumenProductoDto dto = new ResumenProductoDto();
        dto.setPrecioActual(12.5);
        assertEquals(12.5, dto.getPrecioActual());
    }
}
