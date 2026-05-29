package com.jefte.controleestoque.controller;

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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.jefte.controleestoque.DTO.ProdutoRequestDTO;
import com.jefte.controleestoque.DTO.ProdutoResponseDTO;
import com.jefte.controleestoque.service.ProdutoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/produtos")
public class ProdutoController {
	
	
	private final ProdutoService produtoService;	
	
	
	public ProdutoController(ProdutoService produtoService) {
		
		this.produtoService = produtoService;
	}	
	
	@PreAuthorize("hasRole('ADMIN')")
	@PostMapping
	public ResponseEntity<ProdutoResponseDTO> cadastrar (@RequestBody @Valid ProdutoRequestDTO dto) {
		
	 ProdutoResponseDTO resposta = produtoService.cadastrar(dto);
	 return ResponseEntity.status(HttpStatus.CREATED).body(resposta);
		
	}
	
	@PreAuthorize("hasRole('ADMIN')")
	@PutMapping("/{id}")
	public ResponseEntity<ProdutoResponseDTO> editar (@RequestBody @Valid ProdutoRequestDTO dto, @PathVariable Long id) {
		
	 ProdutoResponseDTO resposta = produtoService.editar(dto,id);
	 return ResponseEntity.status(HttpStatus.CREATED).body(resposta);
		
	}
	
//	@GetMapping
//	public ResponseEntity<Page<ProdutoResponseDTO>> Buscar (@PageableDefault(size = 1, sort = "id", direction = Sort.Direction.ASC) 
//	Pageable pageable, @RequestParam(required = false) Long id){
//		
//	 Page<ProdutoResponseDTO> resultado = produtoService.buscarTodos(id, pageable);
//	 return ResponseEntity.ok(resultado);
//	}
	
	@GetMapping("/{id}")
	public ResponseEntity<ProdutoResponseDTO> buscarPorId(@PathVariable Long id){
		
		ProdutoResponseDTO resultado = produtoService.buscarPorId(id);
		return ResponseEntity.ok(resultado);
	}
	
	@GetMapping
	public ResponseEntity<Page<ProdutoResponseDTO>> buscar(  
			
			@RequestParam(required = false) String produtoNome,
			
			@RequestParam(required = false) String categoria,  
			
			@PageableDefault(
	                size = 10,
	                sort = "nome",
	                direction = Sort.Direction.ASC
	        ) Pageable pageable){
		
		Page<ProdutoResponseDTO> resultado = produtoService.buscar(produtoNome,categoria,pageable);
		return ResponseEntity.ok(resultado);
	}
	
	@PreAuthorize("hasRole('ADMIN')")
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deletar(@PathVariable Long id){
		
		produtoService.deletar(id);
		return ResponseEntity.noContent().build();
	}

}
