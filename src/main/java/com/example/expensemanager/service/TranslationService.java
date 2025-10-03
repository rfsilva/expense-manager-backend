package com.example.expensemanager.service;

import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;

@Service
public class TranslationService {
    
    /**
     * Get the current language from the Accept-Language header
     * @return language code (e.g., "en", "pt", "es", "it")
     */
    public String getCurrentLanguage() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                String acceptLanguage = request.getHeader("Accept-Language");
                
                if (acceptLanguage != null && !acceptLanguage.isEmpty()) {
                    // Extract the primary language code
                    String langCode = acceptLanguage.split(",")[0].trim().split("-")[0].toLowerCase();
                    
                    // Check if it's one of our supported languages
                    if (isSupported(langCode)) {
                        return langCode;
                    }
                }
            }
        } catch (Exception e) {
            // In case of any error, return default
        }
        
        // Default to Portuguese
        return "pt";
    }
    
    /**
     * Check if the language is supported
     */
    private boolean isSupported(String langCode) {
        return "pt".equals(langCode) || "en".equals(langCode) || 
               "es".equals(langCode) || "it".equals(langCode);
    }
}