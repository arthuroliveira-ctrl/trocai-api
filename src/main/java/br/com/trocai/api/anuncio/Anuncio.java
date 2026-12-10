package br.com.trocai.api.anuncio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import br.com.trocai.api.estudante.Estudante;
import java.time.OffsetDateTime;

@Entity
@Table(name = "anuncios")
public class Anuncio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String titulo;

    @Column(length = 2000)
    private String descricao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoAnuncio tipo;

    /** Preço em centavos (R$ 25,90 = 2590). Só existe em anúncio de venda. */
    @Column(name = "preco_centavos")
    private Integer precoCentavos;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private OffsetDateTime criadoEm;

    /** Quem publicou. Anúncios criados antes do login existir não têm dono. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "estudante_id", updatable = false)
    private Estudante dono;

    protected Anuncio() {
        // exigido pelo JPA
    }

    public Anuncio(Estudante dono, String titulo, String descricao, TipoAnuncio tipo, Integer precoCentavos) {
        this.dono = dono;
        atualizar(titulo, descricao, tipo, precoCentavos);
    }

    public boolean pertenceA(Long estudanteId) {
        return dono != null && dono.getId().equals(estudanteId);
    }

    public void atualizar(String titulo, String descricao, TipoAnuncio tipo, Integer precoCentavos) {
        this.titulo = titulo;
        this.descricao = descricao;
        this.tipo = tipo;
        this.precoCentavos = precoCentavos;
    }

    @PrePersist
    void aoCriar() {
        this.criadoEm = OffsetDateTime.now();
    }

    public Long getId() { return id; }
    public String getTitulo() { return titulo; }
    public String getDescricao() { return descricao; }
    public TipoAnuncio getTipo() { return tipo; }
    public Integer getPrecoCentavos() { return precoCentavos; }
    public OffsetDateTime getCriadoEm() { return criadoEm; }
    public Estudante getDono() { return dono; }
}
