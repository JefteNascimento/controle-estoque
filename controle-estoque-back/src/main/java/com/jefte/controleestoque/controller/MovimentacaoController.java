package com.jefte.controleestoque.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.jefte.controleestoque.DTO.EditarMovimentacaoDTO;
import com.jefte.controleestoque.DTO.MovimentacaoRequestDTO;
import com.jefte.controleestoque.DTO.MovimentacaoResponseDTO;
import com.jefte.controleestoque.enums.TipoMovimentacao;
import com.jefte.controleestoque.service.MovimentacaoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/movimentacao")
public class MovimentacaoController {
	
	private final MovimentacaoService movimentacaoService;	
	
	
	public MovimentacaoController( MovimentacaoService movimentacaoService) {
		
		this.movimentacaoService = movimentacaoService;
	}	
	
	
	@PostMapping
	public ResponseEntity<MovimentacaoResponseDTO> novaMovimentacao(@RequestBody @Valid MovimentacaoRequestDTO dto){
		
		MovimentacaoResponseDTO resposta = movimentacaoService.novaMovimentacao(dto);
		return ResponseEntity.status(HttpStatus.CREATED).body(resposta);
	}
	
	@PutMapping("/{id}")
	public ResponseEntity<MovimentacaoResponseDTO> editarMovimentacao(@Valid @PathVariable Long id, @RequestBody EditarMovimentacaoDTO dto){
		
		MovimentacaoResponseDTO resultado = movimentacaoService.editarMovimentacao(id,dto);
		return ResponseEntity.ok(resultado);
		
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<MovimentacaoResponseDTO> buscarPorId(@PathVariable Long id){
		
		MovimentacaoResponseDTO resposta = movimentacaoService.buscarPorId(id);
		return ResponseEntity.ok(resposta);
		
	}
	
	@GetMapping
	public ResponseEntity<Page<MovimentacaoResponseDTO>> buscarMovimentacao(	       

	        @RequestParam(required = false) String produtoNome,

	        @RequestParam(required = false) TipoMovimentacao tipoMovimentacao,
	        
	        @PageableDefault(
	                size = 10,
	                sort = "dataMovimentacao",
	                direction = Sort.Direction.DESC
	        ) Pageable pageable) {

	    Page<MovimentacaoResponseDTO> resposta =
	            movimentacaoService.buscarMovimentacao(produtoNome, tipoMovimentacao, pageable);

	    return ResponseEntity.ok(resposta);
	}
	
//	@GetMapping("/tipo/{tipoMovimentacao}")
//	public ResponseEntity<Page<MovimentacaoResponseDTO>> buscarPorMovimentacao(
//			
//			@PathVariable TipoMovimentacao tipoMovimentacao,
//			
//			 @PageableDefault(
//		                size = 10,
//		                sort = "dataMovimentacao",
//		                direction = Sort.Direction.DESC
//		        ) Pageable pageable
//			){
//		
//		Page<MovimentacaoResponseDTO> resultado = movimentacaoService.buscarPorTipoMovimentacao(tipoMovimentacao, pageable);
//		return ResponseEntity.ok(resultado);
//	}
//	
	@GetMapping("/tipo/{tipoMovimentacao}/{produtoId}")
	public ResponseEntity<Page<MovimentacaoResponseDTO>> buscarPorProdutoAndMovimentacao(@PathVariable TipoMovimentacao tipoMovimentacao, @PathVariable Long produtoId )
	{
		
		Page<MovimentacaoResponseDTO> resultado = movimentacaoService.buscarPorProdutoandMovimentacao(tipoMovimentacao,produtoId);
		return ResponseEntity.ok(resultado);
	}

}
