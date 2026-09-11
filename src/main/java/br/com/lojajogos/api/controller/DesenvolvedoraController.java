package br.com.lojajogos.api.controller;

import br.com.lojajogos.api.dto.DesenvolvedoraRequest;
import br.com.lojajogos.api.dto.DesenvolvedoraResponse;
import br.com.lojajogos.api.mapper.DesenvolvedoraMapper;
import br.com.lojajogos.application.DesenvolvedoraService;
import br.com.lojajogos.domain.Desenvolvedora;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/desenvolvedoras")
public class DesenvolvedoraController {

    private final DesenvolvedoraService service;
    private final DesenvolvedoraMapper mapper;

    public DesenvolvedoraController(
        DesenvolvedoraService service,
        DesenvolvedoraMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @PostMapping
    public ResponseEntity<DesenvolvedoraResponse> cadastrar(
        @Valid @RequestBody DesenvolvedoraRequest request) {

        Desenvolvedora desenvolvedora = mapper.toEntity(request);

        Desenvolvedora cadastrado = service.cadastrar(desenvolvedora);

        URI location = URI.create(
            "/api/desenvolvedoras/" + cadastrado.getId());

        return ResponseEntity.created(location)
            .body(mapper.toResponse(cadastrado));
    }

    @GetMapping("/{id}")
    public DesenvolvedoraResponse buscarPorId(@PathVariable Long id) {
        return mapper.toResponse(service.buscarPorId(id));
    }

    @GetMapping
    public List<DesenvolvedoraResponse> listar() {
        return service.listar()
            .stream()
            .map(mapper::toResponse)
            .toList();
    }
}
