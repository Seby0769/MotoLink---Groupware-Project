package com.motolink.config;

import com.motolink.security.AppUserDetailsService;
import com.motolink.security.CsrfCookieFilter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;
import org.springframework.security.web.authentication.rememberme.TokenBasedRememberMeServices;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.time.Duration;

@Configuration
public class SecurityConfig {

    // Cat timp e valabil cookie-ul "Tine-ma minte" (decizia 13i: 1 an)
    private static final int REMEMBER_ME_SECONDS = (int) Duration.ofDays(365).toSeconds();

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   TokenBasedRememberMeServices rememberMeServices,
                                                   SecurityContextRepository securityContextRepository,
                                                   CookieCsrfTokenRepository csrfTokenRepository,
                                                   @Qualifier("handlerExceptionResolver")
                                                   HandlerExceptionResolver exceptionResolver) {
        http
                // Cine are voie unde
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.POST, "/api/auth/register", "/api/auth/login").permitAll()
                        .requestMatchers("/api/**", "/ws").authenticated()
                        // Restul (paginile frontend-ului) este public
                        .anyRequest().permitAll())

                // Sesiunea: userul logat se tine minte in sesiunea HTTP (cookie JSESSIONID)
                .securityContext(context -> context.securityContextRepository(securityContextRepository))

                // CSRF: tokenul vine in cookie-ul XSRF-TOKEN, frontend-ul il trimite inapoi
                // in headerul X-XSRF-TOKEN la POST/PUT/DELETE
                .csrf(csrf -> csrf.spa().csrfTokenRepository(csrfTokenRepository))
                .addFilterAfter(new CsrfCookieFilter(), BasicAuthenticationFilter.class)

                // "Tine-ma minte": cookie remember-me, folosit cand sesiunea a expirat
                .rememberMe(rememberMe -> rememberMe.rememberMeServices(rememberMeServices))

                // POST /api/auth/logout: sterge sesiunea si cookie-ul remember-me, raspunde 204
                .logout(logout -> logout
                        .logoutUrl("/api/auth/logout")
                        .logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler(HttpStatus.NO_CONTENT)))

                // Erorile de securitate (401 nelogat, 403 CSRF) ajung la GlobalExceptionHandler,
                // ca sa aiba acelasi format ErrorResponse ca restul API-ului
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint((request, response, ex) ->
                                exceptionResolver.resolveException(request, response, null, ex))
                        .accessDeniedHandler((request, response, ex) ->
                                exceptionResolver.resolveException(request, response, null, ex)));

        return http.build();
    }

    // Verifica username/email + parola la login, folosind userii din baza si BCrypt
    @Bean
    public AuthenticationManager authenticationManager(AppUserDetailsService userDetailsService,
                                                       PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return new ProviderManager(provider);
    }

    // Remember-me cu token semnat (decizia 13f). Cheia vine din application.properties.
    @Bean
    public TokenBasedRememberMeServices rememberMeServices(@Value("${motolink.remember-me.key}") String key,
                                                           AppUserDetailsService userDetailsService) {
        TokenBasedRememberMeServices services = new TokenBasedRememberMeServices(key, userDetailsService);
        services.setTokenValiditySeconds(REMEMBER_ME_SECONDS);
        // Bifa "Tine-ma minte" vine in JSON, nu ca parametru de formular; AuthSessionService
        // apeleaza remember-me doar cand bifa e pusa, deci aici nu mai verificam parametrul.
        services.setAlwaysRemember(true);
        return services;
    }

    @Bean
    public SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    // withHttpOnlyFalse: JavaScript-ul din frontend trebuie sa poata citi cookie-ul XSRF-TOKEN
    @Bean
    public CookieCsrfTokenRepository csrfTokenRepository() {
        return CookieCsrfTokenRepository.withHttpOnlyFalse();
    }
}
