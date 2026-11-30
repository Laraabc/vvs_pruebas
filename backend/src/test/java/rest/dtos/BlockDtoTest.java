package rest.dtos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import es.udc.paproject.backend.rest.dtos.BlockDto;

class BlockDtoTest {

    @Test
    void testConstructorCopiesItems() {
        List<String> items = new ArrayList<>(List.of("first"));
        BlockDto<String> dto = new BlockDto<>(items, false);

        items.add("second");

        assertEquals(1, dto.getItems().size());
    }

    @Test
    void testGetterDoesNotExposeMutableItems() {
        BlockDto<String> dto = new BlockDto<>(new ArrayList<>(List.of("first")), false);

        assertThrows(UnsupportedOperationException.class, () -> dto.getItems().add("second"));
    }

    @Test
    void testSetterCopiesItems() {
        BlockDto<String> dto = new BlockDto<>();
        List<String> items = new ArrayList<>(List.of("first"));

        dto.setItems(items);
        items.add("second");

        assertEquals(1, dto.getItems().size());
    }
}
