package rest.dtos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

import es.udc.paproject.backend.rest.dtos.AddProductParamsDto;

class AddProductParamsDtoTest {

    @Test
    void testSetNombreAndGetNombre() {
        AddProductParamsDto params = new AddProductParamsDto();
        params.setNombre("Bicycle");

        assertEquals("Bicycle", params.getNombre());
    }

    @Test
    void testSetNombreToNullAndGetNombre() {
        AddProductParamsDto params = new AddProductParamsDto();
        params.setNombre(null);

        assertNull(params.getNombre());
    }

    @Test
    void testSetDescripcionAndGetDescripcion() {
        AddProductParamsDto params = new AddProductParamsDto();
        params.setDescripcion("Mountain bicycle");

        assertEquals("Mountain bicycle", params.getDescripcion());
    }

    @Test
    void testSetDescripcionToNullAndGetDescripcion() {
        AddProductParamsDto params = new AddProductParamsDto();
        params.setDescripcion(null);

        assertNull(params.getDescripcion());
    }

    @Test
    void testSetDuracionPujaAndGetDuracionPuja() {
        AddProductParamsDto params = new AddProductParamsDto();
        params.setDuracionPuja(30);

        assertEquals(30, params.getDuracionPuja());
    }

    @Test
    void testSetAnotherDuracionPujaAndGetDuracionPuja() {
        AddProductParamsDto params = new AddProductParamsDto();
        params.setDuracionPuja(60);

        assertEquals(60, params.getDuracionPuja());
    }

    @Test
    void testSetPrecioSalidaAndGetPrecioSalida() {
        AddProductParamsDto params = new AddProductParamsDto();
        params.setPrecioSalida(125.50);

        assertEquals(125.50, params.getPrecioSalida());
    }

    @Test
    void testSetAnotherPrecioSalidaAndGetPrecioSalida() {
        AddProductParamsDto params = new AddProductParamsDto();
        params.setPrecioSalida(10.0);

        assertEquals(10.0, params.getPrecioSalida());
    }

    @Test
    void testSetInformacionEnvioAndGetInformacionEnvio() {
        AddProductParamsDto params = new AddProductParamsDto();
        params.setInformacionEnvio("International shipping");

        assertEquals("International shipping", params.getInformacionEnvio());
    }

    @Test
    void testSetInformacionEnvioToNullAndGetInformacionEnvio() {
        AddProductParamsDto params = new AddProductParamsDto();
        params.setInformacionEnvio(null);

        assertNull(params.getInformacionEnvio());
    }

    @Test
    void testSetCategoriaIdAndGetCategoriaId() {
        AddProductParamsDto params = new AddProductParamsDto();
        params.setCategoriaId(3L);

        assertEquals(3L, params.getCategoriaId());
    }

    @Test
    void testSetCategoriaIdToNullAndGetCategoriaId() {
        AddProductParamsDto params = new AddProductParamsDto();
        params.setCategoriaId(null);

        assertNull(params.getCategoriaId());
    }
}
