package cl.glowlab.ms_contenido.config;

import cl.glowlab.ms_contenido.model.*;
import cl.glowlab.ms_contenido.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.*;
@Component @RequiredArgsConstructor
public class DatosIniciales implements CommandLineRunner {
    private final ArticuloRepository articulos;
    public void run(String... args) {
        if(articulos.count()!=0) return;
        articulo("detalle-1","GLOWLAB abre sus puertas","Nace una nueva tienda online de skincare pensada por y para quienes aman cuidar su piel.","blog/apertura.jpeg","2026-08-01","Despues de meses de trabajo, hoy nace GLOWLAB Skincare, una nueva tienda online pensada por y para quienes aman cuidar su piel. Nuestro objetivo es simple: ofrecer un catalogo variado de productos de skincare, con una experiencia de compra rapida, clara y sin complicaciones.\n\nDesde el primer dia contaras con un catalogo organizado por categorias, fichas de producto con toda la informacion que necesitas, y un carrito de compras que recuerda tus productos aunque cierres el navegador.\n\nEste es solo el comienzo. En las proximas semanas seguiremos sumando productos, promociones y contenido para toda la comunidad. Gracias por ser parte de este lanzamiento.");
        articulo("detalle-2","Las tendencias skincare mas esperadas del ano","Repasamos los ingredientes y rutinas que marcaran tendencia en los proximos meses.","blog/tendencia.jpeg","2026-08-10","El mundo del skincare viene cargado de novedades este ano: ingredientes activos de nueva generacion, rutinas minimalistas y formulas pensadas para todo tipo de piel prometen marcar tendencia entre la comunidad.\n\nEntre lo mas esperado destacan los sueros con niacinamida y vitamina C estabilizada, los protectores solares con acabado invisible y las mascarillas de accion rapida pensadas para rutinas exprés. En GLOWLAB Skincare iremos sumando estos productos a nuestro catalogo apenas esten disponibles.\n\nMantente atento al blog y a nuestras redes sociales para no perderte ninguna novedad ni oferta de lanzamiento.");
        articulo("detalle-3","5 curiosidades sobre el cuidado de la piel","Datos curiosos que quizas no conocias sobre la ciencia detras del skincare.","blog/curiosidades.jpeg","2026-08-20","La piel es el organo mas grande del cuerpo humano y se renueva por completo aproximadamente cada 28 dias. Conocer como funciona ayuda a elegir mejor los productos que usamos en nuestra rutina diaria.\n\nPor ejemplo, aplicar protector solar todos los dias del ano -incluso cuando esta nublado- es una de las acciones que mas retrasa la aparicion de lineas de expresion. Tambien, la piel del contorno de ojos es hasta 10 veces mas delgada que el resto del rostro, por eso requiere productos formulados especialmente para esa zona.\n\nOtro dato curioso: el agua fria, mas que el agua caliente, ayuda a cerrar los poros despues de la limpieza facial, dejando la piel con una sensacion mas fresca y firme.");
    }
    private void articulo(String slug,String titulo,String resumen,String imagen,String fecha,String contenido) {
        Articulo a=new Articulo(); a.setSlug(slug); a.setTitulo(titulo); a.setResumen(resumen); a.setImagen(imagen); a.setFecha(LocalDate.parse(fecha)); a.setContenido(contenido); articulos.save(a);
    }
}
