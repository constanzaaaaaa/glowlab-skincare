package cl.glowlab.ms_pedidos.client;

import cl.glowlab.ms_pedidos.dto.PagoDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
@FeignClient(name="ms-pagos")
public interface PagoClient {
    @PostMapping("/api/v1/pagos/procesar") PagoDTO.Respuesta procesar(@RequestBody PagoDTO pago);
}
