package br.com.trocai.api.estudante;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EstudanteRepository extends JpaRepository<Estudante, Long> {

    Optional<Estudante> findByEmail(String email);

    boolean existsByEmail(String email);
}
