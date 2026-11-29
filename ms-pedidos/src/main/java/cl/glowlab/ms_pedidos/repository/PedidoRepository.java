package cl.glowlab.ms_pedidos.repository;

import cl.glowlab.ms_pedidos.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    List<Pedido> findByUsuarioIdOrderByIdDesc(Long usuarioId);
}
