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
import java.math.RoundingMode;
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
        Pedido p=new Pedido();
        p.setUsuarioId(usuarioId);
        guardarEntrega(p, req.entrega());

        Map<Long,Integer> cantidades=new TreeMap<>();
        for(var i:req.items()) cantidades.merge(i.productoId(),i.cantidad(),Math::addExact);
        BigDecimal total=BigDecimal.ZERO;

        for(var i:cantidades.entrySet()) {
            ProductoDTO prod;
            try { prod=catalogo.obtener(i.getKey()); }
            catch(FeignException.NotFound e) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Producto inexistente"); }

            if(!"ACTIVO".equals(prod.estado()) || prod.stock()<i.getValue()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,"Stock insuficiente");
            }

            BigDecimal precio=prod.precio();
            BigDecimal unidades=BigDecimal.valueOf(i.getValue());
            BigDecimal descuento=BigDecimal.ZERO;
            String oferta=prod.ofertaTipo()==null ? "ninguna" : prod.ofertaTipo().toLowerCase(Locale.ROOT);
            String etiquetaOferta="";

            if("2x1".equals(oferta)) {
                descuento=precio.multiply(BigDecimal.valueOf(i.getValue()/2));
                etiquetaOferta="2x1";
            } else if("porcentaje".equals(oferta)) {
                int porcentaje=Math.max(0,Math.min(90,prod.descuentoPorcentaje()==null ? 0 : prod.descuentoPorcentaje()));
                BigDecimal precioOferta=precio.multiply(BigDecimal.valueOf(100-porcentaje))
                    .divide(BigDecimal.valueOf(100),0,RoundingMode.HALF_UP);
                descuento=precio.subtract(precioOferta).multiply(unidades);
                etiquetaOferta="-" + porcentaje + "%";
            }

            BigDecimal subtotal=precio.multiply(unidades).subtract(descuento);
            PedidoItem item=new PedidoItem();
            item.setProductoId(prod.id());
            item.setCodigo(prod.codigo());
            item.setNombre(prod.nombre());
            item.setCantidad(i.getValue());
            item.setPrecioUnitario(precio);
            item.setOferta(etiquetaOferta);
            item.setDescuento(descuento);
            item.setSubtotal(subtotal);
            p.getItems().add(item);
            total=total.add(subtotal);
        }

        p.setTotal(total);
        p=pedidos.save(p);
        if(req.simularRechazo()) {
            pagos.procesar(new PagoDTO(p.getId(),usuarioId,total,true));
            p.setEstado(Pedido.Estado.RECHAZADO);
            p.setMotivoRechazo("Pago simulado rechazado");
            return pedidos.save(p);
        }

        // Descuenta el stock en una transaccion del catalogo antes de confirmar el pago simulado.
        try {
            catalogo.descontar(cantidades.entrySet().stream()
                .map(i -> new CrearPedidoDTO.Item(i.getKey(),i.getValue())).toList());
        } catch(FeignException.Conflict e) {
            p.setEstado(Pedido.Estado.RECHAZADO);
            p.setMotivoRechazo("Stock insuficiente");
            return pedidos.save(p);
        }

        var pago=pagos.procesar(new PagoDTO(p.getId(),usuarioId,total,false));
        if(pago==null || !"APROBADO".equals(pago.estado())) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,"Pago no confirmado; pedido pendiente de revision");
        }
        p.setEstado(Pedido.Estado.PAGADO);
        p.setFolioBoleta(pago.folioBoleta());
        return pedidos.save(p);
    }

    private void guardarEntrega(Pedido pedido, CrearPedidoDTO.Entrega entrega) {
        if(entrega==null) return;
        pedido.setEntregaNombre(entrega.nombre());
        pedido.setEntregaApellidos(entrega.apellidos());
        pedido.setEntregaCorreo(entrega.correo());
        pedido.setEntregaTelefono(entrega.telefono());
        pedido.setEntregaDireccion(entrega.direccion());
        pedido.setEntregaDepartamento(entrega.departamento());
        pedido.setEntregaReferencia(entrega.referencia());
        pedido.setEntregaRegionId(entrega.regionId());
        pedido.setEntregaRegion(entrega.region());
        pedido.setEntregaComunaId(entrega.comunaId());
        pedido.setEntregaComuna(entrega.comuna());
    }
}
