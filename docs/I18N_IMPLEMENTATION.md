# Implementação de Internacionalização (I18N) no Expense Manager

Este documento descreve a implementação de internacionalização (I18N) no sistema Expense Manager, abrangendo tanto o backend (Spring Boot) quanto o frontend (Angular).

## Sumário

1. [Visão Geral](#visão-geral)
2. [Idiomas Suportados](#idiomas-suportados)
3. [Implementação no Backend](#implementação-no-backend)
   - [Configuração do Spring Boot](#configuração-do-spring-boot)
   - [Arquivos de Mensagens](#arquivos-de-mensagens)
   - [Serviço de Mensagens](#serviço-de-mensagens)
   - [Integração com Exceções](#integração-com-exceções)
   - [API de Mensagens](#api-de-mensagens)
4. [Implementação no Frontend](#implementação-no-frontend)
   - [Configuração do Angular](#configuração-do-angular)
   - [Arquivos de Tradução](#arquivos-de-tradução)
   - [Serviço de Tradução](#serviço-de-tradução)
   - [Interceptor de Idioma](#interceptor-de-idioma)
   - [Componente de Seleção de Idioma](#componente-de-seleção-de-idioma)
5. [Fluxo de Comunicação](#fluxo-de-comunicação)
6. [Melhores Práticas](#melhores-práticas)
7. [Possíveis Melhorias](#possíveis-melhorias)

## Visão Geral

A internacionalização (I18N) permite que o sistema Expense Manager seja utilizado em diferentes idiomas, adaptando-se às preferências do usuário. A implementação abrange:

- Tradução de textos da interface do usuário
- Tradução de mensagens de erro e sucesso
- Persistência da preferência de idioma do usuário
- Comunicação da preferência de idioma entre frontend e backend

## Idiomas Suportados

O sistema suporta os seguintes idiomas:

1. **Português (pt-BR)** - Idioma padrão
2. **Inglês (en-US)**
3. **Espanhol (es-ES)**
4. **Italiano (it-IT)**

## Implementação no Backend

### Configuração do Spring Boot

A configuração de internacionalização no backend é feita através da classe `MessageConfig`:

```java
@Configuration
public class MessageConfig {
    @Bean
    public MessageSource messageSource() {
        ResourceBundleMessageSource messageSource = new ResourceBundleMessageSource();
        messageSource.setBasenames("messages");
        messageSource.setDefaultEncoding("UTF-8");
        return messageSource;
    }

    @Bean
    public LocaleResolver localeResolver() {
        AcceptHeaderLocaleResolver localeResolver = new AcceptHeaderLocaleResolver();
        localeResolver.setSupportedLocales(Arrays.asList(
                new Locale("pt", "BR"),
                new Locale("en", "US"),
                new Locale("es", "ES"),
                new Locale("it", "IT")
        ));
        localeResolver.setDefaultLocale(new Locale("pt", "BR"));
        return localeResolver;
    }
}
```

Esta configuração:
- Define o português como idioma padrão
- Configura os idiomas suportados
- Utiliza o cabeçalho `Accept-Language` para determinar o idioma da requisição

### Arquivos de Mensagens

As mensagens traduzidas são armazenadas em arquivos de propriedades:

- `messages.properties` - Português (padrão)
- `messages_en.properties` - Inglês
- `messages_es.properties` - Espanhol
- `messages_it.properties` - Italiano

Exemplo de estrutura:

```properties
# Mensagens gerais
general.error=Ocorreu um erro
general.success=Operação realizada com sucesso

# Autenticação
auth.login.success=Login realizado com sucesso
auth.login.failed=Email ou senha inválidos
```

### Serviço de Mensagens

O `MessageService` facilita o acesso às mensagens traduzidas:

```java
@Service
public class MessageService {
    private final MessageSource messageSource;

    @Autowired
    public MessageService(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    public String getMessage(String code) {
        return messageSource.getMessage(code, null, LocaleContextHolder.getLocale());
    }

    public String getMessage(String code, Object[] args) {
        return messageSource.getMessage(code, args, LocaleContextHolder.getLocale());
    }
}
```

### Integração com Exceções

O tratamento de exceções utiliza o `MessageService` para retornar mensagens de erro no idioma do usuário:

```java
@ExceptionHandler(ResourceNotFoundException.class)
public ResponseEntity<ApiError> handleResourceNotFoundException(ResourceNotFoundException ex) {
    ApiError apiError = new ApiError(
            LocalDateTime.now(),
            HttpStatus.NOT_FOUND.value(),
            messageService.getMessage("general.notFound"),
            ex.getMessage(),
            null
    );
    return new ResponseEntity<>(apiError, HttpStatus.NOT_FOUND);
}
```

### API de Mensagens

Um endpoint específico (`/i18n/messages`) permite que o frontend obtenha todas as mensagens traduzidas para um determinado idioma:

```java
@RestController
@RequestMapping("/i18n")
public class I18nController {
    @Autowired
    private MessageService messageService;

    @GetMapping("/messages")
    public ResponseEntity<Map<String, String>> getMessages(@RequestParam(required = false) String lang) {
        // Implementação que retorna as mensagens traduzidas
    }
}
```

## Implementação no Frontend

### Configuração do Angular

A internacionalização no frontend utiliza a biblioteca `@ngx-translate/core`:

```typescript
export const appConfig: ApplicationConfig = {
  providers: [
    // ... outros providers
    importProvidersFrom(
      TranslateModule.forRoot({
        defaultLanguage: 'pt',
        loader: {
          provide: TranslateLoader,
          useFactory: HttpLoaderFactory,
          deps: [HttpClient]
        }
      })
    )
  ]
};
```

### Arquivos de Tradução

As traduções são armazenadas em arquivos JSON:

- `pt.json` - Português (padrão)
- `en.json` - Inglês
- `es.json` - Espanhol
- `it.json` - Italiano

Exemplo de estrutura:

```json
{
  "APP": {
    "TITLE": "Gerenciador de Despesas",
    "LANGUAGE": "Idioma"
  },
  "AUTH": {
    "LOGIN": "Entrar",
    "REGISTER": "Registrar"
  }
}
```

### Serviço de Tradução

O `TranslationService` gerencia as traduções e a preferência de idioma:

```typescript
@Injectable({
  providedIn: 'root'
})
export class TranslationService {
  private currentLangSubject = new BehaviorSubject<string>('pt');
  currentLang$ = this.currentLangSubject.asObservable();

  private availableLanguages = [
    { code: 'pt', name: 'LANGUAGES.PT' },
    { code: 'en', name: 'LANGUAGES.EN' },
    { code: 'es', name: 'LANGUAGES.ES' },
    { code: 'it', name: 'LANGUAGES.IT' }
  ];

  constructor(private translate: TranslateService) {
    const storedLang = localStorage.getItem('language') || 'pt';
    this.setLanguage(storedLang);
  }

  setLanguage(lang: string): void {
    this.translate.use(lang);
    localStorage.setItem('language', lang);
    this.currentLangSubject.next(lang);
    document.documentElement.lang = lang;
  }

  // ... outros métodos
}
```

### Interceptor de Idioma

O `languageInterceptor` adiciona o cabeçalho `Accept-Language` a todas as requisições HTTP:

```typescript
export const languageInterceptor: HttpInterceptorFn = (req, next) => {
  const translationService = inject(TranslationService);
  const currentLang = translationService.getCurrentLang();
  
  const langReq = req.clone({
    headers: req.headers.set('Accept-Language', currentLang)
  });
  
  return next(langReq);
};
```

### Componente de Seleção de Idioma

O componente `LanguageSelectorComponent` permite que o usuário altere o idioma:

```typescript
@Component({
  selector: 'app-language-selector',
  // ...
})
export class LanguageSelectorComponent implements OnInit {
  currentLang: string = 'pt';
  availableLanguages: { code: string, name: string }[] = [];

  constructor(private translationService: TranslationService) {}

  ngOnInit(): void {
    this.availableLanguages = this.translationService.getAvailableLanguages();
    this.translationService.currentLang$.subscribe(lang => {
      this.currentLang = lang;
    });
  }

  changeLanguage(langCode: string): void {
    this.translationService.setLanguage(langCode);
  }
}
```

## Fluxo de Comunicação

1. **Inicialização**:
   - O frontend carrega o idioma armazenado no `localStorage` ou usa o padrão (português)
   - O `TranslationService` configura o idioma no Angular

2. **Mudança de Idioma**:
   - O usuário seleciona um idioma no `LanguageSelectorComponent`
   - O `TranslationService` atualiza o idioma no Angular e armazena no `localStorage`
   - O `languageInterceptor` adiciona o cabeçalho `Accept-Language` às requisições

3. **Comunicação com o Backend**:
   - O backend recebe o cabeçalho `Accept-Language`
   - O `LocaleResolver` configura o `LocaleContextHolder` com o idioma correspondente
   - O `MessageService` utiliza o idioma configurado para obter mensagens traduzidas

4. **Resposta ao Usuário**:
   - O backend retorna mensagens no idioma solicitado
   - O frontend exibe as mensagens traduzidas

## Melhores Práticas

1. **Chaves de Tradução Estruturadas**:
   - Organização hierárquica (ex: `AUTH.LOGIN`, `EXPENSES.TITLE`)
   - Facilita a manutenção e evita duplicações

2. **Separação de Responsabilidades**:
   - Backend: Mensagens de erro e validação
   - Frontend: Textos da interface do usuário

3. **Persistência da Preferência**:
   - Armazenamento da preferência de idioma no `localStorage`
   - Restauração automática ao recarregar a página

4. **Comunicação Consistente**:
   - Uso do cabeçalho `Accept-Language` para comunicação entre frontend e backend

5. **Fallback para Idioma Padrão**:
   - Se uma tradução não for encontrada, usa o idioma padrão (português)

## Possíveis Melhorias

1. **Detecção Automática de Idioma**:
   - Detectar o idioma preferido do navegador do usuário na primeira visita

2. **Carregamento Lazy de Traduções**:
   - Carregar apenas as traduções do idioma atual para melhorar a performance

3. **Suporte a Mais Idiomas**:
   - Expandir o suporte para outros idiomas conforme necessário

4. **Ferramenta de Gerenciamento de Traduções**:
   - Implementar uma interface administrativa para gerenciar traduções

5. **Testes Automatizados**:
   - Adicionar testes para garantir que todas as chaves de tradução estão presentes em todos os idiomas