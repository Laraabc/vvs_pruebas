package model.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;

import es.udc.paproject.backend.model.services.Block;

public class BlockTest {

    //pruebo getItems
    @Test
    public void testGetItemsDevuelveListaCorrecta() {
        List<String> items = Arrays.asList("a", "b");
        Block<String> block = new Block<>(items, true);

        assertEquals(items, block.getItems());
    }

    @Test
    public void testGetItemsDevuelveListaVacia() {
        Block<String> block = new Block<>(Collections.emptyList(), false);

        assertTrue(block.getItems().isEmpty());
    }

    //pruebo getExistMoreItems
    @Test
    public void testGetExistMoreItemsTrue() {
        Block<String> block = new Block<>(Collections.singletonList("a"), true);

        assertTrue(block.getExistMoreItems());
    }

    @Test
    public void testGetExistMoreItemsFalse() {
        Block<String> block = new Block<>(Collections.emptyList(), false);

        assertFalse(block.getExistMoreItems());
    }

    /*
    @Test
    public void testConstructorCopiesItems() {
        List<String> items = new ArrayList<>(Collections.singletonList("a"));
        Block<String> block = new Block<>(items, false);

        items.add("b");

        assertEquals(Collections.singletonList("a"), block.getItems());
    }
    */

    /*
    @Test
    public void testGetItemsDoesNotExposeMutableItems() {
        Block<String> block = new Block<>(new ArrayList<>(Collections.singletonList("a")), false);

        assertThrows(UnsupportedOperationException.class, () -> block.getItems().add("b"));
    }
    */

    //equals

    @Test
    public void testEqualsMismoObjeto() {
        Block<String> block = new Block<>(Arrays.asList("a", "b"), true);

        assertEquals(block, block);
    }

    @Test
    public void testEqualsObjetosIguales() {
        Block<String> block1 = new Block<>(Arrays.asList("a", "b"), true);
        Block<String> block2 = new Block<>(Arrays.asList("a", "b"), true);

        assertEquals(block1, block2);
    }

    @Test
    public void testEqualsContraNull() {
        Block<String> block = new Block<>(Arrays.asList("a", "b"), true);

        assertFalse(block.equals(null));
    }

    @Test
    public void testEqualsContraOtraClase() {
        Block<String> block = new Block<>(Arrays.asList("a", "b"), true);

        assertFalse(block.equals("otroObjeto"));
    }

    @Test
    public void testEqualsDistintoExistMoreItems() {
        Block<String> block1 = new Block<>(Arrays.asList("a", "b"), true);
        Block<String> block2 = new Block<>(Arrays.asList("a", "b"), false);

        assertNotEquals(block1, block2);
    }

    @Test
    public void testEqualsDistintosItems() {
        Block<String> block1 = new Block<>(Arrays.asList("a", "b"), true);
        Block<String> block2 = new Block<>(Arrays.asList("a", "c"), true);

        assertNotEquals(block1, block2);
    }

    @Test
    public void testEqualsItemsNullEnUno() {
        Block<String> block1 = new Block<>(null, false);
        Block<String> block2 = new Block<>(Collections.singletonList("a"), false);

        assertNotEquals(block1, block2);
    }

    @Test
    public void testEqualsItemsNullEnAmbos() {
        Block<String> block1 = new Block<>(null, false);
        Block<String> block2 = new Block<>(null, false);

        assertEquals(block1, block2);
    }

    //hashcode 
    
    @Test
    public void testHashCodeIgualParaObjetosIguales() {
        Block<String> block1 = new Block<>(Arrays.asList("a", "b"), true);
        Block<String> block2 = new Block<>(Arrays.asList("a", "b"), true);

        assertEquals(block1.hashCode(), block2.hashCode());
    }

    @Test
    public void testHashCodeConItemsNull() {
        Block<String> block = new Block<>(null, false);

        assertEquals(31 * (31 + 1237), block.hashCode());
    }

    @Test
    public void testHashCodeConItemsCalculaValorEsperado() {
        List<String> items = Arrays.asList("a", "b");
        Block<String> block = new Block<>(items, true);

        assertEquals(31 * (31 + 1231) + items.hashCode(), block.hashCode());
    }
}