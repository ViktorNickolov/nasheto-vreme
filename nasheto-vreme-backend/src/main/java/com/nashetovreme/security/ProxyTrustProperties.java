package com.nashetovreme.security;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "app.proxy")
public class ProxyTrustProperties {

    private List<String> trustedIps = new ArrayList<>(List.of("127.0.0.1", "::1"));
}

