package com.agrotis.agroplatform.cadastro.infrastructure.web.controller;

import com.agrotis.agroplatform.cadastro.application.dto.*;
import com.agrotis.agroplatform.cadastro.application.usecase.LaboratorioUseCase;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Laboratórios", description = "Cadastro estrutural de laboratórios")
@RestController
@RequestMapping("/api/laboratorios")
@RequiredArgsConstructor
public class LaboratorioController {

    private final LaboratorioUseCase useCase;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LaboratorioResponse criar(@RequestBody @Valid LaboratorioRequest request) {
        return useCase.criar(request);
    }

    @GetMapping
    public List<LaboratorioResponse> listar() {
        return useCase.listar();
    }

    @GetMapping("/{id}")
    public LaboratorioResponse buscarPorId(@PathVariable Long id) {
        return useCase.buscarPorId(id);
    }

    @PutMapping("/{id}")
    public LaboratorioResponse atualizar(@PathVariable Long id, @RequestBody @Valid LaboratorioRequest request) {
        return useCase.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        useCase.excluir(id);
    }
}