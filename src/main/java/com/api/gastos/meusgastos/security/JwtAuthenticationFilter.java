package com.api.gastos.meusgastos.security;

import com.api.gastos.meusgastos.domain.dto.usuario.LoginRequestDTO;
import io.jsonwebtoken.Jwt;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import javax.naming.AuthenticationException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import tools.jackson.databind.ObjectMapper;

public class JwtAuthenticationFilter
    extends UsernamePasswordAuthenticationFilter
{

    private AuthenticationManager authenticationManager;
    private JwtUtil jwtUtil;

    public JwtAuthenticationFilter(
        AuthenticationManager authenticationManager,
        JwtUtil jwtUtil
    ) {
        super();
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;

        setFilterProcessesUrl("/api/auth");
    }

    @Override
    public Authentication attempAuthentication(
        HttpServletRequest request,
        HttpServletResponse response
    ) throws AuthenticationException {
        try {
            LoginRequestDTO login = new ObjectMapper().readValue(
                request.getInputStream(),
                LoginRequestDTO.class
            );

            UsernamePasswordAuthenticationToken authToken =
                new UsernamePasswordAuthenticationToken(
                    login.getEmail(),
                    login.getSenha()
                );

                Authentication authentication = 
        } catch (Exception e) {
            // TODO: handle exception
        }
    }
}
