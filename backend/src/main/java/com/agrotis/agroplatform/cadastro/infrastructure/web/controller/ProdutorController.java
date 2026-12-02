package com.agrotis.agroplatform.cadastro.infrastructure.web.controller;

import com.agrotis.agroplatform.cadastro.application.dto.*;
import com.agrotis.agroplatform.cadastro.application.usecase.ProdutorUseCase;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Produtores", description = "Cadastro de produtores e vínculos com propriedades/laboratório")
@RestController
@RequestMapping("/api/produtores")
@RequiredArgsConstructor
public class ProdutorController {

    private final ProdutorUseCase useCase;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProdutorResponse criar(@RequestBody @Valid ProdutorRequest request) {
        return useCase.criar(request);
    }

    @GetMapping
    public List<ProdutorResponse> listar() {
        return useCase.listar();
    }

    @GetMapping("/{id}")
    public ProdutorResponse buscarPorId(@PathVariable Long id) {
        return useCase.buscarPorId(id);
    }

    @PutMapping("/{id}")
    public ProdutorResponse atualizar(@PathVariable Long id, @RequestBody @Valid ProdutorRequest request) {
        return useCase.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        useCase.excluir(id);
    }
}