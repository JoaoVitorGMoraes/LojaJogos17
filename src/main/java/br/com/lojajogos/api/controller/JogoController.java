package br.com.lojajogos.api.controller;

import br.com.lojajogos.api.dto.JogoRequest;
import br.com.lojajogos.api.dto.JogoResponse;
import br.com.lojajogos.api.mapper.JogoMapper;
import br.com.lojajogos.application.JogoService;
import br.com.lojajogos.domain.Jogo;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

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
    public List<JogoResponse> listar() {
        return service.listar()
            .stream()
            .map(mapper::toResponse)
            .toList();
    }
}
