package com.flashmaster.controller;

import com.flashmaster.dto.CartaRequest;
import com.flashmaster.dto.CartaResponse;
import com.flashmaster.dto.RevisaoRequest;
import com.flashmaster.model.User;
import com.flashmaster.service.CartaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cartas")
@RequiredArgsConstructor
public class CartaController {

    private final CartaService cartaService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CartaResponse criar(@AuthenticationPrincipal User logado, @Valid @RequestBody CartaRequest req) {
        return cartaService.criar(req, logado);
    }

    @GetMapping("/{id}")
    public CartaResponse buscar(@AuthenticationPrincipal User logado, @PathVariable Long id) {
        return cartaService.buscar(id, logado);
    }

    @PutMapping("/{id}")
    public CartaResponse atualizar(@AuthenticationPrincipal User logado, @PathVariable Long id,
                                   @Valid @RequestBody CartaRequest req) {
        return cartaService.atualizar(id, req, logado);
    }

    @PostMapping("/{id}/revisar")
    public CartaResponse revisar(@AuthenticationPrincipal User logado, @PathVariable Long id,
                                 @Valid @RequestBody RevisaoRequest req) {
        return cartaService.revisar(id, req, logado);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@AuthenticationPrincipal User logado, @PathVariable Long id) {
        cartaService.excluir(id, logado);
    }
}
