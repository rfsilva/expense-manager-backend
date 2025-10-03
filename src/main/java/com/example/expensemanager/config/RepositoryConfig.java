package com.example.expensemanager.config;

import com.example.expensemanager.repository.TenantAwareRepository;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@EnableJpaRepositories(
    basePackages = "com.example.expensemanager.repository",
    repositoryBaseClass = TenantAwareRepository.TenantAwareRepositoryImpl.class
)
public class RepositoryConfig {
}