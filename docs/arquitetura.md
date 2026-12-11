# Arquitetura do LocaVeic

## 1. Visão geral

Aplicação web em camadas, empacotada em **um único contêiner** (frontend e backend) mais um contêiner de banco:

```text
Navegador ──HTTP──▶ [ contêiner app ]                    [ contêiner db ]
                    ├─ frontend React (arquivos estáticos)
                    └─ backend Spring Boot ──JDBC──────▶  MySQL 8.4
                         └─ /data/uploads (volume: fotos de vistoria)
```

O Spring Boot serve as telas compiladas do React (`classpath:/static`, com fallback para `index.html` nas
rotas do React Router) e a API em `/api/**`. Em desenvolvimento, o Vite roda na porta 5173 e encaminha `/api`
para o backend.

## 2. Backend (`backend/src/main/java/com/locaveic`)

Fluxo de uma requisição: `controller` → `service` → `repository` → banco, sempre trafegando **DTOs** na borda.

| Pacote | Responsabilidade |
| --- | --- |
| `controller` | Rotas REST, validação (`@Valid`) e restrição de perfil (`@RequerPerfil`). Sem regra de negócio. |
| `service` | Casos de uso e transações. Devolvem DTOs (`Mapeador` converte entidade em resposta). |
| `service/regra` | Regras **puras**, sem Spring nem banco: `AvaliadorElegibilidade`, `CategoriaCnh`, `CalculoOrcamento`, `ComparadorVistorias`. São o alvo principal dos testes. |
| `repository` | Spring Data JPA. `VistoriaRepository` e `VistoriaFotoRepository` expõem só leitura e inserção. |
| `model` | Entidades JPA e enums, espelhando o dicionário de dados do relatório. |
| `dto` | Records de entrada (com Bean Validation) e de saída. |
| `security` | Token assinado, interceptor de autenticação e anotação `@RequerPerfil`. |
| `exception` | Exceções de domínio e `GlobalExceptionHandler`. |
| `config` | Rotas do frontend (SPA), CORS de desenvolvimento, carga inicial e parâmetros de cobrança. |

### Convenções de contrato

- JSON em `snake_case` (`periodo_inicio`, `filial_retirada_id`), configurado em `spring.jackson.property-naming-strategy`.
- Datas ISO: `yyyy-MM-dd` (data) e `yyyy-MM-ddTHH:mm:ss` (data e hora, sem fuso).
- Erros sempre no formato `{ "erro", "mensagem", "status", "timestamp" }`, com mensagem legível (Usabilidade.NF-04).
- Códigos: 400 regra de negócio ou dado inválido, 401 sem sessão, 403 perfil sem permissão, 404 inexistente,
  409 conflito (veículo reservado, valor duplicado).

## 3. Segurança

- **Autenticação (Segurança.NF-01):** `POST /api/auth/login` valida o hash BCrypt e devolve um token
  `base64(id:expiração).base64(HMAC-SHA256)`, com validade de 8 horas. O front envia
  `Authorization: Bearer <token>`. Não há sessão no servidor.
- **Interceptor:** `AuthInterceptor` roda em `/api/**` (exceto login e health), valida a assinatura, carrega o
  usuário **a cada requisição** e recusa usuário desativado. Desativar um usuário vale imediatamente.
- **Perfis (RN-06):** `@RequerPerfil` no método ou na classe. Sem a anotação, basta estar autenticado.
- **Dados pessoais (Segurança.NF-08):** senhas só como hash; fotos só são lidas com token; o segredo do token vem
  de `LOCAVEIC_SEGREDO`.

| Perfil | Pode |
| --- | --- |
| Atendente | Cadastrar clientes e condutores, solicitar e aprovar orçamentos, gerar contratos, registrar vistorias e pagamentos, cadastrar veículos |
| Gestor | Painel, avaliar avarias, confirmar pagamentos, cancelar contratos, concluir manutenção, manter tarifas e parâmetros |
| Administrador | Tudo do gestor, mais usuários, filiais e edição de veículos |

## 4. Regras de negócio no código

| Regra do relatório | Onde está |
| --- | --- |
| RN-01 Elegibilidade (CNH vigente e compatível, idade e tempo mínimos) | `AvaliadorElegibilidade`, `CategoriaCnh`, chamados por `OrcamentoService.criar` |
| RN-02 Pagamento nasce pendente; só gestor/administrador confirma | `PagamentoService`, `@RequerPerfil` em `PagamentoController.confirmar` |
| RN-03 Veículo exclusivo no período | `ContratoRepository.contarConflitos` (usado em `ContratoService.criar`) e `VeiculoRepository.disponiveis` |
| RN-04 Avaria pendente deixa o veículo em manutenção | `VistoriaService.devolucao` e bloqueio em `ContratoService.criar` |
| RN-05 Vistoria imutável | `@Immutable` nas entidades, repositórios sem update/delete e sem rotas PUT/DELETE |
| RN-06 Restrição por perfil | `@RequerPerfil` + `AuthInterceptor` |
| RN-07 `valor_estimado = diárias × diária aplicada` | `CalculoOrcamento`; tarifa e parâmetro ficam gravados no orçamento (snapshot) |
| RN-08 Divergências e cobranças | `ComparadorVistorias`, `VistoriaService`, `CobrancaService` |
| RN-09 Validade de 7 dias; só pendentes expiram | `OrcamentoService` (`@Scheduled` a cada minuto e verificação na leitura) |
| RN-10 Maior risco (até 5 anos de habilitação, inclusive) | `AvaliadorElegibilidade` → `exige_seguro_caucao` |
| NF-02 Bloqueio de contrato para condutor reprovado | `OrcamentoService.aprovar` e `ContratoService.validarOrcamento` |

### Orçamento

`POST /api/orcamentos` avalia o condutor com o parâmetro ativo da categoria e calcula o valor com a tarifa
vigente. Datas iguais contam 1 diária (mínimo de 1). O orçamento nasce `PENDENTE`, mesmo quando o condutor é
reprovado: nesse caso a aprovação é bloqueada com os motivos. Estados: `PENDENTE → APROVADO → CONVERTIDO`, ou
`REPROVADO` / `EXPIRADO`.

### Vistorias e cobranças

- **Retirada:** exige veículo fora de manutenção, grava `data_retirada` (se vazia) e põe o veículo em `ALUGADO`.
- **Devolução:** exige retirada registrada e a filial efetiva; compara com a última retirada, cria as cobranças,
  move o veículo para a filial efetiva (`DISPONIVEL` ou `EM_MANUTENCAO` se houver avaria nova) e finaliza o contrato.
- **Divergências:** quilometragem acima da franquia e combustível abaixo do nível da retirada geram cobrança
  `GERADA` com valor; avaria nova gera cobrança `PENDENTE_AVALIACAO` sem valor. O gestor ou administrador
  aprova o valor, e o sistema grava quem aprovou e quando.
- **Parâmetros de cobrança** (variáveis de ambiente): `COBRANCA_FRANQUIA_KM_DIARIA` (200), `COBRANCA_VALOR_KM` (1,50)
  e `COBRANCA_VALOR_QUARTO_TANQUE` (40,00). Valor 0 desativa a cobrança: a divergência é apontada sem valor.
- Não há restrição de uma vistoria por tipo e por contrato; o contrato deixa de aceitar vistorias ao ser finalizado.

## 5. Persistência

- Hibernate com `ddl-auto=update` cria e ajusta as tabelas descritas no dicionário de dados.
- `spring.jpa.open-in-view=false`: o mapeamento para DTO acontece dentro das transações dos services.
- Chaves primárias `Long` (coluna `BIGINT`). Valores monetários `DECIMAL(10,2)`.
- Nível de combustível gravado como `VAZIO`, `1/4`, `1/2`, `3/4` ou `CHEIO` (cabe em `VARCHAR(10)`).
- Cliente só é alcançado por `Orcamento → Condutor → Cliente`.

## 6. Frontend (`frontend/src`)

| Pasta | Conteúdo |
| --- | --- |
| `pages` | Uma tela por rota (login, painel, clientes, orçamentos, contratos, vistoria, financeiro...) |
| `components` | Layout com menu por perfil, `RotaProtegida`, `Badge`, `Alerta`, upload e exibição de fotos |
| `context` | `AuthContext` (sessão e `temPerfil`) |
| `hooks` | `useCarregar` (leitura com estados de carregamento e erro) |
| `services` | `api.js` (HTTP, token, erros) e `formato.js` (moeda, datas, cores de situação) |

O visual segue o Quadro 2 do relatório: azul `#2563EB` como cor principal, menu lateral em azul-marinho,
cartões brancos arredondados e etiquetas coloridas de situação (verde, âmbar, laranja, vermelho).
Mensagens de rejeição da API aparecem em caixa vermelha, sem detalhes técnicos.

## 7. Docker

`Dockerfile` em três etapas: (1) `node` compila o React; (2) `maven` copia o resultado para
`src/main/resources/static` e gera `locaveic.jar`; (3) `eclipse-temurin:21-jre` executa o jar com usuário sem
privilégios. O `docker-compose.yml` sobe `db` (com healthcheck) e `app` (que só inicia com o banco saudável).

## 8. Limitações conhecidas

- A autenticação usa token assinado próprio, sem `spring-boot-starter-security` (só o BCrypt do
  `spring-security-crypto`). Não há refresh de token nem revogação antes da expiração.
- `ddl-auto=update` não substitui migrações versionadas (Flyway ou Liquibase) em produção.
- Não há teste de integração com banco; os testes automatizados cobrem as regras puras e os serviços do frontend.
- Valores de franquia e de cobrança não estavam no dicionário de dados e foram parametrizados por variável de ambiente.
