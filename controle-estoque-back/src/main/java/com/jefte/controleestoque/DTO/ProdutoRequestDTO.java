package com.jefte.controleestoque.DTO;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class ProdutoRequestDTO {	
	
	@NotBlank(message = "O nome é obrigatório.")
	private String nome;	
	
	@NotBlank(message = "A descrição é obrigatoria")
	private String descricao;	
	
	@NotBlank(message = "A categoria é obrigatória")
	private String categoria;	
	
	@NotNull(message = "O preço é obrigatório")
	@DecimalMin(value = "0.0", inclusive = false, message = "O preço deve ser maior que zero.")
	private BigDecimal preco;	
	
	@NotNull(message = "A quantidade é obrigatória")
	@Min(value = 0, message = "A quantidade em estoque não pode ser negativa.")
	private int quantidade;

	
	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}

	public String getCategoria() {
		return categoria;
	}

	public void setCategoria(String categoria) {
		this.categoria = categoria;
	}

	public BigDecimal getPreco() {
		return preco;
	}

	public void setPreco(BigDecimal preco) {
		this.preco = preco;
	}

	public int getQuantidade() {
		return quantidade;
	}

	public void setQuantidade(int quantidade) {
		this.quantidade = quantidade;
	}
	
	

}
