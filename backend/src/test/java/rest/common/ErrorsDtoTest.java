package rest.common;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import es.udc.paproject.backend.rest.common.ErrorsDto;
import es.udc.paproject.backend.rest.common.FieldErrorDto;

class ErrorsDtoTest {

    @Test
    void testConstructorCopiesFieldErrors() {
        List<FieldErrorDto> fieldErrors = new ArrayList<>();
        fieldErrors.add(new FieldErrorDto("name", "invalid"));
        ErrorsDto dto = new ErrorsDto(fieldErrors);

        fieldErrors.add(new FieldErrorDto("email", "invalid"));

        assertEquals(1, dto.getFieldErrors().size());
    }

    @Test
    void testGetterDoesNotExposeMutableFieldErrors() {
        List<FieldErrorDto> fieldErrors = new ArrayList<>();
        fieldErrors.add(new FieldErrorDto("name", "invalid"));
        ErrorsDto dto = new ErrorsDto(fieldErrors);

        assertThrows(UnsupportedOperationException.class,
                () -> dto.getFieldErrors().add(new FieldErrorDto("email", "invalid")));
    }

    @Test
    void testSetterCopiesFieldErrors() {
        ErrorsDto dto = new ErrorsDto("error");
        List<FieldErrorDto> fieldErrors = new ArrayList<>();
        fieldErrors.add(new FieldErrorDto("name", "invalid"));

        dto.setFieldErrors(fieldErrors);
        fieldErrors.add(new FieldErrorDto("email", "invalid"));

        assertEquals(1, dto.getFieldErrors().size());
    }
}
