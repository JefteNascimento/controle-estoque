package com.jefte.controleestoque.repository;


import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.jefte.controleestoque.entity.Produto;

public interface ProdutoRepository extends JpaRepository<Produto, Long>{

	boolean existsByNomeAndIdNot(String nome, Long id);
	
	List<Produto> findAllByOrderByNomeAsc();

	Page<Produto> findByNomeContainingIgnoreCase(String produtoNome, Pageable pageable);

	Page<Produto> findByCategoriaContainingIgnoreCase(String categoria, Pageable pageable);

	

}
