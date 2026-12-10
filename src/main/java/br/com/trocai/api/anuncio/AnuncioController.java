package br.com.trocai.api.anuncio;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/anuncios")
public class AnuncioController {

    private final AnuncioService service;

    public AnuncioController(AnuncioService service) {
        this.service = service;
    }

    @GetMapping
    public List<AnuncioResponse> listar(@RequestParam(required = false) TipoAnuncio tipo,
                                        @RequestParam(required = false) String busca) {
        return service.listar(tipo, busca);
    }

    @GetMapping("/{id}")
    public AnuncioResponse buscar(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PostMapping
    @SecurityRequirement(name = "bearer")
    public ResponseEntity<AnuncioResponse> criar(@Valid @RequestBody AnuncioRequest req,
                                                 @AuthenticationPrincipal Jwt jwt) {
        AnuncioResponse criado = service.criar(req, idDo(jwt));
        return ResponseEntity.created(URI.create("/anuncios/" + criado.id())).body(criado);
    }

    @PutMapping("/{id}")
    @SecurityRequirement(name = "bearer")
    public AnuncioResponse atualizar(@PathVariable Long id, @Valid @RequestBody AnuncioRequest req,
                                     @AuthenticationPrincipal Jwt jwt) {
        return service.atualizar(id, req, idDo(jwt));
    }

    @DeleteMapping("/{id}")
    @SecurityRequirement(name = "bearer")
    public ResponseEntity<Void> remover(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        service.remover(id, idDo(jwt));
        return ResponseEntity.noContent().build();
    }

    /** O "subject" do token é o id do estudante (ver TokenService). */
    private static Long idDo(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }
}
