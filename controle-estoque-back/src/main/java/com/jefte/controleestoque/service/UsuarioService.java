package com.jefte.controleestoque.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.jefte.controleestoque.DTO.UsuarioRequestDTO;
import com.jefte.controleestoque.DTO.UsuarioResponseDTO;
import com.jefte.controleestoque.entity.Usuario;
import com.jefte.controleestoque.exception.RecursoNaoEncontradoException;
import com.jefte.controleestoque.exception.RegraDeNegocioException;
import com.jefte.controleestoque.repository.UsuarioRepository;

import jakarta.transaction.Transactional;

@Service
public class UsuarioService {
	
	private final UsuarioRepository usuarioRepository;	
	private final PasswordEncoder passwordEncoder;
	

	public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
		
		this.usuarioRepository = usuarioRepository;
		this.passwordEncoder = passwordEncoder;
	}


	public UsuarioResponseDTO cadastrar(UsuarioRequestDTO dto) {
		
		 if (usuarioRepository.findByEmail(dto.getEmail()).isPresent()) {
	            throw new RegraDeNegocioException("Já existe usuário com esse email.");
	     }
		
		Usuario usuario = new Usuario();		
		
		usuario.setNome(dto.getNome());
		usuario.setEmail(dto.getEmail());
		usuario.setPerfil(dto.getPerfil());
		usuario.setSenha(passwordEncoder.encode(dto.getSenha()));
		
		Usuario usuarioSalvo = usuarioRepository.save(usuario);		
		
		return converterParaResponseDTO(usuarioSalvo);
	}
	
	public UsuarioResponseDTO converterParaResponseDTO(Usuario usuario) {
		
		UsuarioResponseDTO resposta = new UsuarioResponseDTO();
		
		resposta.setId(usuario.getId());
		resposta.setNome(usuario.getNome());
		resposta.setEmail(usuario.getEmail());
		resposta.setPerfil(usuario.getPerfil());
		
		return resposta;
	}

	@Transactional
	public UsuarioResponseDTO editar(UsuarioRequestDTO dto,Long id) {
		
		Usuario usuario = usuarioRepository.findById(id)
				.orElseThrow(() -> new RecursoNaoEncontradoException("Usuario nao encontrado!"));
		
		usuario.setNome(dto.getNome());
		usuario.setEmail(dto.getEmail());
		usuario.setPerfil(dto.getPerfil());
		
		if(dto.getSenha() != null && !dto.getSenha().isBlank()) {
			
		usuario.setSenha(passwordEncoder.encode(dto.getSenha()));	
		}
		
		return converterParaResponseDTO(usuario);
		
	}


	public Page<UsuarioResponseDTO> buscar(Pageable pageable) {
		
		Page<Usuario> listarUsuarios = usuarioRepository.findAll(pageable);
		
		return listarUsuarios.map(this::converterParaResponseDTO);
	}


	public void excluir(Long id) {
		
		Usuario usuario = usuarioRepository.findById(id)
				.orElseThrow(() -> new RecursoNaoEncontradoException("Usuario não encontrado!"));
		
		usuarioRepository.delete(usuario);
		
	}

}
