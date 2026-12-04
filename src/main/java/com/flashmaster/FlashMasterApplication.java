package com.flashmaster;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
import org.springframework.data.web.config.EnableSpringDataWebSupport;

// UserDetailsServiceAutoConfiguration excluída: evita o usuário/senha gerado e impresso no log
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
@EnableSpringDataWebSupport(pageSerializationMode = EnableSpringDataWebSupport.PageSerializationMode.VIA_DTO)
public class FlashMasterApplication {
    public static void main(String[] args) {
        SpringApplication.run(FlashMasterApplication.class, args);
    }
}
