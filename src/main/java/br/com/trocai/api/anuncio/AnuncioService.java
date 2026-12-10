package br.com.trocai.api.anuncio;

import br.com.trocai.api.erro.NaoEncontradoException;
import br.com.trocai.api.erro.RegraDeNegocioException;
import br.com.trocai.api.erro.SemPermissaoException;
import br.com.trocai.api.estudante.EstudanteRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AnuncioService {

    private final AnuncioRepository repository;
    private final EstudanteRepository estudantes;

    public AnuncioService(AnuncioRepository repository, EstudanteRepository estudantes) {
        this.repository = repository;
        this.estudantes = estudantes;
    }

    @Transactional(readOnly = true)
    public List<AnuncioResponse> listar(TipoAnuncio tipo, String busca) {
        String padrao = (busca == null || busca.isBlank()) ? null : "%" + busca.trim().toLowerCase() + "%";
        return repository.buscar(tipo, padrao).stream().map(AnuncioResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public AnuncioResponse buscarPorId(Long id) {
        return AnuncioResponse.de(encontrar(id));
    }

    @Transactional
    public AnuncioResponse criar(AnuncioRequest req, Long estudanteId) {
        validarPreco(req);
        var dono = estudantes.getReferenceById(estudanteId);
        Anuncio anuncio = new Anuncio(dono, req.titulo().trim(), req.descricao(), req.tipo(), req.precoCentavos());
        return AnuncioResponse.de(repository.save(anuncio));
    }

    @Transactional
    public AnuncioResponse atualizar(Long id, AnuncioRequest req, Long estudanteId) {
        validarPreco(req);
        Anuncio anuncio = encontrarDoDono(id, estudanteId);
        anuncio.atualizar(req.titulo().trim(), req.descricao(), req.tipo(), req.precoCentavos());
        return AnuncioResponse.de(anuncio);
    }

    @Transactional
    public void remover(Long id, Long estudanteId) {
        repository.delete(encontrarDoDono(id, estudanteId));
    }

    private Anuncio encontrarDoDono(Long id, Long estudanteId) {
        Anuncio anuncio = encontrar(id);
        if (!anuncio.pertenceA(estudanteId)) {
            throw new SemPermissaoException("Só quem publicou o anúncio pode alterá-lo");
        }
        return anuncio;
    }

    private Anuncio encontrar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Anúncio " + id + " não encontrado"));
    }

    /** Venda precisa de preço; troca e doação não podem ter preço. */
    static void validarPreco(AnuncioRequest req) {
        boolean venda = req.tipo() == TipoAnuncio.VENDA;
        if (venda && req.precoCentavos() == null) {
            throw new RegraDeNegocioException("Anúncio de venda precisa de preço");
        }
        if (!venda && req.precoCentavos() != null) {
            throw new RegraDeNegocioException("Só anúncio de venda pode ter preço");
        }
    }
}
