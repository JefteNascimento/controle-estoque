package com.jefte.controleestoque.DTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class LoginRequestDTO {	

	    @NotBlank(message = "O email é obrigatório.")
	    @Email(message = "Email inválido.")
	    private String email;

	    @NotBlank(message = "A senha é obrigatória.")
	    @Size(min = 6, max = 6, message = "A senha deve ter exatamente 6 caracteres.")
	    private String senha;

	    public String getEmail() {
	        return email;
	    }

	    public void setEmail(String email) {
	        this.email = email;
	    }
	    
	    public String getSenha() {
	        return senha;
	    }

	    public void setSenha(String senha) {
	        this.senha = senha;
	    }
	

}
