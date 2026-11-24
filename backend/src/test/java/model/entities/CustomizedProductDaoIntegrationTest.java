package model.entities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Slice;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import es.udc.paproject.backend.Application;
import es.udc.paproject.backend.model.entities.Categoria;
import es.udc.paproject.backend.model.entities.CategoriaDao;
import es.udc.paproject.backend.model.entities.Producto;
import es.udc.paproject.backend.model.entities.ProductoDao;
import es.udc.paproject.backend.model.entities.User;
import es.udc.paproject.backend.model.entities.UserDao;

@SpringBootTest(classes = Application.class)
@ActiveProfiles("test")
@Transactional
class CustomizedProductDaoIntegrationTest {

    private static final int PAGE = 2;
    private static final int SIZE = 10;

    @Autowired
    private ProductoDao productoDao;

    @Autowired
    private CategoriaDao categoriaDao;

    @Autowired
    private UserDao userDao;

    private Categoria laptops;
    private Categoria otros;
    private User publicador;

    private Producto gamerChair;
    private Producto laptopGamer;
    private Producto laptopOffice;
    private Producto mouse;

    @BeforeEach
    void setUp() {
        laptops = categoriaDao.save(new Categoria("Laptops"));
        otros = categoriaDao.save(new Categoria("Others"));

        publicador = new User("seller", "password", "Seller", "User", "seller@example.com");
        publicador.setRole(User.RoleType.USER);
        userDao.save(publicador);

        LocalDateTime enCurso = LocalDateTime.now().plusDays(2);
        laptopGamer = createProducto("Laptop gamer", laptops, enCurso);
        laptopOffice = createProducto("Laptop office", laptops, enCurso);
        gamerChair = createProducto("Gamer chair", otros, enCurso);
        mouse = createProducto("Mouse", otros, enCurso);

        createProducto("Old laptop gamer", laptops, LocalDateTime.now().minusDays(2));
    }

    private Producto createProducto(String nombre, Categoria categoria, LocalDateTime fechaFinPuja) {
        return productoDao.save(new Producto(nombre, "description", LocalDateTime.now().minusDays(3),
                fechaFinPuja, 10.0, 10.0, "24h shipping", categoria, publicador));
    }

    @Test
    void testFindQueryWithoutCategoryAndKeywords() {
        Slice<Producto> result = productoDao.find(null, null, 0, SIZE);

        assertEquals(List.of(gamerChair, laptopGamer, laptopOffice, mouse), result.getContent());
    }

    @Test
    void testFindQueryWithEmptyKeywords() {
        Slice<Producto> result = productoDao.find(null, "", 0, SIZE);

        assertEquals(List.of(gamerChair, laptopGamer, laptopOffice, mouse), result.getContent());
    }

    @Test
    void testFindQueryWithCategory() {
        Slice<Producto> result = productoDao.find(laptops.getId(), null, 0, SIZE);

        assertEquals(List.of(laptopGamer, laptopOffice), result.getContent());
    }

    @Test
    void testFindQueryWithOneKeyword() {
        Slice<Producto> result = productoDao.find(null, "laptop", 0, SIZE);

        assertEquals(List.of(laptopGamer, laptopOffice), result.getContent());
    }

    @Test
    void testFindQueryWithSeveralKeywords() {
        Slice<Producto> result = productoDao.find(null, "laptop gamer", 0, SIZE);

        assertEquals(List.of(laptopGamer), result.getContent());
    }

    @Test
    void testFindQueryWithCategoryAndKeywords() {
        Slice<Producto> result = productoDao.find(otros.getId(), "gamer", 0, SIZE);

        assertEquals(List.of(gamerChair), result.getContent());
    }

    @Test
    void testFindParametersWithCategory() {
        Slice<Producto> result = productoDao.find(otros.getId(), null, 0, SIZE);

        assertTrue(result.getContent().stream()
                .allMatch(p -> p.getCategoria().getId().equals(otros.getId())));
    }

    @Test
    void testFindParametersWithoutCategory() {
        Slice<Producto> result = productoDao.find(null, "gamer", 0, SIZE);

        assertEquals(List.of(gamerChair, laptopGamer), result.getContent());
    }

    @Test
    void testFindParametersWithKeywordsFirstToken() {
        Slice<Producto> result = productoDao.find(null, "laptop gamer", 0, SIZE);

        assertTrue(result.getContent().stream()
                .allMatch(p -> p.getNombre().toLowerCase().contains("laptop")));
    }

    @Test
    void testFindParametersWithKeywordsSecondToken() {
        Slice<Producto> result = productoDao.find(null, "laptop gamer", 0, SIZE);

        assertTrue(result.getContent().stream()
                .allMatch(p -> p.getNombre().toLowerCase().contains("gamer")));
    }

    @Test
    void testFindParametersWithoutKeywords() {
        Slice<Producto> result = productoDao.find(otros.getId(), null, 0, SIZE);

        assertEquals(List.of(gamerChair, mouse), result.getContent());
    }

    @Test
    void testFindFirstResults() {
        Slice<Producto> result = productoDao.find(null, null, 0, 2);

        assertEquals(List.of(gamerChair, laptopGamer), result.getContent());
    }

    @Test
    void testFindMaxResult() {
        Slice<Producto> result = productoDao.find(null, null, 1, 2);

        assertEquals(List.of(laptopOffice, mouse), result.getContent());
    }

    @Test
    void testFindWithHasNext() {
        Slice<Producto> result = productoDao.find(null, null, 0, 3);

        assertTrue(result.hasNext());
    }

    @Test
    void testFindWithMoreResultsThanSize() {
        Slice<Producto> result = productoDao.find(null, null, 0, 3);

        assertEquals(3, result.getNumberOfElements());
    }

    @Test
    void testFindWithoutHasNext() {
        Slice<Producto> result = productoDao.find(null, null, 0, 4);

        assertFalse(result.hasNext());
    }

    @Test
    void testFindWithFewerResultsThanSize() {
        Slice<Producto> result = productoDao.find(laptops.getId(), null, 0, SIZE);

        assertEquals(2, result.getNumberOfElements());
    }

    @Test
    void testFindRequestedPageNumber() {
        Slice<Producto> result = productoDao.find(null, null, PAGE, SIZE);

        assertEquals(PAGE, result.getNumber());
    }

    @Test
    void testFindRequestedPageSize() {
        Slice<Producto> result = productoDao.find(null, null, PAGE, SIZE);

        assertEquals(SIZE, result.getSize());
    }

}
