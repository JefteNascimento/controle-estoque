package com.jefte.controleestoque.service;


import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.jefte.controleestoque.DTO.ProdutoRequestDTO;
import com.jefte.controleestoque.DTO.ProdutoResponseDTO;
import com.jefte.controleestoque.entity.Produto;
import com.jefte.controleestoque.exception.RecursoNaoEncontradoException;
import com.jefte.controleestoque.exception.RegraDeNegocioException;
import com.jefte.controleestoque.repository.ProdutoRepository;

import jakarta.transaction.Transactional;
import jakarta.validation.Valid;

@Service
public class ProdutoService {
	
	private final ProdutoRepository produtoRepository;

	public ProdutoService(ProdutoRepository produtoRepository) {
	    this.produtoRepository = produtoRepository;
	}

	
	public ProdutoResponseDTO cadastrar(ProdutoRequestDTO dto) {
		
		Produto produto = new Produto();
		produto.setNome(dto.getNome());
		produto.setDescricao(dto.getDescricao());
		produto.setCategoria(dto.getCategoria());
		produto.setPreco(dto.getPreco());
		produto.setQuantidade(dto.getQuantidade());
		
		Produto produtoSalvo = produtoRepository.save(produto);
		return converterParaResponseDTO(produtoSalvo);
		
	}

	public Page<ProdutoResponseDTO> buscarTodos(Long id, Pageable pageable) {
		
		if(id != null) {
			
			Produto produto = produtoRepository.findById(id).orElseThrow(() -> new RuntimeException("Produto não encontrado!"));
			
			ProdutoResponseDTO dto = converterParaResponseDTO(produto);
			
			return new PageImpl<>(List.of(dto), pageable, 1);
		}
		
	    return produtoRepository.findAll(pageable)
	            .map(this::converterParaResponseDTO);
	}


	public ProdutoResponseDTO buscarPorId(Long id) {
	    
		Produto resultado = produtoRepository.findById(id) 
				.orElseThrow(() -> new RecursoNaoEncontradoException("Produto não encontrado."));

		return converterParaResponseDTO(resultado);
		
	}
	
    public ProdutoResponseDTO converterParaResponseDTO (Produto produto) {
		
		ProdutoResponseDTO resposta = new ProdutoResponseDTO();
		resposta.setId(produto.getId());
		resposta.setNome(produto.getNome());
		resposta.setDescricao(produto.getDescricao());
		resposta.setCategoria(produto.getCategoria());
		resposta.setPreco(produto.getPreco());
		resposta.setQuantidade(produto.getQuantidade());
		resposta.setDataCadastro(produto.getDataCadastro());
		return resposta;
		
	}


	public void deletar(Long id) {
		
		Produto produto = produtoRepository.findById(id)
				.orElseThrow(() -> new RecursoNaoEncontradoException("Produto não encontrado."));
		
		produtoRepository.delete(produto);
		
	}


	@Transactional
	public ProdutoResponseDTO editar(@Valid ProdutoRequestDTO dto,Long id) {
		
		Produto produto = produtoRepository.findById(id)
				.orElseThrow(() -> new RecursoNaoEncontradoException("Produto nao encontrado"));
		
		if (dto.getPreco() == null || dto.getPreco().compareTo(BigDecimal.ZERO) <= 0) {
		    throw new RegraDeNegocioException("Preço inválido");
		}
		
		 if (produtoRepository.existsByNomeAndIdNot(dto.getNome(), id)) {
		        throw new RegraDeNegocioException("Já existe produto com esse nome");
		}

		
		produto.setNome(dto.getNome());
		produto.setDescricao(dto.getDescricao());
		produto.setPreco(dto.getPreco());
		produto.setCategoria(dto.getCategoria());
		
		return converterParaResponseDTO(produto);
	}


	public Page<ProdutoResponseDTO> buscar(String produtoNome, String categoria,Pageable pageable) {
		
		if(produtoNome != null && !produtoNome.isBlank()) {
			
			Page<Produto> produtos = produtoRepository.findByNomeContainingIgnoreCase(produtoNome,pageable);
			return produtos.map(this::converterParaResponseDTO);
		}
		
		if( categoria != null && !categoria.isBlank()) {
			
			Page<Produto> produtos = produtoRepository.findByCategoriaContainingIgnoreCase(categoria,pageable);
			return produtos.map(this::converterParaResponseDTO);
		}
		
		Page<Produto> listar = produtoRepository.findAll(pageable);
		
		return listar.map(this::converterParaResponseDTO);
	}

}
