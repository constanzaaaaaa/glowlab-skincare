package cl.glowlab.ms_pagos.service;

import cl.glowlab.ms_pagos.model.*;
import cl.glowlab.ms_pagos.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import lombok.RequiredArgsConstructor;
import java.util.*;
import java.math.BigDecimal;
import cl.glowlab.ms_pagos.dto.*;
import java.math.RoundingMode;
@Service @RequiredArgsConstructor
public class PagoService {
    private final PagoRepository pagos;
    private final BoletaRepository boletas;
    @Transactional public PagoResponseDTO procesar(PagoRequestDTO req) {
        var existente=pagos.findByPedidoId(req.pedidoId());
        if(existente.isPresent()) return new PagoResponseDTO(existente.get().getEstado(),boletas.findByPedidoId(req.pedidoId()).map(Boleta::getId).orElse(null));
        Pago p=new Pago(); p.setPedidoId(req.pedidoId()); p.setUsuarioId(req.usuarioId()); p.setMonto(req.monto()); p.setEstado(req.simularRechazo()?"RECHAZADO":"APROBADO"); p=pagos.save(p);
        if(req.simularRechazo()) return new PagoResponseDTO(p.getEstado(),null);
        Boleta b=new Boleta(); b.setPedidoId(p.getPedidoId()); b.setPagoId(p.getId()); b.setUsuarioId(p.getUsuarioId()); b.setTotal(p.getMonto());
        b.setNeto(p.getMonto().divide(new BigDecimal("1.19"),2,RoundingMode.HALF_UP)); b.setIva(b.getTotal().subtract(b.getNeto()));
        return new PagoResponseDTO(p.getEstado(),boletas.save(b).getId());
    }
    public Pago porPedido(Long id) { return pagos.findByPedidoId(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Registro no encontrado")); }
    public List<Pago> porUsuario(Long id) { return pagos.findByUsuarioId(id); }
    public List<Boleta> boletas() { return boletas.findAll(); }
    public Boleta boleta(Long id) { return boletas.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Registro no encontrado")); }
    public Boleta boletaPedido(Long id) { return boletas.findByPedidoId(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Registro no encontrado")); }
}
