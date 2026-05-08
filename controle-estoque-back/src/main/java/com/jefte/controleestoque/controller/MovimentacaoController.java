package com.jefte.controleestoque.controller;

import java.util.List;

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
	public ResponseEntity<MovimentacaoResponseDTO> salvar(@RequestBody @Valid MovimentacaoRequestDTO dto){
		
		MovimentacaoResponseDTO resposta = movimentacaoService.salvar(dto);
		return ResponseEntity.status(HttpStatus.CREATED).body(resposta);
	}
	
	@PutMapping("/{id}")
	public ResponseEntity<MovimentacaoResponseDTO> editar(@Valid @PathVariable Long id, @RequestBody EditarMovimentacaoDTO dto){
		
		MovimentacaoResponseDTO resultado = movimentacaoService.editar(id,dto);
		return ResponseEntity.ok(resultado);
		
	}
	
//	@GetMapping
//	public ResponseEntity<List<MovimentacaoResponseDTO>> buscar(){
//		
//		List<MovimentacaoResponseDTO> resposta = movimentacaoService.buscar();
//		return ResponseEntity.ok(resposta);
//		
//	}
	
	@GetMapping
	public ResponseEntity<List<MovimentacaoResponseDTO>> buscar(
	        @RequestParam(required = false) Long id,
	        @RequestParam(required = false) String produtoNome) {

	    List<MovimentacaoResponseDTO> resposta =
	            movimentacaoService.buscar(id, produtoNome);

	    return ResponseEntity.ok(resposta);
	}
	
	@GetMapping("/tipo/{tipoMovimentacao}")
	public ResponseEntity<List<MovimentacaoResponseDTO>> buscarPorMovimentacao(@PathVariable TipoMovimentacao tipoMovimentacao){
		
		List<MovimentacaoResponseDTO> resultado = movimentacaoService.buscarPorTipoMovimentacao(tipoMovimentacao);
		return ResponseEntity.ok(resultado);
	}
	
	@GetMapping("/tipo/{tipoMovimentacao}/{produtoId}")
	public ResponseEntity<List<MovimentacaoResponseDTO>> buscarPorProdutoAndMovimentacao(@PathVariable TipoMovimentacao tipoMovimentacao, @PathVariable Long produtoId )
	{
		
		List<MovimentacaoResponseDTO> resultado = movimentacaoService.buscarPorProdutoandMovimentacao(tipoMovimentacao,produtoId);
		return ResponseEntity.ok(resultado);
	}

}
