package com.ecofleet.service;

import com.ecofleet.dto.AuthDTO;
import com.ecofleet.exception.ValidacaoException;
import com.ecofleet.model.Usuario;
import com.ecofleet.repository.UsuarioRepository;
import com.ecofleet.security.TokenService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, TokenService tokenService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    @Transactional(readOnly = true)
    public AuthDTO.LoginResponse autenticar(AuthDTO.LoginRequest request) {
        Usuario usuario = usuarioRepository.findByEmail(request.email().toLowerCase().trim())
                .orElseThrow(() -> new ValidacaoException("Credenciais inválidas: e-mail ou senha incorretos."));

        if (!passwordEncoder.matches(request.senha(), usuario.getSenha())) {
            throw new ValidacaoException("Credenciais inválidas: e-mail ou senha incorretos.");
        }

        String token = tokenService.gerarToken(usuario);
        return new AuthDTO.LoginResponse(
                token,
                "Bearer",
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getPerfil()
        );
    }

    @Transactional
    public AuthDTO.LoginResponse cadastrar(AuthDTO.CadastroRequest request) {
        String emailFormatado = request.email().toLowerCase().trim();
        if (usuarioRepository.existsByEmail(emailFormatado)) {
            throw new ValidacaoException("Já existe um usuário cadastrado com o e-mail: " + emailFormatado);
        }

        String perfil = (request.perfil() != null && !request.perfil().isBlank())
                ? request.perfil().toUpperCase()
                : "GESTOR";

        Usuario usuario = new Usuario(
                request.nome().trim(),
                emailFormatado,
                passwordEncoder.encode(request.senha()),
                perfil
        );

        Usuario salvo = usuarioRepository.save(usuario);
        String token = tokenService.gerarToken(salvo);

        return new AuthDTO.LoginResponse(
                token,
                "Bearer",
                salvo.getId(),
                salvo.getNome(),
                salvo.getEmail(),
                salvo.getPerfil()
        );
    }
}
