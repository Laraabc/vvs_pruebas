package rest.dtos;

import es.udc.paproject.backend.Application;
import es.udc.paproject.backend.model.entities.Categoria;
import es.udc.paproject.backend.model.entities.CategoriaDao;
import es.udc.paproject.backend.model.entities.Producto;
import es.udc.paproject.backend.model.entities.ProductoDao;
import es.udc.paproject.backend.model.entities.User;
import es.udc.paproject.backend.model.entities.UserDao;
import es.udc.paproject.backend.rest.dtos.DetallesProductoDto;
import es.udc.paproject.backend.rest.dtos.ProductoConversor;
import es.udc.paproject.backend.rest.dtos.ResumenProductoDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(classes = Application.class)
@ActiveProfiles("test")
@Transactional
class ProductoConversorIntegrationTest {

    @Autowired
    private ProductoDao productoDao;
    @Autowired
    private CategoriaDao categoriaDao;
    @Autowired
    private UserDao userDao;

    private Producto producto;

    @BeforeEach
    void setUp() {
        String suffix = UUID.randomUUID().toString();
        Categoria categoria = categoriaDao.save(new Categoria("Category" + suffix));
        User publicador = new User("seller" + suffix, "password",
                "Seller", "Name", suffix + "@example.com");
        publicador.setRole(User.RoleType.USER);
        publicador = userDao.save(publicador);
        LocalDateTime publicacion = LocalDateTime.now().withNano(0);
        producto = productoDao.save(new Producto("Laptop", "Description", publicacion,
                publicacion.plusHours(2), 100.0, 120.0, "Shipping", categoria, publicador));
    }

    @Test
    void toDetallesWithPersistedProductMapsId() {
        DetallesProductoDto dto = ProductoConversor.toDetallesProductoDto(producto);
        assertEquals(producto.getId(), dto.getId());
    }

    @Test
    void toDetallesWithPersistedProductMapsPublisherName() {
        DetallesProductoDto dto = ProductoConversor.toDetallesProductoDto(producto);
        assertEquals(producto.getPublicador().getUserName(), dto.getPublicador());
    }

    @Test
    void toResumenWithPersistedProductMapsId() {
        ResumenProductoDto dto = ProductoConversor.toResumenProductoDtos(List.of(producto)).get(0);
        assertEquals(producto.getId(), dto.getId());
    }

    @Test
    void toResumenWithPersistedProductMapsCurrentPrice() {
        ResumenProductoDto dto = ProductoConversor.toResumenProductoDtos(List.of(producto)).get(0);
        assertEquals(120.0, dto.getPrecioActual());
    }
}
