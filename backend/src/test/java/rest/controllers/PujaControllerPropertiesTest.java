package rest.controllers;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.util.Locale;

import org.springframework.context.MessageSource;
import org.springframework.test.util.ReflectionTestUtils;

import es.udc.paproject.backend.model.exceptions.PujaValorNoValidoException;
import es.udc.paproject.backend.rest.controllers.PujaController;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.DoubleRange;
import net.jqwik.api.constraints.LongRange;

class PujaControllerPropertiesTest {

    private static final Locale LOCALE = Locale.ENGLISH;
    private static final String VALOR_NO_VALIDO_KEY = "project.exceptions.PujaValorNoValidoException";

    @Property(tries = 100)
    void propertyHandlePujaValorNoValidoExceptionPassesArgumentsInMessageOrder(
            @ForAll @DoubleRange(min = 0.01, max = 100000) double valorPuja,
            @ForAll @LongRange(min = 1) long productoId,
            @ForAll @DoubleRange(min = 0.01, max = 100000) double valorActual) {
        MessageSource propertyMessageSource = mock(MessageSource.class);
        PujaController controller = new PujaController();
        ReflectionTestUtils.setField(controller, "messageSource", propertyMessageSource);

        controller.handlePujaValorNoValidoException(
                new PujaValorNoValidoException(valorPuja, productoId, valorActual), LOCALE);

        verify(propertyMessageSource).getMessage(VALOR_NO_VALIDO_KEY,
                new Object[] {productoId, valorActual, valorPuja}, VALOR_NO_VALIDO_KEY, LOCALE);
    }

}
