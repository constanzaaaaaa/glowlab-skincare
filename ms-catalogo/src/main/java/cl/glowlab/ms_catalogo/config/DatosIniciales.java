package cl.glowlab.ms_catalogo.config;

import cl.glowlab.ms_catalogo.model.*;
import cl.glowlab.ms_catalogo.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import java.math.BigDecimal;
import java.util.*;

@Component @RequiredArgsConstructor
public class DatosIniciales implements CommandLineRunner {
    private final CategoriaRepository categorias;
    private final ProductoRepository productos;
    public void run(String... args) {
        if(categorias.count()==0 && productos.count()==0) {
            Map<Integer,Long> ids=new HashMap<>();
            ids.put(1,categoria("Limpiadores"));
            ids.put(2,categoria("Sueros"));
            ids.put(3,categoria("Hidratantes"));
            ids.put(4,categoria("Protector Solar"));
            ids.put(5,categoria("Exfoliantes"));
            ids.put(6,categoria("Mascarillas"));
            ids.put(7,categoria("Contorno de Ojos"));
            producto("GL-001","Hydra Glow Serum","Serum concentrado en acido hialuronico que hidrata en profundidad y aporta luminosidad inmediata a la piel.","15990",18,4,ids.get(2),"productos/hidratante1.webp");
            producto("GL-002","Pure Clay Cleanser","Limpiador facial en gel con arcilla blanca que remueve impurezas sin resecar la piel.","9990",25,5,ids.get(1),"productos/limpiador1.jpg");
            producto("GL-003","Velvet Repair Cream","Crema reparadora de textura aterciopelada, ideal para restaurar la barrera cutanea durante la noche.","18990",14,3,ids.get(3),"productos/crema.webp");
            producto("GL-004","Sun Shield SPF50","Protector solar facial de amplio espectro, textura ligera y acabado natural, resistente al agua.","13990",20,5,ids.get(4),"productos/bloqueador1.jpg");
            producto("GL-005","Gentle Glow Scrub","Exfoliante suave con microparticulas naturales que renueva la piel sin causar irritacion.","11990",16,4,ids.get(5),"productos/exfoliante1.jpg");
            producto("GL-006","Rose Clay Mask","Mascarilla purificante de arcilla rosada que equilibra la produccion de sebo y afina los poros.","12990",12,3,ids.get(6),"productos/mascarilla.jfif");
            producto("GL-007","Bright Eye Contour","Contorno de ojos iluminador que reduce ojeras y lineas de expresion con cafeina y vitamina E.","14990",3,4,ids.get(7),"productos/contorno1.webp");
            producto("GL-008","Vitamin C Radiance Serum","Serum antioxidante con vitamina C estabilizada que unifica el tono e ilumina la piel opaca.","16990",9,3,ids.get(2),"productos/suero1.webp");
        }
        productos.findByCodigo("GL-002").ifPresent(p -> {
            if(p.getOfertaTipo()==null || p.getOfertaTipo().isBlank()) { p.setOfertaTipo("2x1"); productos.save(p); }
        });
        productos.findByCodigo("GL-008").ifPresent(p -> {
            if(p.getOfertaTipo()==null || p.getOfertaTipo().isBlank()) {
                p.setOfertaTipo("porcentaje"); p.setDescuentoPorcentaje(20); productos.save(p);
            }
        });
    }
    private Long categoria(String nombre) { Categoria c=new Categoria(); c.setNombre(nombre); return categorias.save(c).getId(); }
    private void producto(String codigo,String nombre,String descripcion,String precio,int stock,int critico,Long categoria,String imagen) {
        Producto p=new Producto(); p.setCodigo(codigo); p.setNombre(nombre); p.setDescripcion(descripcion); p.setPrecio(new BigDecimal(precio)); p.setStock(stock); p.setStockCritico(critico); p.setCategoriaId(categoria); p.setImagen(imagen);
        if("GL-002".equals(codigo)) p.setOfertaTipo("2x1");
        if("GL-008".equals(codigo)) { p.setOfertaTipo("porcentaje"); p.setDescuentoPorcentaje(20); }
        productos.save(p);
    }
}
