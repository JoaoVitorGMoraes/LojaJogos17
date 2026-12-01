# Aula 17 — Matriz de ameaças da Loja de Jogos

Projeto: **Loja de Jogos** (API Spring Boot de jogos, categorias, desenvolvedoras, clientes e vendas).

## Política de bloqueio escolhida

| Parâmetro | Valor | Variável de ambiente |
|---|---|---|
| Falhas para bloquear | 5 | `AUTH_MAX_FAILED_ATTEMPTS` |
| Janela de observação | 15 minutos | `AUTH_FAILURE_WINDOW=PT15M` |
| Duração do bloqueio | 15 minutos | `AUTH_LOCK_DURATION=PT15M` |

### Por que esses valores para uma loja de jogos?

- **Quem usa a API são funcionários da loja** (perfis OPERADOR e ADMINISTRADOR), não o público.
  São poucas contas, que digitam a senha várias vezes ao dia no balcão. Cinco tentativas dão margem
  para erros normais de digitação (teclado trocado, Caps Lock) sem travar o atendimento.
- **Cinco falhas a cada 15 minutos** limitam um ataque de força bruta a no máximo 20 tentativas por
  hora por conta, o que torna inviável adivinhar uma senha forte.
- **Bloqueio de 15 minutos, e não permanente:** um bloqueio longo permitiria que alguém travasse de
  propósito a conta de um vendedor e parasse as vendas da loja (negação de serviço por lockout).
  Quinze minutos é curto o bastante para o funcionário voltar a trabalhar e longo o bastante para
  atrapalhar um robô.
- **Janela igual ao bloqueio:** simplifica a explicação para a equipe ("errou 5 vezes em 15 minutos,
  espera 15 minutos").

## Matriz ameaça × controle

| Ameaça do projeto | Controle implementado | Evidência de teste | Risco residual |
|---|---|---|---|
| Força bruta contra a conta de um vendedor | Contador persistente por hash do login, bloqueio após 5 falhas | `ProtecaoAutenticacaoApiTest.deveBloquearTemporariamenteDepoisDeCincoFalhas` | Atacante paciente ainda tenta ~20 senhas/hora |
| Credential stuffing (senhas vazadas de outros sites) | Mesmo bloqueio por login + BCrypt nas senhas | `ProtecaoAutenticacaoApiTest.deveBloquearTemporariamenteDepoisDeCincoFalhas` | Senha reutilizada e correta passa na 1ª tentativa; MFA resolveria |
| Password spraying (uma senha comum em todas as contas) | Bloqueio por login não detecta; auditoria registra falhas de vários logins | Consulta em `/api/auditoria-seguranca` | Não há limite por IP; precisa de alerta sobre muitas falhas distintas |
| Enumeração de contas | Resposta `401` genérica para conta inexistente, senha errada e conta bloqueada | `ProtecaoAutenticacaoApiTest.respostaDeveSerGenericaParaLoginDesconhecido` | Diferença de tempo de resposta ainda pode vazar informação |
| Lockout usado para parar a loja (DoS) | Bloqueio temporário de 15 min, liberação automática | `ProtecaoAutenticacaoTest.deveLiberarAoAtingirOFimDoBloqueio` (`Instant` fixo) | Atacante pode repetir o bloqueio a cada 15 min; ADMINISTRADOR precisa monitorar |
| Falhas simultâneas perdendo contagem | `SELECT ... FOR UPDATE` (lock pessimista) + upsert `on conflict do nothing` | `ProtecaoAutenticacaoConcorrenciaTest` (2 falhas paralelas → 5, um único evento de bloqueio) | Várias instâncias da API dependem do mesmo banco |
| Vazamento de senha/token pela auditoria | Eventos guardam só hash SHA-256 do login, tipo, conta e origem | `ProtecaoAutenticacaoTest.eventoNaoDeveAceitarIdentificadorForaDoFormatoHash`; consulta não expõe o hash (`somenteAdministradorDeveConsultarAuditoria`) | Hash de login comum pode ser testado por dicionário |
| Log injection (CR/LF no login) | Login nunca é gravado em texto; só o hash; origem com CR/LF é rejeitada | `ProtecaoAutenticacaoTest.eventoNaoDeveAceitarQuebraDeLinhaNaOrigem` | — |
| Operador lendo a auditoria | `/api/auditoria-seguranca` exige ADMINISTRADOR (`403` para OPERADOR) | `ProtecaoAutenticacaoApiTest.somenteAdministradorDeveConsultarAuditoria` | Administrador malicioso continua com acesso total |
| Tabela de proteção crescendo sem limite | Uma linha por hash de login tentado | — | Falta rotina de retenção (ver extensão da atividade autônoma) |

## Atividade autônoma (seção 33)

Implementada em `src/test/java/br/com/lojajogos/application/ProtecaoAutenticacaoConcorrenciaTest.java`:

1. registra três falhas para um login;
2. dispara duas threads, cada uma em sua própria transação, registrando uma falha ao mesmo tempo;
3. confirma `falhas_consecutivas = 5` (e não 4);
4. confirma um único evento `BLOQUEIO_TEMPORARIO_ATIVADO`.

**Papel do lock:** `buscarParaAtualizacao` faz `SELECT ... FOR UPDATE`. A segunda transação espera a
primeira confirmar e então lê o valor já atualizado (4), gravando 5. Sem o lock, as duas leriam 3,
gravariam 4 e uma falha seria perdida — e o bloqueio seria ativado mais tarde do que deveria.

**Extensão (retenção):** uma rotina agendada poderia apagar linhas de `protecao_autenticacao` sem
falhas e sem bloqueio há mais de, por exemplo, 30 dias. Os registros de `evento_seguranca` ficariam
preservados pelo prazo definido pela política de auditoria da loja, pois são evidência de incidentes.
