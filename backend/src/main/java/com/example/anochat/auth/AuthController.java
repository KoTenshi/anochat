package com.example.anochat.auth;

import com.example.anochat.DTO.requests.CreateOrLoginUserRequest;
import com.example.anochat.DTO.responses.CsrfResponse;
import com.example.anochat.DTO.responses.LoginResponse;
import com.example.anochat.DTO.responses.UserResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.CsrfTokenRepository;
import org.springframework.security.web.csrf.XorCsrfTokenRequestAttributeHandler;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;
    private final CsrfTokenRepository csrfTokenRepository;

    public AuthController(AuthService authService, AuthenticationManager authenticationManager, SecurityContextRepository securityContextRepository, CsrfTokenRepository csrfTokenRepository){
        this.authService = authService;
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
        this.csrfTokenRepository = csrfTokenRepository;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login (@RequestBody CreateOrLoginUserRequest body, HttpServletRequest request, HttpServletResponse response) {
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(UsernamePasswordAuthenticationToken.unauthenticated(body.username(), body.password()));

        } catch (BadCredentialsException exception) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        if (request.getSession(false) != null) {
            request.changeSessionId();
        }

        //generates a new CSRF-Token and invalidates the old one at the same time
        CsrfToken newToken = csrfTokenRepository.generateToken(request);
        csrfTokenRepository.saveToken(newToken, request, response);

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response);

        //handler.handle updates the CSRF-Token within the request object
        var handler = new XorCsrfTokenRequestAttributeHandler();
        handler.handle(request, response, () -> newToken);
        CsrfToken responseToken = (CsrfToken) request.getAttribute(CsrfToken.class.getName());


        return ResponseEntity.ok(new LoginResponse(
                authService.getUserResponse(authentication.getName()),
                new CsrfResponse(responseToken.getHeaderName(), responseToken.getToken())
                ));
    }

    @GetMapping("/csrf")
    public CsrfResponse csrf(CsrfToken token) {
        return new CsrfResponse (token.getHeaderName(), token.getToken());
    }

}