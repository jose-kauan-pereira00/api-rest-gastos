package com.api.gastos.meusgastos.security;

import com.api.gastos.meusgastos.common.ConversorData;
import com.api.gastos.meusgastos.domain.dto.usuario.LoginRequestDTO;
import com.api.gastos.meusgastos.domain.dto.usuario.LoginResponseDTO;
import com.api.gastos.meusgastos.domain.dto.usuario.UsuarioResponseDTO;
import com.api.gastos.meusgastos.domain.model.ErrorResposta;
import com.api.gastos.meusgastos.domain.model.Usuario;
import com.google.gson.Gson;
import io.jsonwebtoken.Jwt;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Date;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import tools.jackson.databind.ObjectMapper;

public class JwtAuthenticationFilter
    extends UsernamePasswordAuthenticationFilter
{

    private AuthenticationManager authenticationManager;
    private JwtUtil jwtUtil;

    @Autowired
    private ModelMapper mapper;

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
    public Authentication attemptAuthentication(
        HttpServletRequest request,
        HttpServletResponse response
    ) {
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

            Authentication authentication = authenticationManager.authenticate(
                authToken
            );

            return authentication;
        } catch (BadCredentialsException e) {
            throw new BadCredentialsException("User or Password Invalid");
        } catch (Exception e) {
            throw new InternalAuthenticationServiceException(e.getMessage());
        }
    }

    @Override
    protected void successfulAuthentication(
        HttpServletRequest request,
        HttpServletResponse response,
        FilterChain chain,
        Authentication authResult
    ) throws IOException {
        Usuario user = (Usuario) authResult.getPrincipal();
        String token = jwtUtil.generateToken(authResult);

        UsuarioResponseDTO usuarioResponseDTO = mapper.map(
            user,
            UsuarioResponseDTO.class
        );

        LoginResponseDTO loginResponseDTO = new LoginResponseDTO();

        loginResponseDTO.setToken("Bearer " + token);
        loginResponseDTO.setUsuario(usuarioResponseDTO);

        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json");
        response.getWriter().write(new Gson().toJson(loginResponseDTO));
    }

    @Override
    protected void unsuccessfulAuthentication(
        HttpServletRequest request,
        HttpServletResponse response,
        AuthenticationException err
    ) throws IOException, ServletException {
        String dataHora = ConversorData.converterDate(new Date());

        ErrorResposta erro = new ErrorResposta(
            dataHora,
            401,
            "Unauthorized",
            err.getMessage()
        );

        response.setStatus(401);

        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json");
        response.getWriter().write(new Gson().toJson(erro));
    }
}
