package br.com.trocai.api.seguranca;

import br.com.trocai.api.erro.ConflitoException;
import br.com.trocai.api.estudante.Estudante;
import br.com.trocai.api.estudante.EstudanteRepository;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final EstudanteRepository estudantes;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    public AuthService(EstudanteRepository estudantes, PasswordEncoder passwordEncoder, TokenService tokenService) {
        this.estudantes = estudantes;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    @Transactional
    public AuthDtos.EstudanteResponse cadastrar(AuthDtos.CadastroRequest req) {
        String email = req.email().trim().toLowerCase();
        if (estudantes.existsByEmail(email)) {
            throw new ConflitoException("Já existe uma conta com este e-mail");
        }
        Estudante novo = estudantes.save(
                new Estudante(req.nome().trim(), email, passwordEncoder.encode(req.senha())));
        return new AuthDtos.EstudanteResponse(novo.getId(), novo.getNome(), novo.getEmail());
    }

    /** Mesma mensagem para e-mail inexistente e senha errada: não revela quais e-mails têm conta. */
    @Transactional(readOnly = true)
    public AuthDtos.TokenResponse entrar(AuthDtos.LoginRequest req) {
        Estudante estudante = estudantes.findByEmail(req.email().trim().toLowerCase())
                .filter(e -> passwordEncoder.matches(req.senha(), e.getSenhaHash()))
                .orElseThrow(() -> new BadCredentialsException("E-mail ou senha inválidos"));
        return tokenService.gerar(estudante);
    }
}
