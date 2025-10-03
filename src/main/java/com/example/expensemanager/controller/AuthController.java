package com.example.expensemanager.controller;

import com.example.expensemanager.dto.AuthRequestDto;
import com.example.expensemanager.dto.AuthResponseDto;
import com.example.expensemanager.dto.RegisterRequestDto;
import com.example.expensemanager.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador responsável pelas operações de autenticação e registro de usuários.
 * 
 * <p>No contexto de negócio do Expense Manager, este controlador fornece endpoints
 * para que os usuários possam se autenticar no sistema (login) e criar novas contas
 * (registro). Estes são os únicos endpoints que não exigem autenticação prévia.</p>
 * 
 * <p>O processo de autenticação é baseado em JWT (JSON Web Token), onde o usuário
 * fornece suas credenciais (email e senha) e, se válidas, recebe um token JWT que
 * deve ser incluído em todas as requisições subsequentes para acessar recursos
 * protegidos.</p>
 * 
 * <p>O sistema é multi-tenant, e o identificador do tenant deve ser fornecido tanto
 * no login quanto no registro. Este identificador é incluído no token JWT e utilizado
 * para garantir o isolamento de dados entre diferentes tenants.</p>
 * 
 * <p>As senhas dos usuários são armazenadas de forma segura utilizando o algoritmo
 * BCrypt, que aplica um hash unidirecional com salt para proteger as credenciais
 * mesmo em caso de vazamento do banco de dados.</p>
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    /**
     * Endpoint para autenticação de usuários (login).
     * 
     * <p>Este endpoint recebe as credenciais do usuário (email e senha) e o
     * identificador do tenant, valida as credenciais e, se válidas, gera um
     * token JWT que permite acesso aos recursos protegidos do sistema.</p>
     * 
     * <p>O token JWT contém informações sobre o usuário, seus papéis/permissões
     * e o identificador do tenant, garantindo o isolamento de dados.</p>
     * 
     * @param loginRequest DTO contendo email, senha e identificador do tenant
     * @return resposta contendo o token JWT e informações do usuário
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponseDto> login(@Valid @RequestBody AuthRequestDto loginRequest) {
        return ResponseEntity.ok(authService.login(loginRequest));
    }

    /**
     * Endpoint para registro de novos usuários.
     * 
     * <p>Este endpoint recebe os dados do novo usuário (nome, email, senha) e o
     * identificador do tenant, cria uma nova conta no sistema e, se bem-sucedido,
     * autentica automaticamente o usuário, gerando um token JWT.</p>
     * 
     * <p>O sistema verifica se o email já está em uso antes de criar a nova conta,
     * garantindo a unicidade dos emails no sistema.</p>
     * 
     * <p>A senha é armazenada de forma segura utilizando o algoritmo BCrypt.</p>
     * 
     * @param registerRequest DTO contendo nome, email, senha e identificador do tenant
     * @return resposta contendo o token JWT e informações do usuário
     */
    @PostMapping("/register")
    public ResponseEntity<AuthResponseDto> register(@Valid @RequestBody RegisterRequestDto registerRequest) {
        return ResponseEntity.ok(authService.register(registerRequest));
    }
}