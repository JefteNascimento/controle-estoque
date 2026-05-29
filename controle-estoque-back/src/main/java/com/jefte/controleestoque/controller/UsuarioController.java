package com.jefte.controleestoque.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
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

	@PreAuthorize("hasRole('ADMIN')") // aqui eu estou limitando o acesso, permitindo somente admin
	@PostMapping
	public ResponseEntity<UsuarioResponseDTO> cadastrar (@RequestBody @Valid UsuarioRequestDTO dto){
	//criando uma classe publica que possui um retorno do tipo responseEntity. o response entity e uma classe do java que permite
    // montar e controlar uma resposta http completa, com status,headers e body
		UsuarioResponseDTO resultado = usuarioService.cadastrar(dto);		
		return ResponseEntity.status(HttpStatus.CREATED).body(resultado);
	}
	
	@PreAuthorize("hasRole('ADMIN')")
	@PutMapping("/{id}")
	public ResponseEntity<UsuarioResponseDTO> editar(@RequestBody @Valid UsuarioRequestDTO dto, @PathVariable Long id){
		
		UsuarioResponseDTO resultado = usuarioService.editar(dto,id);
		return ResponseEntity.status(HttpStatus.CREATED).body(resultado);
	}
	
	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping
	public ResponseEntity<Page<UsuarioResponseDTO>> buscar(@PageableDefault(
            size = 10,
            sort = "perfil",
            direction = Sort.Direction.ASC
    ) Pageable pageable){
		
		Page<UsuarioResponseDTO> resultado = usuarioService.buscar(pageable);
		return ResponseEntity.ok(resultado);
		
	}
	
	@PreAuthorize("hasRole('ADMIN')")
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> excluir(@PathVariable Long id){
		
		usuarioService.excluir(id);
		return ResponseEntity.noContent().build();
		
	}

}
