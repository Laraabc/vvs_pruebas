package rest.common;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

import es.udc.paproject.backend.rest.common.FieldErrorDto;

class FieldErrorDtoTest {

    @Test
    void testSetYGetFieldNameConValor() {
        FieldErrorDto dto = new FieldErrorDto(null, null);
        dto.setFieldName("precio");
        assertEquals("precio", dto.getFieldName());
    }

    @Test
    void testSetYGetFieldNameConNull() {
        FieldErrorDto dto = new FieldErrorDto("precio", "mensaje");
        dto.setFieldName(null);
        assertNull(dto.getFieldName());
    }

    @Test
    void testSetYGetMessageConValor() {
        FieldErrorDto dto = new FieldErrorDto(null, null);
        dto.setMessage("No puede ser negativo");
        assertEquals("No puede ser negativo", dto.getMessage());
    }

    @Test
    void testSetYGetMessageConNull() {
        FieldErrorDto dto = new FieldErrorDto("precio", "No puede ser negativo");
        dto.setMessage(null);
        assertNull(dto.getMessage());
    }
}