package com.jefte.controleestoque.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jefte.controleestoque.entity.Movimentacao;
import com.jefte.controleestoque.entity.Produto;
import com.jefte.controleestoque.enums.TipoMovimentacao;

public interface MovimentacaoRepository  extends JpaRepository<Movimentacao, Long>{

	List<Movimentacao> findByTipoMovimentacao(TipoMovimentacao tipoMovimentacao);

	List<Movimentacao> findByTipoMovimentacaoAndProdutoId(TipoMovimentacao tipoMovimentacao, Long produtoId);

	//List<Movimentacao> findByIdOrProdutoNome(Long id, String nome);

	List<Movimentacao> findByProdutoNomeContainingIgnoreCase(String produtoNome);

	

}
