package cl.glowlab.ms_pagos.service;

import cl.glowlab.ms_pagos.dto.PagoRequestDTO;
import cl.glowlab.ms_pagos.model.*;
import cl.glowlab.ms_pagos.repository.*;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PagoServiceTest {
    private final PagoRepository pagos=mock(PagoRepository.class);
    private final BoletaRepository boletas=mock(BoletaRepository.class);
    @Test void pagoRechazadoNoGeneraBoleta() {
        when(pagos.findByPedidoId(1L)).thenReturn(Optional.empty());
        when(pagos.save(any(Pago.class))).thenAnswer(i->i.getArgument(0));
        var respuesta=new PagoService(pagos,boletas).procesar(new PagoRequestDTO(1L,2L,new BigDecimal("11900"),true));
        assertEquals("RECHAZADO",respuesta.estado());
        assertNull(respuesta.folioBoleta());
        verifyNoInteractions(boletas);
    }
}
