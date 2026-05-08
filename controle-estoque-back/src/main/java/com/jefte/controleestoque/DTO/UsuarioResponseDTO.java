package com.jefte.controleestoque.DTO;

import com.jefte.controleestoque.enums.Perfil;

public class UsuarioResponseDTO {
	
    private Long id;
    
	private String nome;
	
	private String email;	
	
	private Perfil perfil;
	

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}	

	public Perfil getPerfil() {
		return perfil;
	}

	public void setPerfil(Perfil perfil) {
		this.perfil = perfil;
	}
	

}
