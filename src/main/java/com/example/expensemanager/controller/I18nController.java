package com.example.expensemanager.controller;

import com.example.expensemanager.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@RestController
@RequestMapping("/i18n")
public class I18nController {

    @Autowired
    private MessageService messageService;

    @GetMapping("/messages")
    public ResponseEntity<Map<String, String>> getMessages(@RequestParam(required = false) String lang) {
        Locale locale = LocaleContextHolder.getLocale();
        
        if (lang != null) {
            switch (lang.toLowerCase()) {
                case "en":
                    locale = new Locale("en", "US");
                    break;
                case "es":
                    locale = new Locale("es", "ES");
                    break;
                case "it":
                    locale = new Locale("it", "IT");
                    break;
                default:
                    locale = new Locale("pt", "BR");
                    break;
            }
        }
        
        Map<String, String> messages = new HashMap<>();
        
        // General messages
        messages.put("general.error", messageService.getMessage("general.error", null, locale));
        messages.put("general.success", messageService.getMessage("general.success", null, locale));
        messages.put("general.notFound", messageService.getMessage("general.notFound", null, locale));
        messages.put("general.badRequest", messageService.getMessage("general.badRequest", null, locale));
        messages.put("general.unauthorized", messageService.getMessage("general.unauthorized", null, locale));
        messages.put("general.forbidden", messageService.getMessage("general.forbidden", null, locale));
        
        // Auth messages
        messages.put("auth.login.success", messageService.getMessage("auth.login.success", null, locale));
        messages.put("auth.login.failed", messageService.getMessage("auth.login.failed", null, locale));
        messages.put("auth.register.success", messageService.getMessage("auth.register.success", null, locale));
        messages.put("auth.register.emailExists", messageService.getMessage("auth.register.emailExists", null, locale));
        messages.put("auth.token.invalid", messageService.getMessage("auth.token.invalid", null, locale));
        messages.put("auth.tenant.required", messageService.getMessage("auth.tenant.required", null, locale));
        
        // User messages
        messages.put("user.notFound", messageService.getMessage("user.notFound", null, locale));
        messages.put("user.created", messageService.getMessage("user.created", null, locale));
        messages.put("user.updated", messageService.getMessage("user.updated", null, locale));
        messages.put("user.deleted", messageService.getMessage("user.deleted", null, locale));
        
        // Category messages
        messages.put("category.notFound", messageService.getMessage("category.notFound", null, locale));
        messages.put("category.created", messageService.getMessage("category.created", null, locale));
        messages.put("category.updated", messageService.getMessage("category.updated", null, locale));
        messages.put("category.deleted", messageService.getMessage("category.deleted", null, locale));
        messages.put("category.nameExists", messageService.getMessage("category.nameExists", null, locale));
        
        // Expense messages
        messages.put("expense.notFound", messageService.getMessage("expense.notFound", null, locale));
        messages.put("expense.created", messageService.getMessage("expense.created", null, locale));
        messages.put("expense.updated", messageService.getMessage("expense.updated", null, locale));
        messages.put("expense.deleted", messageService.getMessage("expense.deleted", null, locale));
        messages.put("expense.noPermission", messageService.getMessage("expense.noPermission", null, locale));
        
        // Income messages
        messages.put("income.notFound", messageService.getMessage("income.notFound", null, locale));
        messages.put("income.created", messageService.getMessage("income.created", null, locale));
        messages.put("income.updated", messageService.getMessage("income.updated", null, locale));
        messages.put("income.deleted", messageService.getMessage("income.deleted", null, locale));
        messages.put("income.noPermission", messageService.getMessage("income.noPermission", null, locale));
        
        // Validation messages
        messages.put("validation.required", messageService.getMessage("validation.required", null, locale));
        messages.put("validation.email", messageService.getMessage("validation.email", null, locale));
        messages.put("validation.minLength", messageService.getMessage("validation.minLength", new Object[]{6}, locale));
        messages.put("validation.positive", messageService.getMessage("validation.positive", null, locale));
        messages.put("validation.date", messageService.getMessage("validation.date", null, locale));
        
        return ResponseEntity.ok(messages);
    }
}