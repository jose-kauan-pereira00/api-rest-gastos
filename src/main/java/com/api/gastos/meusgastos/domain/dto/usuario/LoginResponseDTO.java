package com.api.gastos.meusgastos.domain.dto.usuario;

public class LoginResponseDTO {

    private String token;
    private UsuarioResponseDTO responseDTO;

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public UsuarioResponseDTO getResponseDTO() {
        return responseDTO;
    }

    public void setResponseDTO(UsuarioResponseDTO responseDTO) {
        this.responseDTO = responseDTO;
    }
}
