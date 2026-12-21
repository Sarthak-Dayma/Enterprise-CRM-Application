package com.crm.gateway;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/** Requires a valid token on every API call and blocks cross-company requests. */
@Component
public class JwtGatewayFilter implements GlobalFilter, Ordered {

    @Value("${app.jwt.secret}")
    private String secret;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getPath().value();
        if (request.getMethod() == HttpMethod.OPTIONS
                || path.equals("/api/auth/login") || path.equals("/api/auth/register")) {
            return chain.filter(exchange);
        }

        String header = request.getHeaders().getFirst("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            return reject(exchange, HttpStatus.UNAUTHORIZED);
        }

        Claims claims;
        try {
            claims = Jwts.parser().setSigningKey(secret).parseClaimsJws(header.substring(7)).getBody();
        } catch (Exception e) {
            return reject(exchange, HttpStatus.UNAUTHORIZED);
        }

        String companyId = claims.get("companyId", String.class);
        if (companyId == null) {
            return reject(exchange, HttpStatus.UNAUTHORIZED);
        }
        for (String requested : request.getQueryParams().getOrDefault("companyId", java.util.Collections.emptyList())) {
            if (!companyId.equals(requested)) {
                return reject(exchange, HttpStatus.FORBIDDEN);
            }
        }
        String userPrefix = "/api/notifications/user/";
        if (path.startsWith(userPrefix)) {
            String requestedUser = path.substring(userPrefix.length()).split("/")[0];
            if (!requestedUser.equals(String.valueOf(claims.get("uid")))) {
                return reject(exchange, HttpStatus.FORBIDDEN);
            }
        }
        return chain.filter(exchange);
    }

    private Mono<Void> reject(ServerWebExchange exchange, HttpStatus status) {
        exchange.getResponse().setStatusCode(status);
        return exchange.getResponse().setComplete();
    }

    @Override
    public int getOrder() {
        return -100;
    }
}
