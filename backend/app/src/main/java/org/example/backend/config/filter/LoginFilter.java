package org.example.backend.config.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.backend.user.RefreshCookie;
import org.example.backend.user.model.AuthUserDetails;
import org.example.backend.user.model.TokenDto;
import org.example.backend.user.model.UserDto;
import org.example.backend.user.service.AuthService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class LoginFilter extends UsernamePasswordAuthenticationFilter {
    private final AuthenticationManager authenticationManager;
    private final AuthService authService;
    private final RefreshCookie refreshCookie;

    public LoginFilter(
            AuthenticationManager authenticationManager,
            AuthService authService,
            RefreshCookie refreshCookie) {

        super(authenticationManager);
        this.authenticationManager = authenticationManager;
        this.authService = authService;
        this.refreshCookie = refreshCookie;
        setFilterProcessesUrl("/auth/login");
    }

    @Override
    protected void successfulAuthentication(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain,
            Authentication authResult) throws IOException, ServletException {

        AuthUserDetails user = (AuthUserDetails) authResult.getPrincipal();

        TokenDto.AuthTokenResponse tokens = authService.issueTokens(
                user.getIdx(),
                user.getId(),
                user.getEmail(),
                user.getName(),
                user.getRole(),
                user.getCompanyName(),
                user.getDepartment()
        );

        response.setHeader("Authorization", "Bearer " + tokens.accessToken());

        response.addCookie(refreshCookie.create(tokens.refreshToken(), 14 * 24 * 60 * 60));

        response.setContentType("application/json;charset=UTF-8");
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("accessToken", tokens.accessToken());
        body.put("id", user.getId());
        body.put("email", user.getEmail());
        body.put("name", user.getName());
        body.put("role", user.getRole());
        if (tokens.orgType() != null) body.put("orgType", tokens.orgType());
        if (user.getCompanyName() != null) body.put("companyName", user.getCompanyName());
        if (user.getDepartment() != null) body.put("department", user.getDepartment());
        new ObjectMapper().writeValue(response.getWriter(), body);
    }

    @Override
    protected void unsuccessfulAuthentication(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException failed) throws IOException, ServletException {

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        new ObjectMapper().writeValue(response.getWriter(), Map.of(
                "error", "login failed",
                "message", "ID or password is invalid."
        ));
    }

    @Override
    public Authentication attemptAuthentication(
            HttpServletRequest request,
            HttpServletResponse response) throws AuthenticationException {

        try {
            UserDto.LoginReq dto = new ObjectMapper().readValue(
                    request.getInputStream(),
                    UserDto.LoginReq.class);

            UsernamePasswordAuthenticationToken token =
                    new UsernamePasswordAuthenticationToken(
                            dto.username(),
                            dto.password(),
                            null);

            return authenticationManager.authenticate(token);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
