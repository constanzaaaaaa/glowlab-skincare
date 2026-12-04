package cl.glowlab.ms_catalogo.service;

import cl.glowlab.ms_catalogo.dto.StockItemDTO;
import cl.glowlab.ms_catalogo.model.Producto;
import cl.glowlab.ms_catalogo.repository.*;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CatalogoServiceTest {
    private final ProductoRepository productos=mock(ProductoRepository.class);
    private final CatalogoService service=new CatalogoService(productos,mock(CategoriaRepository.class));

    @Test void descuentaCantidadAcumulada() {
        Producto p=new Producto(); p.setStock(5);
        when(productos.bloquear(1L)).thenReturn(Optional.of(p));
        service.descontarStock(List.of(new StockItemDTO(1L,1),new StockItemDTO(1L,2)));
        assertEquals(2,p.getStock());
    }
    @Test void rechazaStockInsuficiente() {
        Producto p=new Producto(); p.setStock(1);
        when(productos.bloquear(1L)).thenReturn(Optional.of(p));
        assertThrows(ResponseStatusException.class,()->service.descontarStock(List.of(new StockItemDTO(1L,2))));
        assertEquals(1,p.getStock());
    }
}
