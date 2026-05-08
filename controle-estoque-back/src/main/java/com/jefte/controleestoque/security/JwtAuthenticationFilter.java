package com.jefte.controleestoque.security;
	import java.io.IOException;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.jefte.controleestoque.entity.Usuario;
import com.jefte.controleestoque.repository.UsuarioRepository;
import com.jefte.controleestoque.service.JwtService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

	@Component
	public class JwtAuthenticationFilter extends OncePerRequestFilter {

	    private final JwtService jwtService;
	    private final UsuarioRepository usuarioRepository;

	    public JwtAuthenticationFilter(JwtService jwtService, UsuarioRepository usuarioRepository) {
	        this.jwtService = jwtService;
	        this.usuarioRepository = usuarioRepository;
	    }

	    @Override
	    protected void doFilterInternal(HttpServletRequest request,
	                                    HttpServletResponse response,
	                                    FilterChain filterChain)
	            throws ServletException, IOException {

	        final String authHeader = request.getHeader("Authorization"); //pega o header authorization

	        if (authHeader == null || !authHeader.startsWith("Bearer ")) { //verifica se comeca com bearer
	            filterChain.doFilter(request, response);
	            return;
	        }

	        String token = authHeader.substring(7);   //remove o bearer 

	        String email = jwtService.extrairEmail(token); //remove o email do token

	        if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) { //valida o token

	            Usuario usuario = usuarioRepository.findByEmail(email).orElse(null); //busca o usuario no banco

	            if (usuario != null && jwtService.tokenValido(token)) { 

	            	List<GrantedAuthority> authorities = List.of(
	            	        new SimpleGrantedAuthority("ROLE_" + usuario.getPerfil().name())
	            	);

	            	UsernamePasswordAuthenticationToken authToken =
	            	        new UsernamePasswordAuthenticationToken(
	            	                usuario,
	            	                null,
	            	                authorities
	            	        );

	                authToken.setDetails(
	                        new WebAuthenticationDetailsSource().buildDetails(request)
	                );

	                SecurityContextHolder.getContext().setAuthentication(authToken);
	            }
	        }

	        filterChain.doFilter(request, response);
	    }
	}


