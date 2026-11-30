package com.api.gastos.meusgastos.security;

import org.springframework.stereotype.Component;

@Component
public class JwtUtil {

    private String jwtSecret;
    private Long jwtExpirationMilliseg;
    
}
