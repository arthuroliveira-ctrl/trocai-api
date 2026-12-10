package br.com.trocai.api.seguranca;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService service;

    public AuthController(AuthService service) {
        this.service = service;
    }

    @PostMapping("/cadastro")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthDtos.EstudanteResponse cadastrar(@Valid @RequestBody AuthDtos.CadastroRequest req) {
        return service.cadastrar(req);
    }

    @PostMapping("/login")
    public AuthDtos.TokenResponse entrar(@Valid @RequestBody AuthDtos.LoginRequest req) {
        return service.entrar(req);
    }
}
