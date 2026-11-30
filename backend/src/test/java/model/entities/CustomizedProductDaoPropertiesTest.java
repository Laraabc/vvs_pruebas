package model.entities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Slice;
import org.springframework.test.util.ReflectionTestUtils;

import es.udc.paproject.backend.model.entities.CustomizedProductDaoImpl;
import es.udc.paproject.backend.model.entities.Producto;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.IntRange;

class CustomizedProductDaoPropertiesTest {

    private static final int PAGE = 2;
    private static final int SIZE = 10;

    private List<Producto> createProductos(int count) {
        List<Producto> productos = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            Producto producto = new Producto();
            producto.setNombre("producto " + i);
            productos.add(producto);
        }
        return productos;
    }

    private Query createQueryMock(List<Producto> resultados) {
        Query propertyQuery = mock(Query.class);
        when(propertyQuery.setFirstResult(anyInt())).thenReturn(propertyQuery);
        when(propertyQuery.setMaxResults(anyInt())).thenReturn(propertyQuery);
        when(propertyQuery.getResultList()).thenReturn(resultados);
        return propertyQuery;
    }

    private CustomizedProductDaoImpl createDao(Query propertyQuery) {
        EntityManager propertyEntityManager = mock(EntityManager.class);
        when(propertyEntityManager.createQuery(anyString())).thenReturn(propertyQuery);
        CustomizedProductDaoImpl dao = new CustomizedProductDaoImpl();
        ReflectionTestUtils.setField(dao, "entityManager", propertyEntityManager);
        return dao;
    }

    @Property(tries = 100)
    void propertyFindSetsFirstResultToPageTimesSize(
            @ForAll @IntRange(min = 0, max = 1000) int page,
            @ForAll @IntRange(min = 1, max = 100) int size) {
        Query propertyQuery = createQueryMock(new ArrayList<>());

        createDao(propertyQuery).find(null, null, page, size);

        verify(propertyQuery).setFirstResult(page * size);
    }

    @Property(tries = 100)
    void propertyFindSetsMaxResultsToSizePlusOne(
            @ForAll @IntRange(min = 0, max = 1000) int page,
            @ForAll @IntRange(min = 1, max = 100) int size) {
        Query propertyQuery = createQueryMock(new ArrayList<>());

        createDao(propertyQuery).find(null, null, page, size);

        verify(propertyQuery).setMaxResults(size + 1);
    }

    @Property(tries = 100)
    void propertyFindHasNextOnlyWhenResultsAreSizePlusOne(
            @ForAll @IntRange(min = 0, max = SIZE + 1) int numResultados) {
        Query propertyQuery = createQueryMock(createProductos(numResultados));

        Slice<Producto> result = createDao(propertyQuery).find(null, null, PAGE, SIZE);

        assertEquals(numResultados == SIZE + 1, result.hasNext());
    }

}
