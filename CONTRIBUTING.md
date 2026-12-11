# Como contribuir

## Fluxo

1. Crie uma branch a partir da principal: `git checkout -b feature/nome-curto`.
2. Faça mudanças pequenas e coesas. Regra de negócio nova entra primeiro em `service/regra` (classe pura) com teste.
3. Rode os testes (`mvn test` e `npm test`) e confirme que `docker compose up --build` continua funcionando.
4. Atualize `docs/api.md` quando mudar um endpoint e `docs/arquitetura.md` quando mudar uma regra.
5. Abra o pull request descrevendo o que mudou e por quê.

## Convenções

- **Backend:** controllers só recebem e devolvem DTOs e aplicam `@RequerPerfil`; as regras ficam nos services;
  entidades nunca saem na API. Mensagens de erro em português, claras para o usuário final.
- **Banco:** campos de situação usam valores em maiúsculas, sem acento e com sublinhado (`EM_MANUTENCAO`).
  Vistorias nunca são editadas nem excluídas.
- **Frontend:** chamadas à API somente por `services/api.js`; campos JSON em `snake_case`; telas devem funcionar
  em celular e desktop; cores de situação em `services/formato.js`.
- **Commits:** mensagens curtas no imperativo (`Adiciona bloqueio de contrato para condutor reprovado`).
