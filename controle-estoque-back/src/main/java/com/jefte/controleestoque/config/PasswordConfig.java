package com.jefte.controleestoque.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration                 //Diz que essa classe é de configuração do Spring.
public class PasswordConfig {
	
	  @Bean                    //Crie esse objeto e deixe disponível para eu injetar em outras classes.
	    public PasswordEncoder passwordEncoder() {
	        return new BCryptPasswordEncoder();
	    }

}
