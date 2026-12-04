package cl.glowlab.ms_pagos.controller;

import cl.glowlab.ms_pagos.model.*;
import cl.glowlab.ms_pagos.service.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import java.util.*;
import cl.glowlab.ms_pagos.dto.*;
@RestController @RequiredArgsConstructor @RequestMapping("/api/v1/pagos")
public class PagoController {
    private final PagoService service;
    @PostMapping("/procesar") public PagoResponseDTO procesar(@Valid @RequestBody PagoRequestDTO req) { return service.procesar(req); }
    @GetMapping("/pedido/{id}") public Pago porPedido(@PathVariable Long id) { return service.porPedido(id); }
    @GetMapping("/usuario/{id}") public List<Pago> porUsuario(@PathVariable Long id) { return service.porUsuario(id); }
    @GetMapping("/boletas") public List<Boleta> boletas() { return service.boletas(); }
    @GetMapping("/boletas/{id}") public Boleta boleta(@PathVariable Long id) { return service.boleta(id); }
    @GetMapping("/boletas/pedido/{id}") public Boleta boletaPedido(@PathVariable Long id) { return service.boletaPedido(id); }
}
