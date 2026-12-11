package com.elsewhere.travel.common;

import com.elsewhere.travel.common.api.RestApiExceptionHandler;
import com.elsewhere.travel.common.security.ApiSecurityConfiguration;
import com.elsewhere.travel.common.security.ApiSecurityProperties;
import com.elsewhere.travel.common.security.JwtAuthenticationFilter;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Import;

@AutoConfiguration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@EnableConfigurationProperties(ApiSecurityProperties.class)
@Import({ApiSecurityConfiguration.class, JwtAuthenticationFilter.class, RestApiExceptionHandler.class})
public class TravelCommonAutoConfiguration {}
