//
//package com.jitu.linkedIn.APIGateway.filter;
//
//import com.jitu.linkedIn.APIGateway.JwtService;
//import io.jsonwebtoken.JwtException;
//import lombok.extern.slf4j.Slf4j;
//
//import org.springframework.cloud.gateway.filter.GatewayFilter;
//import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
//import org.springframework.http.HttpStatus;
//import org.springframework.web.server.ServerWebExchange;
//
//@Slf4j
//public class AuthenticationFilterGatewayFilterFactory
//        extends AbstractGatewayFilterFactory<AuthenticationFilterGatewayFilterFactory.Config> {
//
//    private final JwtService jwtService;
//
//    public AuthenticationFilterGatewayFilterFactory(JwtService jwtService) {
//        super(Config.class);
//        this.jwtService = jwtService;
//    }
//
//    @Override
//    public String name() {
//        return "AuthenticationFilter";
//    }
//
//    @Override
//    public GatewayFilter apply(Config config) {
//
//        return (exchange, chain) -> {
//
//            log.info("Auth request: {}", exchange.getRequest().getURI());
//
//            final String tokenHeader =
//                    exchange.getRequest().getHeaders().getFirst("Authorization");
//
//            if (tokenHeader == null || !tokenHeader.startsWith("Bearer ")) {
//                log.warn("Authorization header missing or invalid");
//                exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
//                return exchange.getResponse().setComplete();
//            }
//
//            final String token = tokenHeader.substring(7);
//
//            try {
//                String userId = jwtService.getUserIdFromToken(token);
//
//                log.info("Authenticated user ID: {}", userId);
//
//                ServerWebExchange mutatedExchange = exchange.mutate()
//                        .request(request -> request.header("X-User-Id", userId))
//                        .build();
//
//                return chain.filter(mutatedExchange);
//
//            } catch (JwtException e) {
//                log.error("JWT validation failed: {}", e.getMessage());
//                exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
//                return exchange.getResponse().setComplete();
//            }
//        };
//    }
//
//    public static class Config {
//    }
//}
