package rest.dtos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import es.udc.paproject.backend.rest.dtos.BlockDto;

class BlockDtoTest {

    /*
    @Test
    void testConstructorCopiesItems() {
        List<String> items = new ArrayList<>(List.of("first"));
        BlockDto<String> dto = new BlockDto<>(items, false);

        items.add("second");

        assertEquals(1, dto.getItems().size());
    }
    */

    /*
    @Test
    void testGetterDoesNotExposeMutableItems() {
        BlockDto<String> dto = new BlockDto<>(new ArrayList<>(List.of("first")), false);

        assertThrows(UnsupportedOperationException.class, () -> dto.getItems().add("second"));
    }
    */

    /*
    @Test
    void testSetterCopiesItems() {
        BlockDto<String> dto = new BlockDto<>();
        List<String> items = new ArrayList<>(List.of("first"));

        dto.setItems(items);
        items.add("second");

        assertEquals(1, dto.getItems().size());
    }
    */

    @Test
    void testConstructorVacio() {
        BlockDto<String> dto = new BlockDto<>();
        assertNotNull(dto);
    }

    @Test
    void testSetYGetItemsConLista() {
        BlockDto<String> dto = new BlockDto<>();
        List<String> items = List.of("item1", "item2");
        dto.setItems(items);
        assertEquals(items, dto.getItems());
    }

    @Test
    void testSetYGetItemsConNull() {
        BlockDto<String> dto = new BlockDto<>(List.of("item1"), true);
        dto.setItems(null);
        assertNull(dto.getItems());
    }

    @Test
    void testSetYGetExistMoreItemsTrue() {
        BlockDto<String> dto = new BlockDto<>();
        dto.setExistMoreItems(true);
        assertTrue(dto.getExistMoreItems());
    }

    @Test
    void testSetYGetExistMoreItemsFalse() {
        BlockDto<String> dto = new BlockDto<>(List.of(), true);
        dto.setExistMoreItems(false);
        assertFalse(dto.getExistMoreItems());
    }
}
