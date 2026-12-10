package br.com.trocai.api.anuncio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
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

    protected Anuncio() {
        // exigido pelo JPA
    }

    public Anuncio(String titulo, String descricao, TipoAnuncio tipo, Integer precoCentavos) {
        atualizar(titulo, descricao, tipo, precoCentavos);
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
}
