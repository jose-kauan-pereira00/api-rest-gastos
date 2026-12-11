package com.api.gastos.meusgastos.domain.service;

import com.api.gastos.meusgastos.domain.dto.usuario.UsuarioRequestDTO;
import com.api.gastos.meusgastos.domain.dto.usuario.UsuarioResponseDTO;
import com.api.gastos.meusgastos.domain.excption.ResourceBadRequestException;
import com.api.gastos.meusgastos.domain.excption.ResourceNotFoundException;
import com.api.gastos.meusgastos.domain.model.Usuario;
import com.api.gastos.meusgastos.domain.repository.UsuarioRepository;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UsuarioService
    implements ICRUDService<UsuarioRequestDTO, UsuarioResponseDTO>
{

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ModelMapper mapper;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    public UsuarioService(
        UsuarioRepository usuarioRepository,
        ModelMapper mapper
    ) {
        this.usuarioRepository = usuarioRepository;
        this.mapper = mapper;
    }

    @Override
    public List<UsuarioResponseDTO> obterTodos() {
        List<Usuario> usuarios = usuarioRepository.findAll();

        List<UsuarioResponseDTO> usuarioResponseDTOs = new ArrayList<>();

        for (Usuario usu : usuarios) {
            UsuarioResponseDTO dto = mapper.map(usu, UsuarioResponseDTO.class);
            usuarioResponseDTOs.add(dto);
        }

        return usuarioResponseDTOs;
    }

    @Override
    public UsuarioResponseDTO obterPorId(Long id) {
        Optional<Usuario> usuario = usuarioRepository.findById(id);

        if (usuario.isEmpty()) {
            throw new ResourceNotFoundException(
                "User Not found in the Data Base :( " + id
            );
        }

        return mapper.map(usuario.get(), UsuarioResponseDTO.class);
    }

    public UsuarioResponseDTO obterPorEamil(String email) {
        Optional<Usuario> usuario = usuarioRepository.findByEmail(email);

        if (usuario.isEmpty()) {
            throw new ResourceNotFoundException(
                "User Not found in the Data Base :( " + email
            );
        }

        return mapper.map(usuario.get(), UsuarioResponseDTO.class);
    }

    @Override
    public UsuarioResponseDTO cadastrar(UsuarioRequestDTO dto) {
        if (!userValid(dto)) {
            throw new ResourceBadRequestException("Email or passowrd null :(");
        }

        Optional<Usuario> opt = usuarioRepository.findByEmail(dto.getEmail());

        if (opt.isPresent()) {
            throw new ResourceBadRequestException(
                "A user already exists in the database." + dto.getEmail()
            );
        }

        Usuario user = mapper.map(dto, Usuario.class);

        String senha = passwordEncoder.encode(user.getSenha());

        user.setSenha(senha);
        user.setId(null);
        user.setDataCadastro(new Date());
        user = usuarioRepository.save(user);

        return mapper.map(user, UsuarioResponseDTO.class);
    }

    @Override
    public UsuarioResponseDTO atualizar(Long id, UsuarioRequestDTO dto) {
        UsuarioResponseDTO userBanco = obterPorId(id);
        if (!userValid(dto)) {
            throw new ResourceBadRequestException("Email or passowrd null :(");
        }

        Usuario user = mapper.map(dto, Usuario.class);
        // TODO criptografar a senha

        String senha = passwordEncoder.encode(dto.getSenha());
        user.setSenha(senha);
        user.setId(id);
        user.setDataInativacao(userBanco.getDataInativacao());
        user.setDataCadastro(userBanco.getDataCadastro());
        user = usuarioRepository.save(user);

        return mapper.map(user, UsuarioResponseDTO.class);
    }

    @Override
    public void deletar(Long id) {
        Optional<Usuario> optUser = usuarioRepository.findById(id);

        if (optUser.isEmpty()) {
            throw new ResourceNotFoundException("User Not Found in data base");
        }

        Usuario user = optUser.get();
        user.setDataInativacao(new Date());
        usuarioRepository.save(user);
        // usuarioRepository.deleteById(id);
    }

    private boolean userValid(UsuarioRequestDTO dto) {
        return dto.getEmail() != null && dto.getSenha() != null;
    }
}
