package br.com.trocai.api.anuncio;

import br.com.trocai.api.erro.NaoEncontradoException;
import br.com.trocai.api.erro.RegraDeNegocioException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AnuncioService {

    private final AnuncioRepository repository;

    public AnuncioService(AnuncioRepository repository) {
        this.repository = repository;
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
    public AnuncioResponse criar(AnuncioRequest req) {
        validarPreco(req);
        Anuncio anuncio = new Anuncio(req.titulo().trim(), req.descricao(), req.tipo(), req.precoCentavos());
        return AnuncioResponse.de(repository.save(anuncio));
    }

    @Transactional
    public AnuncioResponse atualizar(Long id, AnuncioRequest req) {
        validarPreco(req);
        Anuncio anuncio = encontrar(id);
        anuncio.atualizar(req.titulo().trim(), req.descricao(), req.tipo(), req.precoCentavos());
        return AnuncioResponse.de(anuncio);
    }

    @Transactional
    public void remover(Long id) {
        repository.delete(encontrar(id));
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
