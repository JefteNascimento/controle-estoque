package com.jefte.controleestoque.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jefte.controleestoque.DTO.UsuarioRequestDTO;
import com.jefte.controleestoque.DTO.UsuarioResponseDTO;
import com.jefte.controleestoque.service.UsuarioService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {
	
	public final UsuarioService usuarioService;	
	
	public UsuarioController(UsuarioService usuarioService) {
		
		this.usuarioService = usuarioService;
	}

	@PreAuthorize("hasRole('ADMIN')")
	@PostMapping
	public ResponseEntity<UsuarioResponseDTO> cadastrar(@RequestBody @Valid UsuarioRequestDTO dto){
		
		UsuarioResponseDTO resultado = usuarioService.cadastrar(dto);
		return ResponseEntity.status(HttpStatus.CREATED).body(resultado);
	}
	
	@PreAuthorize("hasRole('ADMIN')")
	@PutMapping("/{id}")
	public ResponseEntity<UsuarioResponseDTO> EditarUsuario(@RequestBody @Valid UsuarioRequestDTO dto, @PathVariable Long id){
		
		UsuarioResponseDTO resultado = usuarioService.editarUsuario(dto,id);
		return ResponseEntity.status(HttpStatus.CREATED).body(resultado);
	}
	
	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping
	public ResponseEntity<List<UsuarioResponseDTO>> listar(){
		
		List<UsuarioResponseDTO> resultado = usuarioService.listar();
		return ResponseEntity.ok(resultado);
		
	}
	
	@PreAuthorize("hasRole('ADMIN')")
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> excluir(@PathVariable Long id){
		
		usuarioService.excluir(id);
		return ResponseEntity.noContent().build();
		
	}

}
