package com.budgetx.gateway.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.InetSocketAddress;

import org.junit.jupiter.api.Test;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;

import com.budgetx.gateway.filter.JwtAuthenticationFilter;

class RateLimitConfigTest {

    private final RateLimitConfig config = new RateLimitConfig();

    @Test
    void signedInCallerIsKeyedByUser() {
        var request = MockServerHttpRequest.get("/api/emis").remoteAddress(address("172.18.0.9"))
                .header(JwtAuthenticationFilter.USER_ID_HEADER, "7");

        assertThat(key(request)).isEqualTo("user:7");
    }

    @Test
    void anonymousCallThroughNginxIsKeyedByTheRealClient() {
        var request = MockServerHttpRequest.post("/api/auth/login").remoteAddress(address("172.18.0.9"))
                .header(RateLimitConfig.REAL_IP_HEADER, "203.0.113.25");

        assertThat(key(request)).isEqualTo("ip:203.0.113.25");
    }

    @Test
    void directCallerCannotChooseItsOwnKey() {
        var request = MockServerHttpRequest.post("/api/auth/login").remoteAddress(address("198.51.100.4"))
                .header(RateLimitConfig.REAL_IP_HEADER, "203.0.113.25");

        assertThat(key(request)).isEqualTo("ip:198.51.100.4");
    }

    @Test
    void internalCallWithoutHeaderUsesThePeer() {
        var request = MockServerHttpRequest.post("/api/auth/login").remoteAddress(address("127.0.0.1"));

        assertThat(key(request)).isEqualTo("ip:127.0.0.1");
    }

    private String key(MockServerHttpRequest.BaseBuilder<?> request) {
        return config.userOrIpKeyResolver().resolve(MockServerWebExchange.from(request)).block();
    }

    private static InetSocketAddress address(String ip) {
        return new InetSocketAddress(ip, 40000);
    }
}
