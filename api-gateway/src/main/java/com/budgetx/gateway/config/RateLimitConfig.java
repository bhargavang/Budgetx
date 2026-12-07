package com.budgetx.gateway.config;

import java.net.InetAddress;
import java.net.InetSocketAddress;

import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.server.reactive.ServerHttpRequest;

import com.budgetx.gateway.filter.JwtAuthenticationFilter;

import reactor.core.publisher.Mono;

@Configuration
public class RateLimitConfig {

    /** Set by the web app's nginx to the address it received the request from. */
    static final String REAL_IP_HEADER = "X-Real-IP";

    /** Rate-limit per authenticated user, falling back to client IP for anonymous calls. */
    @Bean
    public KeyResolver userOrIpKeyResolver() {
        return exchange -> {
            String userId = exchange.getRequest().getHeaders().getFirst(JwtAuthenticationFilter.USER_ID_HEADER);
            if (userId != null) {
                return Mono.just("user:" + userId);
            }
            return Mono.just("ip:" + clientIp(exchange.getRequest()));
        };
    }

    /**
     * Browser traffic reaches the gateway through nginx on the private compose network, so without this every
     * anonymous caller would share nginx's address and one rate-limit bucket. X-Real-IP is only trusted from a
     * private or loopback peer, so a client connecting directly can't pick its own key.
     */
    static String clientIp(ServerHttpRequest request) {
        InetSocketAddress remote = request.getRemoteAddress();
        InetAddress peer = remote != null ? remote.getAddress() : null;
        if (peer == null) {
            return "unknown";
        }
        String realIp = request.getHeaders().getFirst(REAL_IP_HEADER);
        boolean internalPeer = peer.isLoopbackAddress() || peer.isSiteLocalAddress() || peer.isLinkLocalAddress();
        if (internalPeer && realIp != null && !realIp.isBlank()) {
            return realIp.strip();
        }
        return peer.getHostAddress();
    }
}
