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
import br.com.lojajogos.exception.ApiError;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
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

@Tag(name = "Jogos", description = "Cadastro, consulta e movimentação de estoque de jogos")
@RestController
@RequestMapping("/api/jogos")
public class JogoController {

    private final JogoService service;
    private final JogoMapper mapper;

    public JogoController(JogoService service, JogoMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @Operation(summary = "Cadastrar jogo",
            description = "Cria um jogo ativo associado a uma categoria e, opcionalmente, a uma desenvolvedora.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Jogo cadastrado"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Categoria ou desenvolvedora não encontrada",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Código já utilizado",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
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

    @Operation(summary = "Consultar jogo por ID",
            description = "Retorna a representação completa usada na visualização e na tela de alteração.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Jogo encontrado"),
            @ApiResponse(responseCode = "404", description = "Jogo não encontrado",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @GetMapping("/{id}")
    public JogoResponse buscarPorId(
            @Parameter(description = "Identificador do jogo", example = "1")
            @PathVariable Long id) {
        return mapper.toResponse(service.buscarPorId(id));
    }

    @Operation(summary = "Pesquisar jogos",
            description = "Combina filtros opcionais e executa paginação e ordenação no banco de dados.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pesquisa executada"),
            @ApiResponse(responseCode = "400", description = "Paginação ou ordenação inválida",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @GetMapping
    public PaginaResponse<JogoResponse> pesquisar(
            @Parameter(description = "Trecho da descrição", example = "corrida")
            @RequestParam(required = false) String descricao,
            @Parameter(description = "Status exato do jogo", example = "ATIVO")
            @RequestParam(required = false) Status status,
            @Parameter(description = "Identificador da categoria", example = "1")
            @RequestParam(required = false) Long categoriaId,
            @Parameter(description = "Identificador da desenvolvedora", example = "1")
            @RequestParam(required = false) Long desenvolvedoraId,
            @Parameter(description = "Quando verdadeiro, retorna jogos com saldo abaixo do mínimo",
                    example = "true")
            @RequestParam(required = false) Boolean abaixoEstoqueMinimo,
            @Parameter(description = "Parâmetros page, size e sort. A página começa em zero.")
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

    @Operation(summary = "Alterar jogo",
            description = "Altera descrição, preço, estoque mínimo, categoria e desenvolvedora. "
                    + "O saldo só muda pelos endpoints de estoque.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Jogo alterado"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Jogo, categoria ou desenvolvedora não encontrado",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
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

    @Operation(summary = "Ativar ou inativar jogo")
    @PutMapping("/{id}/status")
    public JogoResponse alterarStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusRequest request) {
        return mapper.toResponse(service.alterarStatus(id, request.status()));
    }

    @Operation(summary = "Registrar entrada de estoque",
            description = "Bloqueia o jogo e soma a quantidade ao saldo atual. Repetir a chamada repete o efeito.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Saldo atualizado"),
            @ApiResponse(responseCode = "400", description = "Quantidade inválida",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @PostMapping("/{id}/estoque/entradas")
    public JogoResponse receberEstoque(
            @PathVariable Long id,
            @Valid @RequestBody MovimentacaoEstoqueRequest request) {
        return mapper.toResponse(service.receberEstoque(id, request.quantidade()));
    }

    @Operation(summary = "Registrar saída de estoque",
            description = "Bloqueia o jogo e subtrai a quantidade sem permitir saldo negativo.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Saldo atualizado"),
            @ApiResponse(responseCode = "400", description = "Quantidade inválida ou saldo insuficiente",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @PostMapping("/{id}/estoque/saidas")
    public JogoResponse retirarEstoque(
            @PathVariable Long id,
            @Valid @RequestBody MovimentacaoEstoqueRequest request) {
        return mapper.toResponse(service.retirarEstoque(id, request.quantidade()));
    }

    @Operation(summary = "Excluir jogo")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Jogo excluído"),
            @ApiResponse(responseCode = "404", description = "Jogo não encontrado",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Jogo referenciado por outros registros",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
