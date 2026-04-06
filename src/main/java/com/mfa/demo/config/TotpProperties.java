package com.mfa.demo.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app.totp")
@Getter
@Setter
public class TotpProperties {
    private String issuer;
    private int    windowSize;
    private int    qrWidth;
    private int    qrHeight;
}
