package com.api.gastos.meusgastos.security;

import com.api.gastos.meusgastos.domain.model.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.security.Key;
import java.util.Date;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component
public class JwtUtil {

    @Value("${auth.jwt.secret}")
    private String jwtSecret;

    @Value("${auth.jwt-expiration-milliseg}")
    private Long jwtExpirationMilliseg;

    public String generateToken(Authentication auth) {
        // Vai pegar a data e vai somar mais os milisegundos
        Date dataExpiracao = new Date(
            new Date(0).getTime() + jwtExpirationMilliseg
        );

        Usuario user = (Usuario) auth.getPrincipal();

        try {
            Key secret = Keys.hmacShaKeyFor(jwtSecret.getBytes("UTF-8"));

            return Jwts.builder()
                .subject(user.getUsername())
                .issuedAt(new Date())
                .expiration(dataExpiracao)
                .signWith(secret)
                .compact();
        } catch (Exception e) {
            System.out.println(e.getMessage());
            return e.getMessage();
        }
    }

    public String getUserName(String token) {
        Claims claims = getClaims(token);

        if (claims == null) {
            return "Have Not Claims";
        }

        return claims.getSubject();
    }

    private Claims getClaims(String token) {
        try {
            Key secret = Keys.hmacShaKeyFor(jwtSecret.getBytes("UTF-8"));

            Claims claims = Jwts.parser()
                .setSigningKey(secret)
                .build()
                .parseClaimsJws(token)
                .getBody();

            return claims;
        } catch (Exception e) {
            System.out.println(e.getMessage());

            return null;
        }
    }

    public boolean isValidToken(String token) {
        Claims claims = getClaims(token);

        if (claims == null) {
            return false;
        }

        String email = claims.getSubject();
        Date dataExpiration = claims.getExpiration();

        Date current = new Date(System.currentTimeMillis());

        if (email != null && current.before(dataExpiration)) {
            return true;
        }

        return false;
    }
}
