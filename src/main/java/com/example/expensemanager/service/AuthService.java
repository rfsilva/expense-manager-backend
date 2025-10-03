package com.example.expensemanager.service;

import com.example.expensemanager.dto.AuthRequestDto;
import com.example.expensemanager.dto.AuthResponseDto;
import com.example.expensemanager.dto.RegisterRequestDto;
import com.example.expensemanager.dto.UserDto;
import com.example.expensemanager.entity.User;
import com.example.expensemanager.repository.UserRepository;
import com.example.expensemanager.security.JwtTokenProvider;
import com.example.expensemanager.security.UserPrincipal;
import com.example.expensemanager.tenant.TenantContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.HashSet;

/**
 * Serviço responsável pela autenticação e registro de usuários no sistema.
 * 
 * <p>No contexto de negócio do Expense Manager, este serviço gerencia o processo
 * de autenticação e registro de usuários em um ambiente multi-tenant. Cada usuário
 * está associado a um tenant específico, e suas credenciais são validadas no contexto
 * desse tenant.</p>
 * 
 * <p>O serviço utiliza autenticação baseada em JWT (JSON Web Token) para permitir
 * que os usuários acessem recursos protegidos após a autenticação bem-sucedida.
 * O token JWT contém informações sobre o usuário e seu tenant, garantindo o
 * isolamento adequado dos dados.</p>
 * 
 * <p>As senhas dos usuários são armazenadas de forma segura utilizando o algoritmo
 * BCrypt, que aplica um hash unidirecional com salt para proteger as credenciais
 * mesmo em caso de vazamento do banco de dados.</p>
 */
@Service
public class AuthService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenProvider tokenProvider;

    /**
     * Autentica um usuário com base em suas credenciais e gera um token JWT.
     * 
     * <p>Este método configura o contexto do tenant, autentica o usuário usando
     * o Spring Security, gera um token JWT e retorna as informações do usuário
     * junto com o token.</p>
     * 
     * @param loginRequest DTO contendo email, senha e identificador do tenant
     * @return resposta contendo o token JWT e informações do usuário
     * @throws org.springframework.security.core.AuthenticationException se as credenciais forem inválidas
     */
    public AuthResponseDto login(AuthRequestDto loginRequest) {
        // Configura o contexto do tenant para autenticação
        TenantContext.setCurrentTenant(loginRequest.getTenantId());
        
        // Autentica o usuário usando o Spring Security
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getEmail(),
                        loginRequest.getPassword()
                )
        );

        // Configura o contexto de segurança
        SecurityContextHolder.getContext().setAuthentication(authentication);
        
        // Gera o token JWT
        String jwt = tokenProvider.generateToken(authentication, loginRequest.getTenantId());
        
        // Prepara as informações do usuário para retorno
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        UserDto userDto = new UserDto(
                userPrincipal.getId(),
                userPrincipal.getName(),
                userPrincipal.getUsername(),
                new HashSet<>(userPrincipal.getAuthorities().stream()
                        .map(authority -> authority.getAuthority())
                        .toList())
        );
        
        return new AuthResponseDto(jwt, userDto);
    }

    /**
     * Registra um novo usuário no sistema e o autentica automaticamente.
     * 
     * <p>Este método verifica se o email já está em uso, cria um novo usuário
     * com a senha criptografada, autentica o usuário recém-criado e gera um
     * token JWT.</p>
     * 
     * @param registerRequest DTO contendo nome, email, senha e identificador do tenant
     * @return resposta contendo o token JWT e informações do usuário
     * @throws RuntimeException se o email já estiver em uso
     */
    public AuthResponseDto register(RegisterRequestDto registerRequest) {
        // Configura o contexto do tenant para registro
        TenantContext.setCurrentTenant(registerRequest.getTenantId());
        
        // Verifica se o email já está em uso
        if (userRepository.existsByEmail(registerRequest.getEmail())) {
            throw new RuntimeException("Email is already taken!");
        }

        // Cria um novo usuário
        User user = new User();
        user.setName(registerRequest.getName());
        user.setEmail(registerRequest.getEmail());
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        user.setRoles(Collections.singleton("ROLE_USER"));
        
        User savedUser = userRepository.save(user);

        // Autentica o usuário após o registro
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        registerRequest.getEmail(),
                        registerRequest.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = tokenProvider.generateToken(authentication, registerRequest.getTenantId());
        
        UserDto userDto = new UserDto(
                savedUser.getId(),
                savedUser.getName(),
                savedUser.getEmail(),
                savedUser.getRoles()
        );
        
        return new AuthResponseDto(jwt, userDto);
    }
}