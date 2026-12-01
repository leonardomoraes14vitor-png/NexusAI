package com.nexusai.nexusai;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class InicioController {

    @GetMapping("/api/inicio")
    public String inicio() {
        return "NexusAI está funcionando! Bem-vindo à plataforma.";
    }
}