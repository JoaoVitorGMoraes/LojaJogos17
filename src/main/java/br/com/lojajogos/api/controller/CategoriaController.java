package br.com.lojajogos.api.controller;

import br.com.lojajogos.api.dto.CategoriaAtualizacaoRequest;
import br.com.lojajogos.api.dto.CategoriaRequest;
import br.com.lojajogos.api.dto.CategoriaResponse;
import br.com.lojajogos.api.dto.PaginaResponse;
import br.com.lojajogos.api.dto.StatusRequest;
import br.com.lojajogos.api.mapper.CategoriaMapper;
import br.com.lojajogos.application.CategoriaService;
import br.com.lojajogos.domain.Categoria;
import br.com.lojajogos.domain.Status;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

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
        Categoria cadastrada = service.cadastrar(request.nome());
        URI location = URI.create("/api/categorias/" + cadastrada.getId());
        return ResponseEntity.created(location)
                .body(mapper.toResponse(cadastrada));
    }

    @GetMapping("/{id}")
    public CategoriaResponse buscarPorId(@PathVariable Long id) {
        return mapper.toResponse(service.buscarPorId(id));
    }

    @GetMapping
    public PaginaResponse<CategoriaResponse> pesquisar(
            @RequestParam(required = false) String nome,
            @RequestParam(required = false) Status status,
            @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.ASC)
            Pageable pageable) {
        return PaginaResponse.de(
                service.listar(nome, status, pageable),
                mapper::toResponse);
    }

    @PutMapping("/{id}")
    public CategoriaResponse alterar(
            @PathVariable Long id,
            @Valid @RequestBody CategoriaAtualizacaoRequest request) {
        return mapper.toResponse(service.alterar(id, request.nome()));
    }

    @PutMapping("/{id}/status")
    public CategoriaResponse alterarStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusRequest request) {
        return mapper.toResponse(service.alterarStatus(id, request.status()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
