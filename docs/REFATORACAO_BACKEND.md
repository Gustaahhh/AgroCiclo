# Refatoração do back-end — AgroCiclo

Base: `guia_referencia_back_agrociclo.md`. Estrutura de pastas preservada (`Config`, `Controller`, `DTO`, `Entity`, `Repository`, `Service`). Nenhuma funcionalidade, rota, regra de negócio, migration (Flyway) ou tela foi alterada.

## O que mudou

| Camada | Antes | Depois |
|---|---|---|
| Entity | `@Data`, campos `public` | `@Getter` `@Setter` `@NoArgsConstructor`, campos `private` (colunas e tipos iguais, por causa do `ddl-auto=validate`) |
| DTO | classes `FazendaRequest` / `FazendaResponse` | `record Request` / `record Response` (ex.: `FazendaDTO.Request`) |
| Repository | `findAllByFazendaFazendaId` | `findByFazenda_FazendaId` (idem `existsBy...`, `...AndFazenda_FazendaId`) |
| Service | `converterParaResponse`, `aplicarRequestNaEntidade`, `buscarEntidadePorId`, `deletar` | `toResponse`, `aplicarRequest`, `buscarEntidade`, `excluir` |
| Service (ordem) | métodos públicos primeiro | `buscarEntidade`, `toResponse`, `aplicarRequest`, depois `cadastrar`, `listar`, `buscarPorId`, `atualizar`, `excluir` |
| Controller | `deletar` | `excluir`; ordem POST, GET, GET/{id}, PUT, DELETE; URLs mantidas |
| Usuario | `podeAutenticar()` e `primeiraFazendaPendente()` dentro da entidade | métodos estáticos em `ContextoUsuario` (entidade só com dados) |

## Mantido de propósito
- URLs atuais (`/api/x`, `/x`, `/atualizar/{id}`, `/deletar/{id}`): o front depende delas.
- Paginação (`pagina`, `tamanho`), `@PreAuthorize`, auditoria e `bloquear` (bloqueio transacional previsto na Parte II).
- `atualizar` e `excluir` só existem nos módulos que já tinham.

## DTOs que continuam como classe `@Data` (renomeados para `Request`/`Response`)
`CustoDTO`, `RelatorioDTO` (listas inicializadas e preenchidas aos poucos), `FluxoCaixaDTO.Response`, `ItemEstoqueDTO.Response`, `AlertaDTO.EnvioResponse` (preenchidos por setters ao longo do service) e `MovimentacaoEstoqueDTO.Response` (o valor de origem é ocultado para quem não é proprietário depois de montado).

## Como validar
O ambiente da refatoração não tinha Maven/rede. Foi verificado só: sintaxe com `javac` e ausência de getters/setters antigos sobre DTOs. Rode:

    ./mvnw clean test

Depois teste no navegador: cadastro de proprietário, fazenda, cargo, funcionário, usuário e um fluxo de estoque/financeiro.
