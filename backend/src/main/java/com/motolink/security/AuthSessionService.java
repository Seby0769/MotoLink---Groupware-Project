package com.motolink.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.rememberme.TokenBasedRememberMeServices;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfAuthenticationStrategy;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.stereotype.Service;

// Porneste sesiunea userului dupa login sau dupa inregistrare.
// (Cu formLogin, Spring ar face toti pasii de mai jos singur; avand login JSON propriu,
// ii facem explicit aici.)
@Service
public class AuthSessionService {

    private final AuthenticationManager authenticationManager;
    private final AppUserDetailsService userDetailsService;
    private final SecurityContextRepository securityContextRepository;
    private final TokenBasedRememberMeServices rememberMeServices;
    private final CsrfAuthenticationStrategy csrfAuthenticationStrategy;

    public AuthSessionService(AuthenticationManager authenticationManager,
                              AppUserDetailsService userDetailsService,
                              SecurityContextRepository securityContextRepository,
                              TokenBasedRememberMeServices rememberMeServices,
                              CookieCsrfTokenRepository csrfTokenRepository) {
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.securityContextRepository = securityContextRepository;
        this.rememberMeServices = rememberMeServices;
        this.csrfAuthenticationStrategy = new CsrfAuthenticationStrategy(csrfTokenRepository);
    }

    // Login: verifica username/email + parola. Daca sunt gresite, AuthenticationManager
    // arunca BadCredentialsException (transformata in 401 de GlobalExceptionHandler).
    public CurrentUser login(String login, String password, boolean rememberMe,
                             HttpServletRequest request, HttpServletResponse response) {
        Authentication authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(login, password));
        startSession(authentication, rememberMe, request, response);
        return (CurrentUser) authentication.getPrincipal();
    }

    // Dupa inregistrare: contul tocmai a fost creat, deci nu mai verificam parola din nou.
    public void loginAfterRegister(String username, boolean rememberMe,
                                   HttpServletRequest request, HttpServletResponse response) {
        UserDetails user = userDetailsService.loadUserByUsername(username);
        Authentication authentication =
                UsernamePasswordAuthenticationToken.authenticated(user, null, user.getAuthorities());
        startSession(authentication, rememberMe, request, response);
    }

    private void startSession(Authentication authentication, boolean rememberMe,
                              HttpServletRequest request, HttpServletResponse response) {
        // 1. Protectie "session fixation": daca exista deja o sesiune (dinainte de login),
        //    ii schimbam id-ul, ca un id vechi/furat sa nu devina o sesiune logata.
        if (request.getSession(false) != null) {
            request.changeSessionId();
        }

        // 2. Salvam userul logat in sesiune: de acum cookie-ul JSESSIONID inseamna "logat"
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response);

        // 3. Token CSRF nou dupa login, trimis imediat inapoi in cookie-ul XSRF-TOKEN
        csrfAuthenticationStrategy.onAuthentication(authentication, request, response);
        CsrfToken newToken = (CsrfToken) request.getAttribute(CsrfToken.class.getName());
        if (newToken != null) {
            newToken.getToken();
        }

        // 4. "Tine-ma minte": cookie remember-me valabil 1 an
        if (rememberMe) {
            rememberMeServices.loginSuccess(request, response, authentication);
        }
    }
}
