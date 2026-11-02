/*
 * Copyright 2015-2017 Open Text.
 *
 * Licensed under the MIT License (the "License"); you may not use this file
 * except in compliance with the License.
 *
 * The only warranties for products and services of Open Text and its affiliates
 * and licensors ("Open Text") are as may be set forth in the express warranty
 * statements accompanying such products and services. Nothing herein should be
 * construed as constituting an additional warranty. Open Text shall not be
 * liable for technical or editorial errors or omissions contained herein. The
 * information contained herein is subject to change without notice.
 */

package com.hp.autonomy.frontend.find.idol.beanconfiguration;

import com.hp.autonomy.frontend.configuration.ConfigService;
import com.hp.autonomy.frontend.configuration.authentication.AuthenticationConfig;
import com.hp.autonomy.frontend.configuration.authentication.DefaultLoginAuthenticationProvider;
import com.hp.autonomy.frontend.find.core.beanconfiguration.FindRole;
import com.hp.autonomy.frontend.find.core.web.FindController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.ObjectPostProcessor;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.DelegatingAuthenticationEntryPoint;
import org.springframework.security.web.authentication.Http403ForbiddenEntryPoint;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcherEntry;

import java.util.List;

import static com.hp.autonomy.frontend.find.core.beanconfiguration.SecurityConfiguration.firewallAllowingUrlEncodedCharacters;

@Configuration
@Order(99)
@EnableWebSecurity
public class IdolSecurity {
    @Value("${server.reverseProxy}")
    private boolean reverseProxy;

    @Autowired
    private ConfigService<? extends AuthenticationConfig<?>> configService;

    @Autowired
    private IdolSecurityCustomizer idolSecurityCustomizer;

    @Bean
    public WebSecurityCustomizer idolWebSecurityCustomizer() throws Exception {
        return web -> web.httpFirewall(firewallAllowingUrlEncodedCharacters())
            .ignoring()
            .requestMatchers("/static-*/**")
            .requestMatchers("/customization/**");
    }

    @Bean
    protected AuthenticationManager authenticationManager() throws Exception {
        final AuthenticationManagerBuilder auth = new AuthenticationManagerBuilder(new ObjectPostProcessor<Object>() {
            @Override public <O> O postProcess(final O o) { return o; }
        });
        auth.authenticationProvider(new DefaultLoginAuthenticationProvider(configService, FindRole.CONFIG.toString()));
        idolSecurityCustomizer.getAuthenticationProviders().forEach(auth::authenticationProvider);
        return auth.build();
    }

    @Bean
    protected SecurityFilterChain idolFilterChain(final HttpSecurity http) throws Exception {
        final AuthenticationEntryPoint authenticationEntryPoint = new DelegatingAuthenticationEntryPoint(
                new LoginUrlAuthenticationEntryPoint(FindController.DEFAULT_LOGIN_PAGE),
                List.of(
                        new RequestMatcherEntry<>(
                                PathPatternRequestMatcher.withDefaults().matcher("/api/**"),
                                new Http403ForbiddenEntryPoint())
                ));

        http
            .csrf(c -> c.disable())
            .exceptionHandling(e -> e
                .authenticationEntryPoint(authenticationEntryPoint)
            ).logout(l -> l
                .logoutRequestMatcher(PathPatternRequestMatcher.pathPattern(HttpMethod.POST, "/logout"))
                .logoutSuccessUrl(FindController.DEFAULT_LOGIN_PAGE)
            ).authorizeHttpRequests(a -> a
                .requestMatchers(FindController.APP_PATH + "/**").hasAnyRole(FindRole.USER.name())
                .requestMatchers(FindController.CONFIG_PATH).hasRole(FindRole.CONFIG.name())
                // reading custom logos is public because they can be used on the login page
                .requestMatchers(HttpMethod.GET, "/api/public/customization/logo/*/current").permitAll()
                .requestMatchers("/api/public/**").hasRole(FindRole.USER.name())
                .requestMatchers("/api/bi/**").hasRole(FindRole.BI.name())
                .requestMatchers("/api/admin/config/**").hasAnyRole(FindRole.ADMIN.name(), FindRole.CONFIG.name())
                .requestMatchers("/api/admin/**").hasRole(FindRole.ADMIN.name())
                .requestMatchers(FindController.DEFAULT_LOGIN_PAGE).permitAll()
                .requestMatchers(FindController.LOGIN_PATH).permitAll()
                .requestMatchers("/").permitAll()
                .anyRequest().denyAll()
            ).headers(h -> h
                .frameOptions(f -> f.sameOrigin())
                .contentSecurityPolicy(c -> c.policyDirectives("" +
                        "default-src 'self'; " +
                        // map tiles, document preview, custom templates, previewWhitelistUrls
                        // data: is for the thumbnails built by Dropzone when a logo is uploaded
                        "img-src * data:; media-src * data:; frame-src *; " +
                        "frame-ancestors 'self'; " +
                        "script-src 'self' 'unsafe-eval'; " +
                        "style-src 'self' 'unsafe-inline'"))
            );

        idolSecurityCustomizer.customize(http, authenticationManager());
        return http.build();
    }
}
