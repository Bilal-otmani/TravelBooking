package com.elsewhere.travel.common.security;

import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "security")
public class ApiSecurityProperties {
        private List<String> publicPaths = new ArrayList<>(List.of(
            "/api/users/register", "/api/users/login", "/api/search/**"));

    public List<String> getPublicPaths() {
        return publicPaths;
    }

    public void setPublicPaths(List<String> publicPaths) {
        this.publicPaths = publicPaths;
    }
}
