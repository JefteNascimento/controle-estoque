package com.jefte.controleestoque.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.jefte.controleestoque.DTO.LoginRequestDTO;
import com.jefte.controleestoque.DTO.LoginResponseDTO;
import com.jefte.controleestoque.entity.Usuario;
import com.jefte.controleestoque.exception.RegraDeNegocioException;
import com.jefte.controleestoque.repository.UsuarioRepository;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public LoginResponseDTO login(LoginRequestDTO dto) {

        Usuario usuario = usuarioRepository.findByEmail(dto.getEmail())
                .orElseThrow(() -> new RegraDeNegocioException("Email ou senha inválidos."));

        boolean senhaCorreta = passwordEncoder.matches(dto.getSenha(), usuario.getSenha()); //comparando as senhas
        //O matches() pega a senha digitada, aplica o BCrypt com o mesmo padrão do hash salvo e verifica se os dois correspondem.
        if (!senhaCorreta) {
            throw new RegraDeNegocioException("Email ou senha inválidos.");
        }

        String token = jwtService.gerarToken(usuario);

        LoginResponseDTO resposta = new LoginResponseDTO();
        resposta.setToken(token);
        resposta.setNome(usuario.getNome());
        resposta.setEmail(usuario.getEmail());
        resposta.setPerfil(usuario.getPerfil());

        return resposta;
    }
    
}
