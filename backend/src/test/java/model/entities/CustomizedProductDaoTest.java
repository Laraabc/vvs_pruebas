package model.entities;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Slice;
import org.springframework.test.util.ReflectionTestUtils;

import es.udc.paproject.backend.model.entities.CustomizedProductDaoImpl;
import es.udc.paproject.backend.model.entities.Producto;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.IntRange;

@ExtendWith(MockitoExtension.class)
class CustomizedProductDaoTest {

    private static final String BASE_QUERY = "SELECT p FROM Producto p WHERE p.fechaFinPuja > CURRENT_TIMESTAMP";
    private static final String ORDER_BY = " ORDER BY p.nombre";

    private static final Long CATEGORIA_ID = Long.valueOf(3);
    private static final int PAGE = 2;
    private static final int SIZE = 10;

    @Mock
    private EntityManager entityManager;

    @Mock
    private Query query;

    @InjectMocks
    private CustomizedProductDaoImpl customizedProductDao;

    @BeforeEach
    void setUp() {
        lenient().when(entityManager.createQuery(anyString())).thenReturn(query);
        lenient().when(query.setFirstResult(anyInt())).thenReturn(query);
        lenient().when(query.setMaxResults(anyInt())).thenReturn(query);
        lenient().when(query.setParameter(anyString(), any())).thenReturn(query);
        lenient().when(query.getResultList()).thenReturn(new ArrayList<>());
    }

    private List<Producto> createProductos(int count) {
        List<Producto> productos = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            Producto producto = new Producto();
            producto.setNombre("producto " + i);
            productos.add(producto);
        }
        return productos;
    }

    @Test
    void testFindQueryWithoutCategoryAndKeywords() {
        customizedProductDao.find(null, null, PAGE, SIZE);

        verify(entityManager).createQuery(BASE_QUERY + ORDER_BY);
    }

    @Test
    void testFindQueryWithEmptyKeywords() {
        customizedProductDao.find(null, "", PAGE, SIZE);

        verify(entityManager).createQuery(BASE_QUERY + ORDER_BY);
    }

    @Test
    void testFindQueryWithCategory() {
        customizedProductDao.find(CATEGORIA_ID, null, PAGE, SIZE);

        verify(entityManager).createQuery(BASE_QUERY + " AND p.categoria.id = :categoriaId" + ORDER_BY);
    }

    @Test
    void testFindQueryWithOneKeyword() {
        customizedProductDao.find(null, "laptop", PAGE, SIZE);

        verify(entityManager).createQuery(BASE_QUERY + " AND LOWER(p.nombre) LIKE LOWER(:token0)" + ORDER_BY);
    }

    @Test
    void testFindQueryWithSeveralKeywords() {
        customizedProductDao.find(null, "laptop gamer", PAGE, SIZE);

        verify(entityManager).createQuery(BASE_QUERY
                + " AND LOWER(p.nombre) LIKE LOWER(:token0)"
                + " AND LOWER(p.nombre) LIKE LOWER(:token1)"
                + ORDER_BY);
    }

    @Test
    void testFindQueryWithCategoryAndKeywords() {
        customizedProductDao.find(CATEGORIA_ID, "laptop gamer", PAGE, SIZE);

        verify(entityManager).createQuery(BASE_QUERY
                + " AND p.categoria.id = :categoriaId"
                + " AND LOWER(p.nombre) LIKE LOWER(:token0)"
                + " AND LOWER(p.nombre) LIKE LOWER(:token1)"
                + ORDER_BY);
    }

    @Test
    void testFindParametersWithCategory() {
        customizedProductDao.find(CATEGORIA_ID, null, PAGE, SIZE);

        verify(query).setParameter("categoriaId", CATEGORIA_ID);
    }

    @Test
    void testFindParametersWithoutCategory() {
        customizedProductDao.find(null, "laptop", PAGE, SIZE);

        verify(query, never()).setParameter(eq("categoriaId"), any());
    }

    @Test
    void testFindParametersWithKeywordsFirstToken() {
        customizedProductDao.find(null, "laptop gamer", PAGE, SIZE);

        verify(query).setParameter("token0", "%laptop%");
    }

    @Test
    void testFindParametersWithKeywordsSecondToken() {
        customizedProductDao.find(null, "laptop gamer", PAGE, SIZE);

        verify(query).setParameter("token1", "%gamer%");
    }

    @Test
    void testFindParametersWithoutKeywords() {
        customizedProductDao.find(CATEGORIA_ID, null, PAGE, SIZE);

        verify(query, never()).setParameter(eq("token0"), any());
    }

    @Test
    void testFindFirstResult() {
        customizedProductDao.find(null, null, PAGE, SIZE);

        verify(query).setFirstResult(PAGE * SIZE);
    }

    @Test
    void testFindMaxResults() {
        customizedProductDao.find(null, null, PAGE, SIZE);

        verify(query).setMaxResults(SIZE + 1);
    }

    @Test
    void testFindWithHasNext() {
        when(query.getResultList()).thenReturn(createProductos(SIZE + 1));

        Slice<Producto> result = customizedProductDao.find(null, null, PAGE, SIZE);

        assertTrue(result.hasNext());
    }

    @Test
    void testFindWithMoreResultsThanSize() {
        when(query.getResultList()).thenReturn(createProductos(SIZE + 1));

        Slice<Producto> result = customizedProductDao.find(null, null, PAGE, SIZE);

        assertEquals(SIZE, result.getNumberOfElements());
    }

    @Test
    void testFindWithoutHasNext() {
        when(query.getResultList()).thenReturn(createProductos(SIZE));

        Slice<Producto> result = customizedProductDao.find(null, null, PAGE, SIZE);

        assertFalse(result.hasNext());
    }

    @Test
    void testFindWithFewerResultsThanSize() {
        List<Producto> productos = createProductos(SIZE - 1);
        when(query.getResultList()).thenReturn(productos);

        Slice<Producto> result = customizedProductDao.find(null, null, PAGE, SIZE);

        assertEquals(productos, result.getContent());
    }

    @Test
    void testFindRequestedPageNumber() {
        Slice<Producto> result = customizedProductDao.find(null, null, PAGE, SIZE);

        assertEquals(PAGE, result.getNumber());
    }

    @Test
    void testFindRequestedPageSize() {
        Slice<Producto> result = customizedProductDao.find(null, null, PAGE, SIZE);

        assertEquals(SIZE, result.getSize());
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
