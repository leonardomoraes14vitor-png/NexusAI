
package com.nexusai.nexusai;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PostMapping("/cadastro")
    public ResponseEntity<?> cadastrar(
            @Valid @RequestBody CadastroRequest dados) {

        try {
            Usuario usuario = usuarioService.cadastrar(dados);

            return ResponseEntity.ok(
                    Map.of(
                            "mensagem", "Conta criada com sucesso!",
                            "nome", usuario.getNome(),
                            "email", usuario.getEmail()
                    )
            );

        } catch (IllegalArgumentException erro) {

            return ResponseEntity.badRequest().body(
                    Map.of("erro", erro.getMessage())
            );
        }
    }
}
