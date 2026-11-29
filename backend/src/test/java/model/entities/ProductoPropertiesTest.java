package model.entities;

import es.udc.paproject.backend.model.entities.Producto;
import es.udc.paproject.backend.model.entities.Puja;
import net.jqwik.api.Arbitraries;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.ForAll;
import net.jqwik.api.Provide;
import net.jqwik.api.Property;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ProductoPropertiesTest {

    @Test
    void tiempoRestanteEsCeroSiFaltaLaFechaDeFin() {
        Producto producto = new Producto();
        producto.setFechaPublicacion(LocalDateTime.now());

        assertEquals(0L, producto.obtenerTiempoRestante());
    }

    @Test
    void tiempoRestanteEsCeroSiFaltaLaFechaDePublicacion() {
        Producto producto = new Producto();
        producto.setFechaFinPuja(LocalDateTime.now());

        assertEquals(0L, producto.obtenerTiempoRestante());
    }

    @Property
    void tienePujasReflejaSiHayPujaGanadora(@ForAll boolean tienePujaGanadora) {
        Producto producto = new Producto();
        producto.setPujaGanadora(tienePujaGanadora ? new Puja() : null);

        assertEquals(tienePujaGanadora, producto.tienePujas());
    }

    @Test
    void tienePujasEsFalseSinPujaGanadora() {
        Producto producto = new Producto();
        producto.setPujaGanadora(null);

        assertEquals(false, producto.tienePujas());
    }

    @Property
    void tiempoRestanteDevuelveMinutosCompletosParaFechasFuturas(
            @ForAll("duracionesEnMinutos") int duracionMinutos,
            @ForAll("segundosRestantes") int segundosRestantes) {
        LocalDateTime ahora = LocalDateTime.now().withNano(0);
        Producto producto = new Producto();
        producto.setFechaPublicacion(ahora.minusMinutes(1));
        producto.setFechaFinPuja(ahora.plusMinutes(duracionMinutos).plusSeconds(segundosRestantes));

        assertEquals((long) duracionMinutos, producto.obtenerTiempoRestante());
    }

    @Property
    void tiempoRestanteEsNegativoParaSubastasVencidas(
            @ForAll("duracionesEnMinutos") int minutosVencidos,
            @ForAll("segundosVencidos") int segundosVencidos) {
        LocalDateTime ahora = LocalDateTime.now().withNano(0);
        Producto producto = new Producto();
        producto.setFechaPublicacion(ahora.minusMinutes(minutosVencidos + 1L));
        producto.setFechaFinPuja(ahora.minusMinutes(minutosVencidos).minusSeconds(segundosVencidos));

        assertEquals(-(long) minutosVencidos, producto.obtenerTiempoRestante());
    }

    @Provide
    Arbitrary<Integer> duracionesEnMinutos() {
        return Arbitraries.integers().between(1, 1440);
    }

    @Provide
    Arbitrary<Integer> segundosRestantes() {
        return Arbitraries.integers().between(30, 59);
    }

    @Provide
    Arbitrary<Integer> segundosVencidos() {
        return Arbitraries.integers().between(1, 20);
    }
}
