package com.agrotis.agroplatform.cadastro.infrastructure.web.controller;

import com.agrotis.agroplatform.cadastro.application.dto.*;
import com.agrotis.agroplatform.cadastro.application.usecase.ProdutorUseCase;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/produtores")
public class ProdutorController {

    private final ProdutorUseCase useCase;

    public ProdutorUseCase getUseCase() { return useCase; }

    public ProdutorController(ProdutorUseCase useCase) {
        this.useCase = useCase;
    }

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