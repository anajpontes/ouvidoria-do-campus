# Continuidade — Ouvidoria do Campus

Este guia descreve o estado desta cópia de trabalho, não apenas o último commit. Leia-o junto com o [README em português](../README.pt-BR.md) e o [contrato atual do backend](BACKEND_SUPABASE_CONTRACT_DRAFT.pt-BR.md).

## Git e transferência para outro computador

- **Branch local atual:** `feat/mvp-final-demo`.
- **Base:** `origin/feat/conexao-abertura-chamado`, no commit `2a499c1`.
- A branch é local e contém alterações ainda não commitadas. Nada foi enviado ao remoto, e `main` não foi alterada.
- O guia de continuidade também está novo e ainda não commitado.

Para continuar exatamente este trabalho em outro computador, será necessário primeiro transferir as alterações locais (por commit/push autorizado, patch ou cópia dos arquivos). Apenas `git fetch` não transfere o estado atual. Não faça merge em `main` nem aplique migrations sem aprovação.

Confira sempre:

```powershell
git status --short --branch
git log -1 --oneline
```

## Fluxos já implementados nesta cópia

- Abertura `POST /api/chamados`: valida e salva relato, protocolo e e-mail cifrado em transação; resposta não contém o e-mail.
- Acompanhamento `POST /api/chamados/consulta`: protocolo mais código individual retornado na criação; retorna status e resposta da equipe, sem e-mail.
- Fila da equipe: `GET /api/admin/chamados`, com filtros opcionais `status`, `type` e `priority`.
- Atualização: `PATCH /api/admin/chamados/{id}`, para status, tipo/prioridade revisados e resposta da equipe.
- Páginas de consulta, login de demonstração e fila no frontend.
- API da fila protegida por HTTP Basic e credenciais em variáveis de ambiente.
- CORS configurável por `FRONTEND_ORIGINS`; testes executam em H2 isolado.
- GitHub Actions configurado para executar `mvn verify` no backend e ESLint no frontend em pull requests e pushes para `main`; as verificações remotas ainda dependem de enviar as alterações.
- A suíte automatizada tem 15 testes e usa H2 isolado.
- Teste ponta a ponta no Supabase configurado passou para abertura, código individual, acompanhamento, fila autenticada, filtros e atualização. Um único relato sintético permanece no banco; nenhum e-mail foi enviado.

## Limitações importantes

Esta é uma demonstração, não uma versão pronta para relatos reais:

- O código individual é exibido somente ao abrir o relato, não é enviado por e-mail e não pode ser recuperado se perdido.
- Os códigos são derivados da chave estável `FOLLOW_UP_EMAIL_ENCRYPTION_KEY`; trocar essa chave invalida os códigos existentes e impede descriptografar e-mails salvos.
- O login da equipe é uma única credencial HTTP Basic, não Supabase Auth; a interface mantém o header de autenticação em `sessionStorage`.
- Não há envio real de e-mail, upload de fotos ou classificação por IA.
- Classificação/prioridade são valores preenchidos ou revisados manualmente.
- A conexão com o Supabase e a validação do esquema foram confirmadas ao iniciar o backend; o teste ponta a ponta foi concluído com dados sintéticos e deixou um relato para inspeção.
- O responsável pelo banco ainda deve confirmar qualquer alteração de esquema/migration. Hibernate valida o esquema, mas não o cria nem altera.
- O envio exige e-mail, que fica cifrado e sempre oculto da equipe. A tela explica essa política; não há envio de e-mail.
- O workflow inclui `mvn verify` e ESLint; a execução remota, proteção da `main` e revisão de PR ainda devem ser verificadas no GitHub após envio autorizado.

Não publique com dados reais enquanto a autenticação de demonstração e a ausência de recuperação/limitação de tentativas persistirem. Não exponha credenciais, `.env` nem a chave de criptografia.

## Executar e validar

Na pasta `backend`:

```powershell
.\mvnw.cmd test
```

Os testes usam H2 e não precisam acessar o Supabase. Para iniciar a API de verdade, configure `backend/.env` conforme `backend/.env.example`; são necessárias credenciais válidas de banco e uma chave AES estável de 32 bytes, em Base64:

```powershell
.\mvnw.cmd spring-boot:run
```

Na raiz do repositório, sirva o frontend:

```powershell
python -m http.server 5500 --directory frontend
```

Abra `http://localhost:5500`. A API padrão é `http://localhost:8080`; a URL pode ser configurada pela meta tag `api-base-url` nas páginas HTML.

## Próximos passos reais

1. Executar a suíte de testes e revisar o diff completo antes de qualquer commit.
2. Resolver a divergência com o briefing: ele prevê escolha de visibilidade, mas a política atual exige e-mail e o mantém privado.
3. Decidir se o código individual precisa de expiração, limite de tentativas ou recuperação por e-mail antes de uso real.
4. Após autorização para enviar as alterações, confirmar CI remota, revisão de PR e proteção da `main`.
5. A classificação por IA é uma pendência separada que a equipe quer avaliar. Upload de fotos é opcional no briefing e pode ficar fora do MVP se isso for registrado.
6. Deploy não é necessário para demonstrar localmente; se for publicado, exigir HTTPS, URLs finais, CORS restrito e segredos configurados no provedor.

## Prompt para continuar com o Copilot

```text
Leia docs/CONTINUIDADE_BACKEND_OUTRO_PC.pt-BR.md, README.pt-BR.md e docs/BACKEND_SUPABASE_CONTRACT_DRAFT.pt-BR.md. Primeiro confira o estado do Git: a branch feat/mvp-final-demo e as alterações locais ainda não commitadas são importantes e não podem ser descartadas. Não suponha que o remoto contém este trabalho.

Os fluxos de abertura, consulta por código individual e fila administrativa já estão implementados nesta cópia. Não os reimplemente. Rode os testes e revise as alterações antes de sugerir commits. Não faça push, merge, migrations ou deploy sem autorização explícita. Não exponha credenciais nem use dados reais: o código individual é mostrado uma vez e a equipe usa HTTP Basic de demonstração. Explique divergências em português e deixe claro que envio de e-mail, Supabase Auth, upload de fotos e IA real ainda faltam.
```
