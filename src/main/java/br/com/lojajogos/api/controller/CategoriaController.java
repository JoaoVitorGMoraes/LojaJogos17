package br.com.lojajogos.api.controller;

import br.com.lojajogos.api.dto.CategoriaRequest;
import br.com.lojajogos.api.dto.CategoriaResponse;
import br.com.lojajogos.api.mapper.CategoriaMapper;
import br.com.lojajogos.application.CategoriaService;
import br.com.lojajogos.domain.Categoria;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {

    private final CategoriaService service;
    private final CategoriaMapper mapper;

    public CategoriaController(
        CategoriaService service,
        CategoriaMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @PostMapping
    public ResponseEntity<CategoriaResponse> cadastrar(
        @Valid @RequestBody CategoriaRequest request) {

        Categoria cadastrado = service.cadastrar(request.nome());

        URI location = URI.create(
            "/api/categorias/" + cadastrado.getId());

        return ResponseEntity.created(location)
            .body(mapper.toResponse(cadastrado));
    }

    @GetMapping("/{id}")
    public CategoriaResponse buscarPorId(@PathVariable Long id) {
        return mapper.toResponse(service.buscarPorId(id));
    }

    @GetMapping
    public List<CategoriaResponse> listar() {
        return service.listar()
            .stream()
            .map(mapper::toResponse)
            .toList();
    }
}
