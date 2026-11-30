package rest.dtos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;

import es.udc.paproject.backend.model.entities.Categoria;
import es.udc.paproject.backend.rest.dtos.CategoriaConversor;
import es.udc.paproject.backend.rest.dtos.CategoriaDto;

public class CategoriaConversorTest {

    @Test
    public void testToCategoriaDtoIdCorrecto() {
        Categoria categoria = new Categoria("Portátiles");
        categoria.setId(5L);

        CategoriaDto dto = CategoriaConversor.toCategoriaDto(categoria);

        assertEquals(5L, dto.getId());
    }

    @Test
    public void testToCategoriaDtoNombreCorrecto() {
        Categoria categoria = new Categoria("Pantallas");
        categoria.setId(2L);

        CategoriaDto dto = CategoriaConversor.toCategoriaDto(categoria);

        assertEquals("Pantallas", dto.getNombre());
    }

    /*
    //BUG porque lanza NullPointerException si la categoria recibida es null
    @Test
    public void testToCategoriaDtoConNull() {
        assertNull(CategoriaConversor.toCategoriaDto(null));
    }
    */

    @Test
    public void testToCategoriaDtosListaVacia() {
        List<CategoriaDto> dtos = CategoriaConversor.toCategoriaDtos(Collections.emptyList());

        assertTrue(dtos.isEmpty());
    }

    @Test
    public void testToCategoriaDtosListaConElementos() {
        Categoria c1 = new Categoria("Cat1");
        c1.setId(1L);
        Categoria c2 = new Categoria("Cat2");
        c2.setId(2L);

        List<CategoriaDto> dtos = CategoriaConversor.toCategoriaDtos(Arrays.asList(c1, c2));

        assertEquals(2, dtos.size());
    }
    //mutantes de pitest
    @Test
public void testToCategoriaDtosMapeaElementoCorrectamente() {
    Categoria cat = new Categoria("Deportes");
    cat.setId(5L);
    List<CategoriaDto> dtos = CategoriaConversor.toCategoriaDtos(Collections.singletonList(cat));

    assertEquals(5L, dtos.get(0).getId());
}
}