# Roteiro de apresentação — Loja de Jogos (aulas 08 a 17)

Para cada aula: **o que mostrar**, **o que falar** e uma **mudança ao vivo**, para provar que você entende o código.
Depois de cada mudança ao vivo, **desfaça** antes de seguir (Ctrl+Z ou `git checkout -- arquivo`).

---

## 0. Antes de começar (5 minutos antes)

1. PostgreSQL rodando (serviço `postgresql-x64-18`).
2. Suba a API no IntelliJ com o perfil `dev` e espere `Started LojaJogosApplication`.
3. Abra em abas: Swagger (http://localhost:8080/swagger-ui.html), Postman com a coleção importada, pgAdmin e o IntelliJ.
4. No Postman, rode **"Login do administrador e salvar JWT"** (pasta 02).
5. Feche o que não vai usar e aumente a fonte do IntelliJ (Ctrl + roda do mouse).

> Regra de ouro: **nunca erre a senha da conta `admin` de propósito** — ela bloqueia por 15 minutos.

---

## Abertura (1 minuto)

**Fale:** "A Loja de Jogos é uma API em Spring Boot que controla jogos, categorias, desenvolvedoras,
clientes, vendedores e vendas, com login por JWT e auditoria de segurança. O projeto está em camadas:
`api` (controladores e DTOs), `application` (regras e transações), `domain` (entidades),
`repository` (acesso ao banco) e `config` (segurança e documentação)."

**Mostre:** a árvore de pacotes em `src/main/java/br/com/lojajogos` e o `git log --oneline` (um commit e uma tag por aula).

---

## Aula 08 — API completa (CRUD, paginação e erros)

**Mostre no Swagger/Postman:**
- `PUT /api/jogos/{id}`, `PUT /api/jogos/{id}/status`, entradas e saídas de estoque, `DELETE`.
- `GET /api/jogos?descricao=aventura&page=0&size=2&sort=nome,asc` — a resposta vem em `conteudo`, `pagina`, `totalElementos`.
- Um erro: `GET /api/jogos/999999` → `404` no formato padrão (`ApiError`).

**Fale:** "A listagem não devolve tudo: é paginada e o tamanho máximo é 100 (`application.properties`).
A ordenação só aceita campos de uma lista branca, para ninguém ordenar por campos internos.
Todos os erros passam pelo `ApiExceptionHandler`, que padroniza a resposta."

**Mudança ao vivo — paginação:**
- No Postman, troque `size=20` por `size=1` e mostre `totalPaginas` aumentar.
- Tente `sort=desenvolvedora.nome,asc` → `400 Campo de ordenação inválido` (`JogoService.validarOrdenacao`).

---

## Aula 09 — Documentação com OpenAPI (Swagger)

**Mostre:** a página do Swagger, as tags (Jogos, Categorias, Vendas...), um endpoint aberto com os códigos de resposta.

**Fale:** "A documentação é gerada a partir do código com as anotações `@Operation`, `@ApiResponse` e `@Schema`.
Em produção ela fica desligada (`application-prod.properties`)."

**Mudança ao vivo — a parte de cima do Swagger:**
1. Abra `src/main/java/br/com/lojajogos/config/OpenApiConfig.java`.
2. Troque o `.title("Loja de Jogos API")` por, por exemplo, `.title("Loja de Jogos do João - API")`
   e altere o texto do `.description(...)` e a `.version("1.0.0")` para `"1.1.0"`.
3. Reinicie a aplicação e recarregue o Swagger: o **título, a descrição e a versão no topo da página mudam**.
4. Pergunta bônus que você pode antecipar: "e os testes?" → rode `OpenApiDocumentationTest`: ele **falha**,
   porque confere o título. Mostre a linha `jsonPath("$.info.title").value("Loja de Jogos API")` e explique
   que o teste protege o contrato da API. Ajuste o teste para o novo título (ou desfaça a mudança).

**Outra mudança simples:** mude o `summary` de um `@Operation` no `JogoController` (ex.: "Cadastrar jogo" → "Cadastrar novo jogo") e mostre no Swagger.

---

## Aula 10 — Pessoas, clientes, colaboradores e vendas

**Mostre no Postman (pasta 09):** cadastrar pessoa → cliente → pessoa do vendedor → colaborador →
abrir venda → adicionar item → finalizar. Depois `GET /api/jogos/{id}` mostrando o estoque menor.

**Fale:**
- "Cliente e Colaborador **não herdam** de Pessoa: eles **referenciam** Pessoa (composição). Assim a mesma pessoa pode ser cliente e vendedora sem repetir CPF."
- "O item da venda guarda o **preço do momento** (`valorUnitario`). Se o preço do jogo mudar depois, o total da venda antiga não muda."
- "Finalizar a venda baixa o estoque de todos os itens **na mesma transação**: ou tudo dá certo, ou nada é gravado."
- "CPF e CNPJ têm o dígito verificador conferido (`DocumentoFiscal`)."

**Mudanças ao vivo:**
- Cadastrar pessoa com CPF `12345678900` → `400 CPF inválido`.
- Tentar abrir venda com um colaborador `ESTOQUISTA` → `400 Colaborador não possui função habilitada para vender`.
  Mostre a regra em `VendaService.validarParticipantes`. Se o professor pedir, inclua `FuncaoColaborador.ESTOQUISTA`
  na condição, reinicie e mostre que passa a vender (depois desfaça).

---

## Aula 11 — Concorrência de estoque

**Mostre:** `VendaService.finalizar` e `JogoService.retirarEstoque` (linha do `entityManager.refresh(..., PESSIMISTIC_WRITE)`).
Rode o teste `VendaConcorrenciaTest` no IntelliJ (botão ▶ ao lado da classe).

**Fale:** "Duas vendas de 4 unidades disputam um jogo com 5 em estoque, ao mesmo tempo. O banco faz `SELECT ... FOR UPDATE`:
a segunda transação espera a primeira terminar e já lê o saldo atualizado. Resultado: só uma venda finaliza e o saldo fica 1, nunca negativo.
Os jogos são bloqueados em ordem de ID para evitar deadlock."

**Mudança ao vivo (prova de que o lock importa):** comente a linha `entityManager.refresh(jogo, LockModeType.PESSIMISTIC_WRITE);`
dentro de `VendaService.finalizar` e rode o teste de novo — ele **falha** com `expected: <1> but was: <2>`:
as **duas** vendas foram finalizadas, vendendo 8 unidades de um jogo que só tinha 5.
Descomente e rode de novo: volta a passar. (Testado: sem o lock falhou 3 de 3 vezes.)

---

## Aula 12 — Autenticação (contas de acesso e BCrypt)

**Mostre:** no pgAdmin, `select login, senha_hash from conta_acesso;` — a senha está como `{bcrypt}$2a$...`, nunca em texto.
No Postman, `GET /api/contas-acesso/me`.

**Fale:** "Conta de acesso é separada da pessoa e do papel de vendedor. A senha é guardada com BCrypt, que é lento de propósito
e tem sal: duas senhas iguais geram hashes diferentes."

**Mudança ao vivo:** no Postman, remova o token (Authorization → No Auth) em `GET /api/jogos` → `401`.

---

## Aula 13 — JWT

**Mostre:** a resposta do login (`accessToken`, `tokenType: Bearer`). Para ver o que vai dentro do token
sem colá-lo em nenhum site, rode no PowerShell (troque `COLE_O_TOKEN` pelo token):

```powershell
$p = "COLE_O_TOKEN".Split('.')[1].Replace('-','+').Replace('_','/'); while ($p.Length % 4) { $p += '=' }; [Text.Encoding]::UTF8.GetString([Convert]::FromBase64String($p))
```

Aparecem `sub` (login), `iss`, `exp` (expiração), `sid` (sessão) e `perfis`.
Destaque: "o conteúdo do JWT é só codificado, **não é criptografado** — qualquer um lê. Por isso nunca vai senha dentro dele.
A segurança está na **assinatura**: ninguém consegue alterar o conteúdo sem a chave."

**Fale:** "O servidor não guarda sessão (stateless). O token é assinado com a chave `JWT_SECRET` do `.env`;
se alguém alterar um caractere, a assinatura não bate e a API responde 401. O token dura 30 minutos."

**Mudança ao vivo:** em `application.properties`, troque `app.security.jwt.expiration=PT30M` por `PT1M`,
reinicie, faça login e espere 1 minuto: a requisição seguinte dá `401`. Volte para `PT30M`.

---

## Aula 14 — Autorização por perfil

**Mostre:** `SecurityConfig` (regras `hasRole`). No Postman, pasta 02: "OPERADOR não pode criar outra conta" → `403`.

**Fale:** "**401** é 'não sei quem você é'; **403** é 'sei quem você é, mas você não pode'.
OPERADOR cadastra e vende; só ADMINISTRADOR exclui, cria contas, muda perfis e lê a auditoria.
O primeiro administrador é criado uma única vez pelo `.env` (`INITIAL_ADMIN_*`)."

**Mudança ao vivo:** com o token do operador, tente `DELETE /api/jogos/{id}` → `403`. Com o token do admin → `409`
(jogo já vendido não pode ser apagado — integridade histórica) ou `204` (jogo sem vendas).

---

## Aula 15 — Testes e cobertura

**Mostre:** com a aplicação parada, rode `.\mvnw clean verify` e abra `target/site/jacoco/index.html`.

**Fale:** "São 97 testes: de domínio (sem banco), de serviço com Mockito, de integração com o PostgreSQL e de API com MockMvc.
O JaCoCo **reprova o build** se a cobertura cair abaixo de 70% das linhas ou 40% dos desvios. Hoje está em ~81% e ~57%."

**Mudança ao vivo:** no `pom.xml`, troque `<jacoco.minimum.line.coverage>0.70</...>` por `0.95` e rode `.\mvnw verify`
→ o build falha com "coverage checks have not been met". Volte para `0.70`.

---

## Aula 16 — Refresh token e logout

**Mostre no Postman (pasta 02):** "Renovar o par de tokens" → 200; "Logout" → 204; "Refresh revogado deve falhar" → 401.

**Fale:** "O access token é curto; o refresh token renova a sessão sem pedir a senha. Cada refresh é usado **uma vez só**
(rotação). No banco fica só o **hash** do refresh token, então quem lê a tabela não consegue usar o token.
A sessão vence por inatividade (30 min) e por um limite absoluto (8 h)."

**Mudança ao vivo:** rode o mesmo refresh duas vezes seguidas → a segunda dá `401` (reuso detectado).

---

## Aula 17 — Bloqueio de tentativas e auditoria

**Mostre (com a conta do OPERADOR, nunca a admin):**
1. Login com senha errada 5 vezes → sempre `401 Login ou senha inválidos`.
2. 6ª tentativa com a **senha certa** → ainda `401` (está bloqueado por 15 min).
3. Login com um usuário que não existe → **a mesma** mensagem `401` (não dá para descobrir quem existe).
4. Com o token do admin: `GET /api/auditoria-seguranca?tipo=LOGIN_FALHA` → eventos sem login, senha ou token.
5. No pgAdmin: `select tipo, identificador_hash, ocorrido_em from evento_seguranca order by id desc;`
6. Abra `docs/aula-17-matriz-ameacas.md` e explique a escolha 5/15/15 para uma loja.

**Fale:** "BCrypt protege o banco vazado, mas não impede alguém de testar senhas direto no login — por isso o limite de tentativas.
O contador usa o **hash** do login, então o login não fica em texto no banco nem no log. O bloqueio é temporário para não virar
uma forma de travar a conta de um vendedor de propósito."

**Mudança ao vivo — política de bloqueio (sem mexer em Java):** no `.env`, acrescente
```
AUTH_MAX_FAILED_ATTEMPTS=3
AUTH_LOCK_DURATION=PT1M
```
reinicie a API e mostre que agora bloqueia na 3ª falha e libera em 1 minuto. Depois apague essas linhas.

**Atividade autônoma:** rode `ProtecaoAutenticacaoConcorrenciaTest` e explique: duas falhas simultâneas → contador 5 (não 4)
e um único evento de bloqueio, graças ao `SELECT ... FOR UPDATE` em `buscarParaAtualizacao`.

---

## Perguntas que o professor pode fazer

| Pergunta | Resposta curta |
|---|---|
| Por que DTO e não a entidade direto? | Para não expor campos internos e controlar o que entra e sai (ex.: a senha nunca volta na resposta). |
| Onde fica a transação? | Nos serviços (`@Transactional`); o controlador só recebe e responde. |
| Por que Liquibase e não `ddl-auto=update`? | O esquema fica versionado e reproduzível; o Hibernate só valida (`ddl-auto=validate`). |
| Diferença entre 401 e 403? | 401 = não autenticado; 403 = autenticado sem permissão. |
| E se dois vendedores venderem o último jogo ao mesmo tempo? | Lock pessimista: um espera o outro; só um vende (aula 11). |
| Onde está a chave do JWT? | No `.env` (`JWT_SECRET`), que não vai para o Git (`.gitignore`). |
| O bloqueio funciona com várias instâncias da API? | Sim, porque o contador está no banco; um `Map` em memória não funcionaria. |
| O que a auditoria **não** guarda? | Senha, token e o login em texto — só o hash do login. |

---

## Checklist final

- [ ] `INITIAL_ADMIN_ENABLED=false` depois da primeira execução.
- [ ] Todas as mudanças ao vivo desfeitas (`git status` sem arquivos modificados).
- [ ] Linhas `AUTH_*` de demonstração removidas do `.env`.
