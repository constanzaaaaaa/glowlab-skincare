package cl.glowlab.ms_pedidos.service;

import cl.glowlab.ms_pedidos.model.*;
import cl.glowlab.ms_pedidos.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import lombok.RequiredArgsConstructor;
import java.util.*;
import java.math.BigDecimal;
import cl.glowlab.ms_pedidos.client.*;
import cl.glowlab.ms_pedidos.dto.*;
import feign.FeignException;
@Service @RequiredArgsConstructor
public class PedidoService {
    private final PedidoRepository pedidos;
    private final CatalogoClient catalogo;
    private final PagoClient pagos;
    public List<Pedido> listar() { return pedidos.findAll(); }
    public List<Pedido> porUsuario(Long id) { return pedidos.findByUsuarioIdOrderByIdDesc(id); }
    public Pedido obtener(Long id) { return pedidos.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Registro no encontrado")); }
    public Pedido crear(Long usuarioId,CrearPedidoDTO req) {
        Pedido p=new Pedido(); p.setUsuarioId(usuarioId);
        Map<Long,Integer> cantidades=new TreeMap<>();
        for(var i:req.items()) cantidades.merge(i.productoId(),i.cantidad(),Math::addExact);
        BigDecimal total=BigDecimal.ZERO;
        for(var i:cantidades.entrySet()) {
            ProductoDTO prod;
            try { prod=catalogo.obtener(i.getKey()); } catch(FeignException.NotFound e) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Producto inexistente"); }
            if(!"ACTIVO".equals(prod.estado()) || prod.stock()<i.getValue()) throw new ResponseStatusException(HttpStatus.CONFLICT,"Stock insuficiente");
            PedidoItem item=new PedidoItem(); item.setProductoId(prod.id()); item.setCodigo(prod.codigo()); item.setNombre(prod.nombre()); item.setCantidad(i.getValue()); item.setPrecioUnitario(prod.precio());
            p.getItems().add(item); total=total.add(prod.precio().multiply(BigDecimal.valueOf(i.getValue())));
        }
        p.setTotal(total); p=pedidos.save(p);
        if(req.simularRechazo()) {
            pagos.procesar(new PagoDTO(p.getId(),usuarioId,total,true));
            p.setEstado(Pedido.Estado.RECHAZADO); p.setMotivoRechazo("Pago simulado rechazado"); return pedidos.save(p);
        }
        // Descuenta en una transaccion del catalogo antes de confirmar el pago simulado.
        try { catalogo.descontar(cantidades.entrySet().stream().map(i -> new CrearPedidoDTO.Item(i.getKey(),i.getValue())).toList()); }
        catch(FeignException.Conflict e) { p.setEstado(Pedido.Estado.RECHAZADO); p.setMotivoRechazo("Stock insuficiente"); return pedidos.save(p); }
        var pago=pagos.procesar(new PagoDTO(p.getId(),usuarioId,total,false));
        if(pago==null || !"APROBADO".equals(pago.estado())) throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,"Pago no confirmado; pedido pendiente de revision");
        p.setEstado(Pedido.Estado.PAGADO); p.setFolioBoleta(pago.folioBoleta()); return pedidos.save(p);
    }
}
