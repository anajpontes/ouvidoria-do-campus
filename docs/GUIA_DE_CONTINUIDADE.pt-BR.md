# Guia de continuidade — Ouvidoria do Campus

Este guia ajuda a equipe a continuar o desenvolvimento mantendo o mesmo escopo, tecnologias e forma de trabalho. Consulte também o contexto completo do projeto e os arquivos `DECISIONS.md` / `DECISIONS.pt-BR.md`.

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
- **Front-end:** HTML e CSS.
- **Banco:** PostgreSQL hospedado no Supabase.
- O front-end deve consumir a API real do back-end. Não inventem endpoints nem apresentem dados simulados como se fossem reais.
- Não adicionem frameworks ou dependências sem aprovação da equipe.

O backend implementa `POST /api/chamados`, que valida título, descrição, local e e-mail obrigatório, grava o chamado e o e-mail cifrado em uma transação e devolve o protocolo, o status inicial e a data de criação. A conexão PostgreSQL é configurada pelas variáveis `SUPABASE_DB_URL`, `SUPABASE_DB_USERNAME` e `SUPABASE_DB_PASSWORD`; a chave AES fica em `FOLLOW_UP_EMAIL_ENCRYPTION_KEY`. Não versionem credenciais nem a chave. O envio de e-mail, o acompanhamento por código, as rotas da secretaria e a classificação real por IA ainda não existem.

## Regras decididas para os relatos

- O reclamante informa título, descrição e local; a foto é opcional.
- O e-mail é obrigatório na abertura, conforme a decisão de 27/11/2026.
- Nesta etapa, o protocolo é exibido na tela; o sistema ainda não envia e-mail nem permite consulta por código.
- O e-mail serve somente para acompanhamento e não pode ficar visível nem acessível à secretaria.
- A equipe da secretaria precisa de login para acessar a fila.
- A classificação e a prioridade sugeridas pela IA precisam de revisão humana.

As regras acima são requisitos do produto, não significam que já estejam todas implementadas no back-end. A API atual cifra e separa o e-mail e não o inclui na resposta da abertura; o acompanhamento por código ainda não está implementado.

Não inventem autenticação, formato/expiração/reenvio de código, armazenamento de fotos ou regras de classificação e prioridade. Se forem necessários e ainda não estiverem decididos, perguntem à equipe antes de implementar.

## Estado atual do front-end

A primeira tela está em:

- `frontend/index.html`
- `frontend/styles.css`

Ela contém um formulário responsivo ligado a `POST /api/chamados`; o protocolo retornado é exibido na tela. O e-mail é obrigatório. O campo de foto foi removido até existir integração de armazenamento. Login da secretaria, consulta por código, fila e classificação por IA ainda não foram implementados. A interface local pode ser servida na porta 5500; a API precisa estar disponível em `http://localhost:8080`. `CorsConfig` permite `http://localhost:5500`, `http://127.0.0.1:5500` e `http://localhost:3000`; a origem opaca `null` é rejeitada.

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

Toda decisão relevante deve ser registrada nas duas versões, na mesma etapa:

- `DECISIONS.md`: escrever em inglês.
- `DECISIONS.pt-BR.md`: escrever em português.

Mantenha as entradas equivalentes: mesma data, decisão, alternativas consideradas e motivo. Registre decisões reais da equipe; não apresente uma proposta como se já tivesse sido aprovada. Se uma alteração misturar mudanças locais de outra pessoa, preserve-as e não as inclua no commit sem autorização.

Registre usos relevantes de IA também nos arquivos `AI_LOG.md` e `AI_LOG.pt-BR.md`, mantendo as versões alinhadas.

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
