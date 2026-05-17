package com.jefte.controleestoque.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.jefte.controleestoque.DTO.EditarMovimentacaoDTO;
import com.jefte.controleestoque.DTO.MovimentacaoRequestDTO;
import com.jefte.controleestoque.DTO.MovimentacaoResponseDTO;
import com.jefte.controleestoque.entity.Movimentacao;
import com.jefte.controleestoque.entity.Produto;
import com.jefte.controleestoque.entity.Usuario;
import com.jefte.controleestoque.enums.TipoMovimentacao;
import com.jefte.controleestoque.exception.RecursoNaoEncontradoException;
import com.jefte.controleestoque.exception.RegraDeNegocioException;
import com.jefte.controleestoque.repository.MovimentacaoRepository;
import com.jefte.controleestoque.repository.ProdutoRepository;
import com.jefte.controleestoque.repository.UsuarioRepository;

import jakarta.transaction.Transactional;

@Service
public class MovimentacaoService {
	
	private final MovimentacaoRepository movimentacaoRepository;
	
	private final ProdutoRepository produtoRepository;	
	
	private final UsuarioRepository usuarioRepository;

	public MovimentacaoService(MovimentacaoRepository movimentacaoRepository
			,ProdutoRepository produtoRepository, UsuarioRepository usuarioRepository) {
	    this.movimentacaoRepository = movimentacaoRepository;
	    this.produtoRepository = produtoRepository;
	    this.usuarioRepository = usuarioRepository;
	}
	

	@Transactional
	public MovimentacaoResponseDTO novaMovimentacao(MovimentacaoRequestDTO dto) {
		
		Produto produto = produtoRepository.findById(dto.getProdutoId())
				.orElseThrow(() -> new RecursoNaoEncontradoException("Produto não encontrado."));
		
		Usuario usuarioLogado = getUsuarioLogado();
//		
//		Usuario usuario = usuarioRepository.findById(dto.getUsuarioId())
//				.orElseThrow(()-> new RuntimeException("Usuario não encontrado"));

		System.out.println("Usuario logado: "+ usuarioLogado);
		
		Movimentacao movimentacao = new Movimentacao();
		
		movimentacao.setProduto(produto);
		movimentacao.setObservacao(dto.getObservacao());		
		movimentacao.setTipo(dto.getTipoMovimentacao());
		movimentacao.setQuantidade(dto.getQuantidade());        
		movimentacao.setUsuario(usuarioLogado);
		
		if(dto.getTipoMovimentacao() == movimentacao.getTipoMovimentacao().ENTRADA) {
			
			produto.setQuantidade(produto.getQuantidade() + dto.getQuantidade());
		}
		else {
		    if(produto.getQuantidade() < dto.getQuantidade()) {
		    	 throw new RegraDeNegocioException("Estoque insuficiente.");
		    }
			produto.setQuantidade(produto.getQuantidade() - dto.getQuantidade());
		}
		
		produtoRepository.save(produto);
		Movimentacao resposta = movimentacaoRepository.save(movimentacao);
		
		return converterParaDTO(resposta);		
	}
	
	public MovimentacaoResponseDTO converterParaDTO(Movimentacao movimentacao) {
		
		MovimentacaoResponseDTO resposta = new MovimentacaoResponseDTO();
		
		resposta.setId(movimentacao.getId());
		resposta.setObservacao(movimentacao.getObservacao());
		resposta.setQuantidade(movimentacao.getQuantidade());
		resposta.setTipoMovimentacao(movimentacao.getTipo());
		resposta.setDataMovimentacao(movimentacao.getDataMovimentacao());
		resposta.setNomeProduto(movimentacao.getProduto().getNome());
		resposta.setProdutoId(movimentacao.getProduto().getId());
		resposta.setQuantidadeAtual(movimentacao.getProduto().getQuantidade());
		
		  if (movimentacao.getUsuario() != null) {
			    resposta.setUsuarioId(movimentacao.getUsuario().getId());
				resposta.setNomeUsuario(movimentacao.getUsuario().getNome());
		    } else {
		    	 resposta.setUsuarioId(null);
				 resposta.setNomeUsuario("Usuario não informado");
		    }
		
		
		
		return resposta;
	}

	public MovimentacaoResponseDTO buscarPorId(Long id) {
		
		Movimentacao movimentacao = movimentacaoRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Movimentação nao encontrada."));	
		
		return converterParaDTO(movimentacao);
	}
	
	public Page<MovimentacaoResponseDTO> buscarMovimentacao(String produtoNome, TipoMovimentacao tipoMovimentacao ,Pageable pageable) {

	    if (produtoNome != null && !produtoNome.isBlank()) {
	        return movimentacaoRepository
	                .findByProduto_NomeContainingIgnoreCase(produtoNome, pageable)
	                .map(this::converterParaDTO);
	    }
	    
	    if (tipoMovimentacao != null) {
	    	
	    	Page<Movimentacao> movimentacao = movimentacaoRepository.findByTipoMovimentacao(tipoMovimentacao, pageable);
			return movimentacao
					.map(this::converterParaDTO);
	    	
	    }

	    return movimentacaoRepository.findAll(pageable)
	            .map(this::converterParaDTO);
	}
	
	public Page<MovimentacaoResponseDTO> buscarPorTipoMovimentacao(TipoMovimentacao tipoMovimentacao, Pageable pageable) {
		
		Page<Movimentacao> movimentacao = movimentacaoRepository.findByTipoMovimentacao(tipoMovimentacao, pageable);
		return movimentacao
				.map(this::converterParaDTO);
	}


	public Page<MovimentacaoResponseDTO> buscarPorProdutoandMovimentacao(TipoMovimentacao tipoMovimentacao, Long produtoId) {
		
		Page<Movimentacao> listar = movimentacaoRepository.findByTipoMovimentacaoAndProdutoId(tipoMovimentacao,produtoId); 
		
		return listar.map(this::converterParaDTO);
	}


	@Transactional
	public MovimentacaoResponseDTO editarMovimentacao(Long id,EditarMovimentacaoDTO dto) {
		
		Movimentacao movimentacao = movimentacaoRepository.findById(id)
				.orElseThrow(()-> new RecursoNaoEncontradoException("Movimentacao nao encontrada"));
		
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

		String dataFormatada = LocalDateTime.now().format(formatter);
		
		movimentacao.setObservacao(dto.getObservacao()+" - EDITADO - "+dataFormatada);		
		
		return converterParaDTO(movimentacao);
	}
	
	private Usuario getUsuarioLogado() {
	    Object principal = SecurityContextHolder
	            .getContext()
	            .getAuthentication()
	            .getPrincipal();

	    if (principal instanceof Usuario usuario) {
	        return usuario;
	    }

	    throw new RegraDeNegocioException("Usuário não autenticado.");
	}
	
//	private Usuario getUsuarioLogado() {
//	    return (Usuario) SecurityContextHolder //um "lugar global" onde o Spring guarda informações de segurança.
//	            .getContext() //Pega o contexto de segurança atual. usuário logado, permissões, autenticação	           
//	            .getAuthentication() //Pega o objeto de autenticação. quem é o usuário,se está autenticado,roles (ADMIN, USER, etc)
//	            .getPrincipal(); //Retorna o usuário autenticado  
//	    
//	}
	
	

}
