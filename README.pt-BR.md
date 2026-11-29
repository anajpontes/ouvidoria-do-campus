# Ouvidoria do Campus

[English](README.md) · **Português (Brasil)**

MVP de relatos de infraestrutura do campus, desenvolvido com Java 17, Spring Boot, frontend estático em HTML/CSS/JavaScript e PostgreSQL no Supabase.

## Equipe

- **Turma:** TDS — turmas mistas 6570, 6756 e 6863
- **Tech lead:** Vinicius Esteves
- **Responsável pela apresentação:** Ana Júlia Pontes
- **Integrantes:** Ana Julia Pontes (`anajpontes`), Vinicius Esteves (`akiyx45`) e Thomas (`thomasmchaves-ctrl`)

## Problema e solução

Problemas de infraestrutura do campus podem ser relatados informalmente e depois ficam difíceis de acompanhar. A aplicação permite que estudantes e funcionários enviem título, descrição, local do campus e um e-mail que permanece privado para a equipe.

## Escopo atual da demonstração

- Envio de relato para `POST /api/chamados`; o backend salva no PostgreSQL do Supabase e retorna um protocolo.
- O e-mail obrigatório fica separado e cifrado com AES-GCM.
- Acompanhamento pelo protocolo e por um **código de acesso exclusivo**, exibido uma vez após o envio. Nenhum e-mail é enviado; a pessoa precisa guardar os dois dados.
- Login de demonstração da equipe configurado no backend. A equipe pode filtrar relatos e atualizar status, tipo/prioridade revisados e resposta curta. A API da equipe não retorna o e-mail.
- O backend pode solicitar ao Gemini sugestões de tipo e prioridade usando somente título, descrição e local. O formulário avisa sobre esse envio; o e-mail nunca é enviado à IA. A fila pré-preenche as sugestões, mas exige confirmação explícita da equipe antes de salvar tipo e prioridade; a IA não altera o status nem decide o encaminhamento.
- Status: `RECEBIDO`, `EM_ANDAMENTO` e `RESOLVIDO`.

Esta versão é uma demonstração acadêmica, não está pronta para produção. Envio de código por e-mail, Supabase Auth e upload de fotos não estão implementados. A classificação por IA depende de uma chave Gemini configurada; sem chave, em caso de falha ou resposta inválida, o relato continua sendo salvo e a equipe classifica manualmente. Toda sugestão exige revisão humana. O e-mail é obrigatório e sempre fica privado da equipe; não há outro modo de visibilidade. Essa política foi aceita como desvio explícito do requisito 6 do briefing para esta demonstração. O código individual não é enviado por e-mail e não pode ser recuperado se for perdido. As credenciais de demonstração não devem proteger relatos reais.

## Estrutura do repositório

```text
/
├── README.md e README.pt-BR.md
├── DECISIONS.md / DECISIONS.pt-BR.md
├── AI_LOG.md / AI_LOG.pt-BR.md
├── backend/   API Spring Boot, entidades JPA e testes
├── frontend/  Telas estáticas em HTML, CSS e JavaScript
├── docs/      Briefing, contrato da API, guias de continuidade e propostas SQL
└── .github/   Workflow do GitHub Actions
```

## Executar localmente

### Pré-requisitos

- Java 17 ou superior.
- Projeto Supabase PostgreSQL com o esquema revisado.
- Python 3 para servir o frontend estático.

### Back-end

Na pasta `backend`, copie `.env.example` para `.env` e preencha os valores locais:

- `SUPABASE_DB_PASSWORD`
- `FOLLOW_UP_EMAIL_ENCRYPTION_KEY` — Base64 de exatamente 32 bytes aleatórios; preserve a chave para descriptografar registros existentes.
- `OUVIDORIA_ADMIN_USER` e `OUVIDORIA_ADMIN_PASSWORD` — credenciais de demonstração da equipe.
- `FRONTEND_ORIGINS` — origens exatas do navegador separadas por vírgula; o padrão cobre o frontend local.
- `GEMINI_API_KEY` — opcional para usar as sugestões do Gemini; configure como segredo no provedor de hospedagem. `GEMINI_MODEL` é opcional e usa `gemini-3.5-flash-lite` por padrão.

Nunca faça commit ou compartilhe `.env`, senhas ou chaves de criptografia. O arquivo `.env.example` versionado contém somente placeholders.

Para gerar uma chave de criptografia no PowerShell:

```powershell
$bytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
[Convert]::ToBase64String($bytes)
$rng.Dispose()
```

Copie o valor gerado somente para o `.env` local. Depois, execute:

```powershell
.\mvnw.cmd spring-boot:run
```

Não execute uma proposta SQL antes da confirmação do responsável pelo banco. O Hibernate usa `ddl-auto=validate` e não cria nem altera o esquema.

### Testes

Os testes usam um banco H2 isolado e credenciais exclusivas de teste; não gravam no Supabase:

```powershell
.\mvnw.cmd test
```

Além dos testes automatizados, foi validado manualmente o fluxo ponta a ponta no Supabase configurado: abertura, acompanhamento com código individual, fila autenticada, filtros, atualização e consulta do resultado. Foram usados dados sintéticos e nenhum e-mail foi enviado.

### Front-end

Na raiz do repositório:

```powershell
python -m http.server 5500 --directory frontend
```

Abra `http://localhost:5500`. O endereço da API fica na meta tag `api-base-url` de cada HTML. Para hospedar o frontend, configure-a com a URL HTTPS do backend e inclua a origem exata do frontend em `FRONTEND_ORIGINS`.

## Hospedagem

O projeto ainda não está hospedado. Para a apresentação, o Render pode hospedar o frontend como Static Site e o backend como Web Service com Docker; o Supabase continua sendo o banco. O runtime Docker do Render aceita aplicações JVM como este backend Spring Boot ([Docker no Render](https://render.com/docs/docker), [Static Sites](https://render.com/docs/static-sites)).

Para o backend, crie um Web Service usando o repositório, com `backend` como diretório raiz e `Dockerfile` como caminho do Dockerfile. Configure `SUPABASE_DB_URL`, `SUPABASE_DB_USERNAME`, `SUPABASE_DB_PASSWORD`, `FOLLOW_UP_EMAIL_ENCRYPTION_KEY`, `OUVIDORIA_ADMIN_USER`, `OUVIDORIA_ADMIN_PASSWORD` e `FRONTEND_ORIGINS` como variáveis de ambiente do Render. Adicione `GEMINI_API_KEY` se quiser habilitar as sugestões da IA. Nunca coloque valores secretos no Git.

Para o frontend, crie um Static Site com `frontend` como diretório raiz e `.` como diretório publicado. Depois que os dois serviços tiverem URLs públicas, configure a meta tag `api-base-url` de todas as páginas com a URL HTTPS do backend e ajuste `FRONTEND_ORIGINS` para a origem exata do frontend.

Enquanto o login demonstrativo da equipe estiver habilitado, use somente dados sintéticos. Os Web Services gratuitos do Render entram em repouso após 15 minutos sem tráfego e podem levar cerca de um minuto para iniciar novamente; abra e teste o site pouco antes da apresentação. Não use essa publicação para relatos reais.

## CI

O GitHub Actions executa build e testes do backend, além do ESLint do frontend, em pull requests e pushes para `main`. A branch de demonstração já está no remoto; a verificação de CI ainda depende de abrir um pull request.
