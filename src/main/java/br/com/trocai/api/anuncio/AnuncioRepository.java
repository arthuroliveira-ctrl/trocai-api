package br.com.trocai.api.anuncio;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AnuncioRepository extends JpaRepository<Anuncio, Long> {

    /**
     * Filtra por tipo e por um padrão do título (ex.: "%livro%"). Os dois filtros são opcionais.
     * O cast evita que o PostgreSQL trate o parâmetro nulo como bytea.
     */
    @Query("""
            select a from Anuncio a
            where (:tipo is null or a.tipo = :tipo)
              and (cast(:padrao as String) is null or lower(a.titulo) like cast(:padrao as String))
            order by a.criadoEm desc
            """)
    List<Anuncio> buscar(@Param("tipo") TipoAnuncio tipo, @Param("padrao") String padrao);
}
