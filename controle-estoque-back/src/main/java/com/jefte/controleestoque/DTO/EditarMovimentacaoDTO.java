package com.jefte.controleestoque.DTO;

import jakarta.validation.constraints.NotBlank;

public class EditarMovimentacaoDTO {
	
	@NotBlank(message = "Observacao nao informada!")
	private String observacao;

	public String getObservacao() {
		return observacao;
	}

	public void setObservacao(String observacao) {
		this.observacao = observacao;
	}
	
	

}
