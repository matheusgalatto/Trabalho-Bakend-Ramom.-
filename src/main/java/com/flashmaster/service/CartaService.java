package com.flashmaster.service;

import com.flashmaster.dto.CartaRequest;
import com.flashmaster.dto.CartaResponse;
import com.flashmaster.dto.RevisaoRequest;
import com.flashmaster.model.Baralho;
import com.flashmaster.model.Carta;
import com.flashmaster.model.Dificuldade;
import com.flashmaster.model.User;
import com.flashmaster.repository.CartaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class CartaService {

    private final CartaRepository cartaRepository;
    private final BaralhoService baralhoService;

    /** A carta é do usuário se o baralho dela é do usuário (404 / 403 como nos baralhos). */
    private Carta buscarDoUsuario(Long idCarta, User logado) {
        Carta c = cartaRepository.findById(idCarta)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Carta não encontrada"));
        if (!c.getBaralho().getUser().getIdUser().equals(logado.getIdUser())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Esta carta pertence a outro usuário");
        }
        return c;
    }

    public Page<CartaResponse> listarPorBaralho(Long idBaralho, Dificuldade dificuldade, boolean paraRevisar,
                                                User logado, Pageable pageable) {
        baralhoService.buscarDoUsuario(idBaralho, logado); // valida a propriedade do baralho
        Page<Carta> page;
        if (paraRevisar) {
            page = cartaRepository.findByBaralho_IdBaralhoAndDataRevisaoLessThanEqual(idBaralho, LocalDateTime.now(), pageable);
        } else if (dificuldade != null) {
            page = cartaRepository.findByBaralho_IdBaralhoAndDificuldade(idBaralho, dificuldade, pageable);
        } else {
            page = cartaRepository.findByBaralho_IdBaralho(idBaralho, pageable);
        }
        return page.map(CartaResponse::from);
    }

    public CartaResponse criar(CartaRequest req, User logado) {
        if (req.idBaralho() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "idBaralho é obrigatório");
        }
        Baralho baralho = baralhoService.buscarDoUsuario(req.idBaralho(), logado);
        Carta c = new Carta();
        c.setPergunta(req.pergunta());
        c.setResposta(req.resposta());
        c.setDificuldade(req.dificuldade());
        c.setDataRevisao(req.dificuldade().proximaRevisao(LocalDateTime.now()));
        c.setBaralho(baralho);
        return CartaResponse.from(cartaRepository.save(c));
    }

    public CartaResponse buscar(Long id, User logado) {
        return CartaResponse.from(buscarDoUsuario(id, logado));
    }

    public CartaResponse atualizar(Long id, CartaRequest req, User logado) {
        Carta c = buscarDoUsuario(id, logado);
        c.setPergunta(req.pergunta());
        c.setResposta(req.resposta());
        if (c.getDificuldade() != req.dificuldade()) {
            c.setDificuldade(req.dificuldade());
            c.setDataRevisao(req.dificuldade().proximaRevisao(LocalDateTime.now()));
        }
        return CartaResponse.from(cartaRepository.save(c));
    }

    /** Registra uma revisão: atualiza a dificuldade e recalcula a data da próxima revisão. */
    public CartaResponse revisar(Long id, RevisaoRequest req, User logado) {
        Carta c = buscarDoUsuario(id, logado);
        c.setDificuldade(req.dificuldade());
        c.setDataRevisao(req.dificuldade().proximaRevisao(LocalDateTime.now()));
        return CartaResponse.from(cartaRepository.save(c));
    }

    public void excluir(Long id, User logado) {
        cartaRepository.delete(buscarDoUsuario(id, logado));
    }
}
