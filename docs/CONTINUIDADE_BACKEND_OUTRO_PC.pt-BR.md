# Continuidade — Ouvidoria do Campus

Este guia descreve o estado desta cópia de trabalho, não apenas o último commit. Leia-o junto com o [README em português](../README.pt-BR.md) e o [contrato atual do backend](BACKEND_SUPABASE_CONTRACT_DRAFT.pt-BR.md).

## Git e transferência para outro computador

- **Branch local atual:** `feat/mvp-final-demo`.
- **Base:** `origin/feat/conexao-abertura-chamado`, no commit `2a499c1`.
- A branch `feat/mvp-final-demo` foi enviada ao remoto; `main` não foi alterada.
- Confira `git status` antes de trocar de computador: alterações locais não commitadas não são transferidas pelo `git fetch`.

Para continuar o estado commitado em outro computador, faça `git fetch` e confira a branch remota. Os ajustes locais pendentes precisam ser transferidos separadamente. Não faça merge em `main` nem aplique migrations sem aprovação.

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
- Classificação Gemini no backend, usando somente título, descrição e local; o e-mail não é enviado. A fila pré-preenche as sugestões e exige confirmação explícita da equipe; sem chave ou em caso de falha, o relato é salvo para classificação manual.
- CORS configurável por `FRONTEND_ORIGINS`; testes executam em H2 isolado.
- GitHub Actions configurado para executar `mvn verify` no backend e ESLint no frontend em pull requests e pushes para `main`; as verificações remotas ainda dependem de enviar as alterações.
- A suíte automatizada tem 22 testes e usa H2 isolado.
- Teste ponta a ponta no Supabase configurado passou para abertura, código individual, acompanhamento, fila autenticada, filtros e atualização. Os três registros identificados como testes foram removidos; nenhum e-mail foi enviado.
- Protocolos novos usam `OUV-` mais 22 caracteres; códigos de acesso novos têm 22 caracteres. Códigos longos já emitidos continuam aceitos.

## Limitações importantes

Esta é uma demonstração, não uma versão pronta para relatos reais:

- O código individual é exibido somente ao abrir o relato, não é enviado por e-mail e não pode ser recuperado se perdido.
- Os códigos são derivados da chave estável `FOLLOW_UP_EMAIL_ENCRYPTION_KEY`; trocar essa chave invalida os códigos existentes e impede descriptografar e-mails salvos.
- O login da equipe é uma única credencial HTTP Basic, não Supabase Auth; a interface mantém o header de autenticação em `sessionStorage`.
- Não há envio real de e-mail nem upload de fotos.
- A chamada real ao Gemini foi validada localmente com dados sintéticos; os testes automatizados usam respostas simuladas e não chamam o provedor. Na hospedagem, a chave precisa ser configurada como segredo do ambiente.
- A conexão com o Supabase e a validação do esquema foram confirmadas ao iniciar o backend; o teste ponta a ponta foi concluído com dados sintéticos e os registros de teste identificados foram removidos.
- O responsável pelo banco ainda deve confirmar qualquer alteração de esquema/migration. Hibernate valida o esquema, mas não o cria nem altera.
- O envio exige e-mail, que fica cifrado e sempre oculto da equipe. A tela explica essa política; não há envio de e-mail.
- A divergência do requisito 6 do briefing foi aceita para o MVP do curso: não há escolha entre relato identificado e com menos dados pessoais. A decisão está registrada em `DECISIONS.pt-BR.md`.
- O workflow inclui `mvn verify` e ESLint; a branch já foi enviada, mas a execução remota depende de um PR. Proteção da `main` e revisão também precisam ser verificadas no GitHub.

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
2. Abrir um pull request para executar a CI remota e solicitar revisão; verificar também a proteção da `main`.
3. Decidir sobre expiração, limite de tentativas e recuperação por e-mail somente se o sistema for usado com relatos reais.
4. Ao hospedar, configurar `GEMINI_API_KEY` como segredo e validar uma sugestão com relato sintético. Upload de fotos é opcional no briefing e pode ficar fora do MVP.
5. Deploy não é necessário para demonstrar localmente; se for publicado, exigir HTTPS, URLs finais, CORS restrito e segredos configurados no provedor.

## Prompt para continuar com o Copilot

```text
Leia docs/CONTINUIDADE_BACKEND_OUTRO_PC.pt-BR.md, README.pt-BR.md e docs/BACKEND_SUPABASE_CONTRACT_DRAFT.pt-BR.md. Confira o estado do Git: a branch feat/mvp-final-demo está no remoto, mas preserve quaisquer alterações locais não commitadas, incluindo a configuração de porta feita apenas para o teste. Não descarte arquivos do usuário.

Os fluxos de abertura, consulta por código individual, fila administrativa e sugestão Gemini estão implementados nesta cópia. A integração Gemini foi validada localmente com dados sintéticos; configure a chave como segredo no ambiente de hospedagem. Preserve configurações locais não commitadas, incluindo URLs de porta para testes. Não exponha credenciais nem use dados reais: o código individual é mostrado uma vez e a equipe usa HTTP Basic de demonstração. Explique divergências em português; envio de e-mail, Supabase Auth e upload de fotos ainda faltam.
```
