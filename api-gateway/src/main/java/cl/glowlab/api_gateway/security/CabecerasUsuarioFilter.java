package cl.glowlab.api_gateway.security;

import org.springframework.cloud.gateway.filter.*;
import org.springframework.core.Ordered;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
@Component
public class CabecerasUsuarioFilter implements GlobalFilter, Ordered {
    public int getOrder() { return -1; }
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        var limpio = exchange.mutate().request(r -> r.headers(h -> { h.remove("X-Usuario-Id"); h.remove("X-Usuario-Rol"); })).build();
        return limpio.getPrincipal().ofType(JwtAuthenticationToken.class)
            .map(auth -> limpio.mutate().request(r -> r.headers(h -> {
                h.set("X-Usuario-Id", String.valueOf(auth.getToken().getClaims().get("id")));
                h.set("X-Usuario-Rol", auth.getToken().getClaimAsString("rol"));
            })).build()).defaultIfEmpty(limpio).flatMap(chain::filter);
    }
}
