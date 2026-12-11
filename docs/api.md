# API REST do LocaVeic

Base: `/api`. Formato: JSON em `snake_case`. Datas: `yyyy-MM-dd`; data e hora: `yyyy-MM-ddTHH:mm:ss`.
Todas as rotas exigem `Authorization: Bearer <token>`, exceto `POST /auth/login` e `GET /health`.

Perfis: **AT** = atendente, **GE** = gestor, **AD** = administrador. "Todos" = qualquer usuário autenticado.

## Erros

```json
{ "erro": "Regra de negócio", "mensagem": "O período final não pode ser anterior ao inicial.", "status": 400, "timestamp": "2026-12-09T10:00:00" }
```

| Status | Quando |
| --- | --- |
| 400 | Regra de negócio violada ou dado inválido |
| 401 | Sem token, token inválido ou expirado, usuário desativado |
| 403 | Perfil sem permissão |
| 404 | Registro inexistente |
| 409 | Conflito (veículo já reservado, documento ou placa duplicados) |

## Autenticação

| Método e rota | Perfis | Descrição |
| --- | --- | --- |
| `POST /auth/login` | público | Corpo `{ login, senha }`. Resposta `{ token, usuario }` |
| `GET /auth/me` | Todos | Usuário da sessão |
| `GET /health` | público | `{ status: "ok" }` |

## Cadastros

| Método e rota | Perfis | Descrição |
| --- | --- | --- |
| `GET /usuarios` | AD | Lista usuários |
| `POST /usuarios` | AD | `{ nome, login, senha, perfil, filial_id? }` |
| `PUT /usuarios/{id}` | AD | Mesmos campos; senha opcional (vazia mantém a atual) |
| `PATCH /usuarios/{id}/ativo` | AD | `{ ativo }`. Desativar impede o login e preserva o histórico |
| `GET /filiais?apenas_ativas=` | Todos | Lista filiais |
| `POST /filiais`, `PUT /filiais/{id}` | AD | `{ nome, endereco, cidade }` |
| `PATCH /filiais/{id}/ativo` | AD | `{ ativo }` |
| `GET /veiculos?filial_id=&status=&categoria=` | Todos | Lista a frota |
| `GET /veiculos/disponiveis?categoria=&inicio=&fim=&filial_id=` | Todos | Livres no período, fora de manutenção e sem contrato ativo sobreposto |
| `POST /veiculos` | AD, AT | `{ filial_id, placa, modelo, categoria }` |
| `PUT /veiculos/{id}` | AD | Mesmos campos |
| `POST /veiculos/{id}/concluir-manutencao` | GE, AD | `EM_MANUTENCAO` → `DISPONIVEL` |
| `GET /clientes?busca=`, `GET /clientes/{id}` | Todos | Consulta por nome ou documento |
| `POST /clientes`, `PUT /clientes/{id}` | AT | `{ nome, documento, telefone, email? }` |
| `GET /condutores?cliente_id=` | Todos | Lista condutores |
| `POST /condutores`, `PUT /condutores/{id}` | AT | `{ cliente_id, nome, categoria_cnh, numero_registro_cnh, data_validade_cnh, data_primeira_habilitacao, data_nascimento }` |
| `GET /tarifas` | Todos | Lista tarifas |
| `POST /tarifas`, `PUT /tarifas/{id}` | GE, AD | `{ categoria_veiculo, valor_diaria, vigencia_inicio, vigencia_fim }`. 409 se a vigência se sobrepõe a outra ativa da categoria |
| `PATCH /tarifas/{id}/ativo` | GE, AD | `{ ativo }` |
| `GET /parametros` | Todos | Lista versões (ativas e histórico) |
| `POST /parametros` | GE, AD | `{ categoria_veiculo, categoria_cnh_exigida, idade_minima, tempo_minimo_habilitacao_meses }`. Cria nova versão ativa e desativa a anterior |

## Orçamentos

| Método e rota | Perfis | Descrição |
| --- | --- | --- |
| `GET /orcamentos?status=&condutor_id=` | Todos | Lista (expira os pendentes vencidos antes de responder) |
| `GET /orcamentos/{id}` | Todos | Detalhe com `motivos_reprovacao` e `contrato_id` |
| `POST /orcamentos` | AT | `{ condutor_id, categoria_veiculo, periodo_inicio, periodo_fim, filial_retirada_id, filial_devolucao_id, historico_declarado? }` |
| `POST /orcamentos/{id}/aprovar` | AT | Bloqueado se o condutor foi reprovado ou o orçamento expirou |
| `POST /orcamentos/{id}/reprovar` | AT | O cliente recusou |

Resposta de `POST /orcamentos`: inclui `quantidade_diarias`, `valor_diaria_aplicada`, `valor_estimado`,
`resultado_elegibilidade`, `exige_seguro_caucao`, `status` (`PENDENTE`) e `data_validade` (emissão + 7 dias).

## Contratos, vistorias e fotos

| Método e rota | Perfis | Descrição |
| --- | --- | --- |
| `GET /contratos?status=&cliente_id=` | Todos | Lista |
| `GET /contratos/{id}` | Todos | Detalhe |
| `POST /contratos` | AT | `{ orcamento_id, veiculo_id }`. Exige orçamento `APROVADO`, mesma categoria, veículo fora de manutenção e sem conflito de período |
| `POST /contratos/{id}/cancelar` | GE, AD | Só `ATIVO` e antes da retirada; libera o veículo |
| `POST /arquivos` | Todos | `multipart/form-data`, campo `arquivo` (JPG, PNG ou WEBP até 5 MB). Resposta `{ url }` |
| `GET /arquivos/{nome}` | Todos | Imagem (exige token) |
| `GET /vistorias?contrato_id=` | Todos | Vistorias do contrato, com `fotos` |
| `GET /vistorias/{id}` | Todos | Detalhe |
| `POST /vistorias` | AT | Veja abaixo. **Não existe PUT nem DELETE** |

`POST /vistorias`:

```json
{
  "contrato_id": 1,
  "tipo": "DEVOLUCAO",
  "quilometragem": 10500,
  "nivel_combustivel": "1/2",
  "observacoes_avarias": "Amassado na porta traseira",
  "filial_devolucao_efetiva_id": 2,
  "fotos": ["/api/arquivos/<uuid>.jpg"]
}
```

`nivel_combustivel`: `VAZIO`, `1/4`, `1/2`, `3/4` ou `CHEIO`. `filial_devolucao_efetiva_id` é obrigatório na
devolução. Resposta (`201`):

```json
{
  "vistoria": { "id": 2, "tipo": "DEVOLUCAO", "fotos": ["..."] },
  "divergencias": [
    { "tipo": "KM_EXCEDENTE", "descricao": "100 km acima da franquia de 400 km (500 km rodados).", "valor": 150.00, "gera_cobranca": true },
    { "tipo": "AVARIA", "descricao": "Avaria registrada na devolução: ...", "valor": null, "gera_cobranca": true }
  ],
  "cobrancas": [ { "id": 1, "tipo_divergencia": "KM_EXCEDENTE", "status": "GERADA", "valor": 150.00 } ],
  "status_veiculo": "EM_MANUTENCAO",
  "status_contrato": "FINALIZADO"
}
```

## Financeiro e indicadores

| Método e rota | Perfis | Descrição |
| --- | --- | --- |
| `GET /cobrancas?status=&contrato_id=` | GE, AD | Cobranças adicionais |
| `POST /cobrancas/{id}/aprovar` | GE, AD | `{ valor }` para cobrança `PENDENTE_AVALIACAO`. Grava usuário e data da aprovação e gera a cobrança |
| `GET /pagamentos?contrato_id=&status=` | Todos | Lista pagamentos |
| `POST /pagamentos` | Todos | `{ contrato_id, valor }`. Nasce `PENDENTE`, sem usuário de confirmação nem data |
| `POST /pagamentos/{id}/confirmar` | GE, AD | Grava usuário e data e passa a `CONFIRMADO` |
| `GET /financeiro/contratos?cliente_id=` | Todos | Situação financeira por contrato |
| `GET /financeiro/contratos/{id}` | Todos | Valor, cobranças, pagamentos e saldo (`valor + cobranças geradas − pagamentos confirmados`) |
| `GET /painel?filial_id=&inicio=&fim=` | GE, AD | Veículos por situação, taxa de ocupação e faturamento confirmado. Sem período: do dia 1 do mês até hoje |
