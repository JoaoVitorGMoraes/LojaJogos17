package br.com.lojajogos.api.controller;

import br.com.lojajogos.api.dto.JogoAtualizacaoRequest;
import br.com.lojajogos.api.dto.JogoRequest;
import br.com.lojajogos.api.dto.JogoResponse;
import br.com.lojajogos.api.dto.MovimentacaoEstoqueRequest;
import br.com.lojajogos.api.dto.PaginaResponse;
import br.com.lojajogos.api.dto.StatusRequest;
import br.com.lojajogos.api.mapper.JogoMapper;
import br.com.lojajogos.application.JogoService;
import br.com.lojajogos.domain.Jogo;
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
@RequestMapping("/api/jogos")
public class JogoController {

    private final JogoService service;
    private final JogoMapper mapper;

    public JogoController(JogoService service, JogoMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @PostMapping
    public ResponseEntity<JogoResponse> cadastrar(
            @Valid @RequestBody JogoRequest request) {
        Jogo jogo = mapper.toEntity(request);
        Jogo cadastrado = service.cadastrar(
                jogo,
                request.categoriaId(),
                request.desenvolvedoraId());
        URI location = URI.create("/api/jogos/" + cadastrado.getId());
        return ResponseEntity.created(location)
                .body(mapper.toResponse(cadastrado));
    }

    @GetMapping("/{id}")
    public JogoResponse buscarPorId(@PathVariable Long id) {
        return mapper.toResponse(service.buscarPorId(id));
    }

    @GetMapping
    public PaginaResponse<JogoResponse> pesquisar(
            @RequestParam(required = false) String descricao,
            @RequestParam(required = false) Status status,
            @RequestParam(required = false) Long categoriaId,
            @RequestParam(required = false) Long desenvolvedoraId,
            @RequestParam(required = false) Boolean abaixoEstoqueMinimo,
            @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.ASC)
            Pageable pageable) {
        return PaginaResponse.de(
                service.listar(
                        descricao,
                        status,
                        categoriaId,
                        desenvolvedoraId,
                        abaixoEstoqueMinimo,
                        pageable),
                mapper::toResponse);
    }

    @PutMapping("/{id}")
    public JogoResponse alterar(
            @PathVariable Long id,
            @Valid @RequestBody JogoAtualizacaoRequest request) {
        return mapper.toResponse(service.alterar(
                id,
                request.descricao(),
                request.valorUnitario(),
                request.estoqueMinimo(),
                request.categoriaId(),
                request.desenvolvedoraId()));
    }

    @PutMapping("/{id}/status")
    public JogoResponse alterarStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusRequest request) {
        return mapper.toResponse(service.alterarStatus(id, request.status()));
    }

    @PostMapping("/{id}/estoque/entradas")
    public JogoResponse receberEstoque(
            @PathVariable Long id,
            @Valid @RequestBody MovimentacaoEstoqueRequest request) {
        return mapper.toResponse(service.receberEstoque(id, request.quantidade()));
    }

    @PostMapping("/{id}/estoque/saidas")
    public JogoResponse retirarEstoque(
            @PathVariable Long id,
            @Valid @RequestBody MovimentacaoEstoqueRequest request) {
        return mapper.toResponse(service.retirarEstoque(id, request.quantidade()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
