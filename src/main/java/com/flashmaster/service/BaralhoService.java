package com.flashmaster.service;

import com.flashmaster.dto.BaralhoRequest;
import com.flashmaster.dto.BaralhoResponse;
import com.flashmaster.model.Baralho;
import com.flashmaster.model.User;
import com.flashmaster.repository.BaralhoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class BaralhoService {

    private final BaralhoRepository baralhoRepository;

    /** Ponto único da regra de propriedade: 404 se não existe, 403 se é de outro usuário. */
    public Baralho buscarDoUsuario(Long idBaralho, User logado) {
        Baralho b = baralhoRepository.findById(idBaralho)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Baralho não encontrado"));
        if (!b.getUser().getIdUser().equals(logado.getIdUser())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Este baralho pertence a outro usuário");
        }
        return b;
    }

    public Page<BaralhoResponse> listar(User logado, String categoria, Pageable pageable) {
        Page<Baralho> page = (categoria == null || categoria.isBlank())
                ? baralhoRepository.findByUser_IdUser(logado.getIdUser(), pageable)
                : baralhoRepository.findByUser_IdUserAndCategoriaIgnoreCase(logado.getIdUser(), categoria, pageable);
        return page.map(BaralhoResponse::from);
    }

    public BaralhoResponse criar(BaralhoRequest req, User logado) {
        Baralho b = new Baralho();
        b.setTitulo(req.titulo());
        b.setDescricao(req.descricao());
        b.setCategoria(req.categoria());
        b.setUser(logado); // o dono vem sempre do token, nunca do corpo da requisição
        return BaralhoResponse.from(baralhoRepository.save(b));
    }

    public BaralhoResponse buscar(Long id, User logado) {
        return BaralhoResponse.from(buscarDoUsuario(id, logado));
    }

    public BaralhoResponse atualizar(Long id, BaralhoRequest req, User logado) {
        Baralho b = buscarDoUsuario(id, logado);
        b.setTitulo(req.titulo());
        b.setDescricao(req.descricao());
        b.setCategoria(req.categoria());
        return BaralhoResponse.from(baralhoRepository.save(b));
    }

    public void excluir(Long id, User logado) {
        baralhoRepository.delete(buscarDoUsuario(id, logado));
    }
}
