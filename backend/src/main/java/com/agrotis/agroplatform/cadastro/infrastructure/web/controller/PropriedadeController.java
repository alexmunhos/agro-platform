package com.agrotis.agroplatform.cadastro.infrastructure.web.controller;

import com.agrotis.agroplatform.cadastro.application.dto.*;
import com.agrotis.agroplatform.cadastro.application.usecase.PropriedadeUseCase;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Propriedades", description = "Cadastro estrutural de propriedades")
@RestController
@RequestMapping("/api/propriedades")
@RequiredArgsConstructor
public class PropriedadeController {

    private final PropriedadeUseCase useCase;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PropriedadeResponse criar(@RequestBody @Valid PropriedadeRequest request) {
        return useCase.criar(request);
    }

    @GetMapping
    public List<PropriedadeResponse> listar() {
        return useCase.listar();
    }

    @GetMapping("/{id}")
    public PropriedadeResponse buscarPorId(@PathVariable Long id) {
        return useCase.buscarPorId(id);
    }

    @PutMapping("/{id}")
    public PropriedadeResponse atualizar(@PathVariable Long id, @RequestBody @Valid PropriedadeRequest request) {
        return useCase.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        useCase.excluir(id);
    }
}