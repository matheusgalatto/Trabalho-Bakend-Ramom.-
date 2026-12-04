package com.flashmaster.controller;

import com.flashmaster.dto.BaralhoRequest;
import com.flashmaster.dto.BaralhoResponse;
import com.flashmaster.dto.CartaResponse;
import com.flashmaster.model.Dificuldade;
import com.flashmaster.model.User;
import com.flashmaster.service.BaralhoService;
import com.flashmaster.service.CartaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/baralhos")
@RequiredArgsConstructor
public class BaralhoController {

    private final BaralhoService baralhoService;
    private final CartaService cartaService;

    @GetMapping
    public Page<BaralhoResponse> listar(@AuthenticationPrincipal User logado,
                                        @RequestParam(required = false) String categoria,
                                        @PageableDefault(size = 10, sort = "dataCriacao", direction = Sort.Direction.DESC) Pageable pageable) {
        return baralhoService.listar(logado, categoria, pageable);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BaralhoResponse criar(@AuthenticationPrincipal User logado, @Valid @RequestBody BaralhoRequest req) {
        return baralhoService.criar(req, logado);
    }

    @GetMapping("/{id}")
    public BaralhoResponse buscar(@AuthenticationPrincipal User logado, @PathVariable Long id) {
        return baralhoService.buscar(id, logado);
    }

    @PutMapping("/{id}")
    public BaralhoResponse atualizar(@AuthenticationPrincipal User logado, @PathVariable Long id,
                                     @Valid @RequestBody BaralhoRequest req) {
        return baralhoService.atualizar(id, req, logado);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@AuthenticationPrincipal User logado, @PathVariable Long id) {
        baralhoService.excluir(id, logado);
    }

    @GetMapping("/{id}/cartas")
    public Page<CartaResponse> listarCartas(@AuthenticationPrincipal User logado, @PathVariable Long id,
                                            @RequestParam(required = false) Dificuldade dificuldade,
                                            @RequestParam(defaultValue = "false") boolean paraRevisar,
                                            @PageableDefault(size = 20, sort = "dataRevisao") Pageable pageable) {
        return cartaService.listarPorBaralho(id, dificuldade, paraRevisar, logado, pageable);
    }
}
