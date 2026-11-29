# Guia de continuidade — Ouvidoria do Campus

Este guia ajuda a equipe a continuar o desenvolvimento mantendo o mesmo escopo, tecnologias e forma de trabalho. Consulte também o [briefing](BRIEFING.pt-BR.md), o [contrato atual da API](BACKEND_SUPABASE_CONTRACT_DRAFT.pt-BR.md) e o [resumo de continuidade](RESUMO_CONTINUIDADE_BACKEND.pt-BR.md).

## Objetivo e escopo

O sistema recebe relatos de problemas de infraestrutura do campus e permite que a equipe acompanhe e organize os chamados. O MVP deve priorizar:

1. abertura e armazenamento de relatos;
2. listagem e organização da fila da secretaria;
3. filtros por status, tipo e prioridade;
4. atualização de status e resposta curta;
5. acompanhamento pelo reclamante;
6. sugestões de classificação/prioridade da IA, sempre revisadas por uma pessoa.

Status do chamado: `recebido`, `em andamento` e `resolvido`.

Não acrescentem funcionalidades fora do MVP sem decisão explícita da equipe.

## Tecnologias e estrutura

- **Back-end:** Java com Spring Boot.
- **Front-end:** HTML, CSS e JavaScript.
- **Banco:** PostgreSQL hospedado no Supabase.
- O front-end deve consumir a API real do back-end. Não inventem endpoints nem apresentem dados simulados como se fossem reais.
- Não adicionem frameworks ou dependências sem aprovação da equipe.

O backend implementa `POST /api/chamados`, acompanhamento em `POST /api/chamados/consulta` e fila protegida em `/api/admin/chamados`. Consulte o contrato para os formatos exatos. A conexão PostgreSQL é configurada pelas variáveis `SUPABASE_DB_URL`, `SUPABASE_DB_USERNAME` e `SUPABASE_DB_PASSWORD`; a chave AES fica em `FOLLOW_UP_EMAIL_ENCRYPTION_KEY`. Não versionem credenciais nem a chave. Cada relato recebe um código individual derivado dessa chave e mostrado uma vez após o envio; o código não é enviado por e-mail. A fila usa HTTP Basic configurado por ambiente, provisório e não adequado para produção.

## Regras decididas para os relatos

- O reclamante informa título, descrição e local; a foto é opcional.
- O e-mail é obrigatório na abertura, conforme a decisão de 27/11/2026.
- O protocolo e o código individual são exibidos após o envio. O código não é enviado por e-mail e não pode ser recuperado se for perdido.
- O e-mail serve somente para acompanhamento e não pode ficar visível nem acessível à secretaria.
- A equipe da secretaria precisa de login para acessar a fila.
- A classificação e a prioridade sugeridas pela IA precisam de revisão humana.

As regras acima são requisitos do produto, não significam que já estejam todas implementadas. A API cifra e separa o e-mail e não o inclui nas respostas. Consulta e fila existem como fluxos de demonstração. O e-mail é obrigatório e sempre privado, conforme decisão da equipe; não há envio de e-mail. O briefing pede uma escolha entre relato identificado e com menos dados pessoais à mostra; a demonstração ainda aplica uma única política (e-mail sempre oculto). A autenticação da equipe continua sendo HTTP Basic de demonstração. A integração Gemini sugere tipo e prioridade usando título, descrição e local, sem enviar o e-mail; a equipe pode aceitar ou alterar os valores pré-preenchidos, mas precisa confirmar explicitamente antes de salvar. A IA não altera status automaticamente. A CI executa build/testes do backend e ESLint do frontend, mas o resultado remoto depende de push/PR.

Não inventem autenticação, expiração/recuperação do código, armazenamento de fotos ou regras de classificação e prioridade. Se forem necessários e ainda não estiverem decididos, perguntem à equipe antes de implementar.

## Estado atual do front-end

A tela inicial está em:

- `frontend/index.html`
- `frontend/styles.css`

Ela contém um formulário ligado a `POST /api/chamados`; o protocolo retornado é exibido na tela. A consulta, o login da equipe e a fila têm páginas próprias (`consulta.html`, `equipe-login.html` e `fila.html`). A fila chama a API protegida por HTTP Basic. O campo de foto não está disponível. A interface local pode ser servida na porta 5500; a API precisa estar disponível em `http://localhost:8080`. `CorsConfig` permite origens configuradas por `FRONTEND_ORIGINS`; a origem opaca `null` é rejeitada.

Para visualizar a tela, execute na raiz do repositório:

```powershell
python -m http.server 5500 --directory frontend
```

Depois abra <http://localhost:5500>. Encerre o servidor com `Ctrl+C`. O formulário não envia foto e não envia o protocolo por e-mail.

## Processo para cada etapa

1. Leia este guia, o contexto original e o código relacionado antes de alterar arquivos.
2. Faça uma etapa pequena e delimitada; não implemente várias fases do MVP de uma vez.
3. Antes de editar, diga o objetivo e quais arquivos serão afetados.
4. Reaproveite a estrutura existente e não altere arquivos fora do escopo.
5. Se faltar uma decisão de produto, API ou segurança, pare e pergunte em vez de assumir.
6. Teste o comportamento específico alterado e confira a versão para celular.
7. Ao concluir, informe o que mudou, arquivos, como testar, resultado e pendências.

## Registro de decisões e uso de IA

Registre decisões na raiz em `DECISIONS.md` e `DECISIONS.pt-BR.md`, e o uso de IA em `AI_LOG.md` e `AI_LOG.pt-BR.md`. Distinga claramente requisitos acordados, implementação temporária e pendências; não apresente uma proposta como se já tivesse sido aprovada. Preserve alterações locais de outras pessoas e não as inclua em commits sem autorização. Esses quatro documentos já existem na raiz; mantenha as versões em inglês e português alinhadas.

## Branches, commits e pull requests

Trabalhe em uma branch por tarefa. Exemplos:

```text
feat/nome-da-tarefa
fix/nome-do-problema
docs/nome-da-documentacao
```

Use Conventional Commits e escreva as mensagens de commit em inglês:

```text
feat(frontend): add complaint report screen
fix(frontend): correct report form layout on mobile
docs: add development handoff guide
```

Formato: `type(optional-scope): imperative summary`. Use tipos como `feat`, `fix`, `docs`, `test` e `refactor`. Antes de commitar, confira `git status` e `git diff --cached` para garantir que somente arquivos da tarefa serão incluídos.

Envie alterações por Pull Request para revisão; não faça push, merge ou alterações no GitHub sem autorização explícita.

## Verificações antes de concluir

- Abra a página e confira a navegação, textos e validações nativas.
- Teste larguras de celular, tablet e desktop.
- Confirme que não há botões que aparentem funcionar sem ter ação implementada.
- Para integrações, teste sucesso, carregamento e erros da API real.
- Não marque como concluído o que ainda depende de back-end ou de uma decisão pendente.
- Não use relatos reais com o código de acompanhamento compartilhado ou as credenciais de demonstração.
