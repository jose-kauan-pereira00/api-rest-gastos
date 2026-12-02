package com.api.gastos.meusgastos.domain.dto.usuario;

import com.api.gastos.meusgastos.domain.model.Usuario;

public class LoginResponseDTO {

    private String token;
    private Usuario responseDTO;

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public Usuario getResponseDTO() {
        return responseDTO;
    }

    public void setResponseDTO(Usuario responseDTO) {
        this.responseDTO = responseDTO;
    }
}
