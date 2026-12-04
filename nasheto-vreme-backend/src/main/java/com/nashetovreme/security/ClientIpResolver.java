package com.nashetovreme.security;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ClientIpResolver {

    private final ProxyTrustProperties proxyTrustProperties;

    public String resolve(HttpServletRequest request) {
        String remoteAddr = request.getRemoteAddr();
        if (!isTrustedProxy(remoteAddr)) {
            return remoteAddr;
        }

        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (forwardedFor == null || forwardedFor.isBlank()) {
            return remoteAddr;
        }

        int separator = forwardedFor.indexOf(',');
        return (separator >= 0 ? forwardedFor.substring(0, separator) : forwardedFor).trim();
    }

    private boolean isTrustedProxy(String remoteAddr) {
        Set<String> trusted = proxyTrustProperties.getTrustedIps().stream()
                .map(String::trim)
                .filter(value -> !value.isBlank())
                .collect(Collectors.toSet());
        return trusted.contains(remoteAddr);
    }
}

