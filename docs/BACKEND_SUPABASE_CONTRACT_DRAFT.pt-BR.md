# Contrato do back-end e Supabase — estado da demonstração

> **Status:** as rotas abaixo foram implementadas para a demonstração local. O acompanhamento usa um código exclusivo por relato, mas o login da equipe não é adequado para produção. O esquema do Supabase continua dependendo da confirmação do responsável pelo banco.

## Contexto e requisitos

O back-end usa Java 17, Spring Boot, Spring Data JPA e PostgreSQL do Supabase. O relato contém título, descrição e local; o e-mail é obrigatório, cifrado com AES-GCM e armazenado separadamente. A API da equipe não retorna o e-mail.

O briefing prevê autenticação da secretaria e classificação/prioridade assistidas por IA com revisão humana. O backend pode usar Gemini quando `GEMINI_API_KEY` estiver configurada; envia somente título, descrição e local, nunca o e-mail. A fila pré-preenche as sugestões, mantém-nas separadas dos campos revisados e exige tipo, prioridade e `humanReviewConfirmed: true` em cada atualização. Sem chave, em caso de falha ou resposta inválida, o relato é salvo sem sugestão para classificação manual. Os códigos de acompanhamento são exclusivos por relato e aparecem após o envio, então o acompanhamento não depende de entrega de e-mail. O acesso da equipe usa autenticação HTTP Basic configurada por variáveis de ambiente. Não use dados reais ou sensíveis com esse login temporário.

## Configuração local

Copie `backend/.env.example` para `backend/.env` e preencha localmente:

- `SUPABASE_DB_URL`, `SUPABASE_DB_USERNAME` e `SUPABASE_DB_PASSWORD`: conexão PostgreSQL.
- `FOLLOW_UP_EMAIL_ENCRYPTION_KEY`: Base64 de exatamente 32 bytes aleatórios; preserve-a para descriptografar os registros existentes.
- `GEMINI_API_KEY`: opcional; configure como segredo local ou no provedor de hospedagem. `GEMINI_MODEL` é opcional e o padrão é `gemini-3.5-flash-lite`.
- `OUVIDORIA_ADMIN_USER` e `OUVIDORIA_ADMIN_PASSWORD`: credenciais Basic Auth da equipe.
- `FRONTEND_ORIGINS`: origens exatas permitidas pelo CORS.

Não versione `.env`, credenciais nem a chave de criptografia. A chave estável `FOLLOW_UP_EMAIL_ENCRYPTION_KEY` também é usada para derivar códigos de acesso exclusivos; alterá-la invalida os códigos existentes e impede descriptografar e-mails já armazenados. Hibernate usa `ddl-auto=validate`; não altera o esquema. Os testes usam H2 isolado e não acessam o Supabase.

## Fronteiras dos dados

- `chamados`: dados do relato, status, classificação/prioridade revisadas e resposta da equipe.
- `acompanhamento_privado`: e-mail cifrado, associado ao chamado. Não deve ser retornado pela API pública ou da equipe.
- Fotos: upload ainda não implementado; não salvar arquivos em disco como substituto.
- Alterações de esquema devem ser aprovadas pelo responsável do banco e entregues como migrations revisadas.

## API implementada

### Abertura pública

`POST /api/chamados`

Entrada:

```json
{
  "title": "Projetor com defeito",
  "description": "O projetor não liga.",
  "location": "Bloco B, sala 12",
  "email": "pessoa@exemplo.com"
}
```

Retorna `201 Created` com `protocol`, `accessCode`, `status` e `createdAt`; não retorna o e-mail. O código aparece somente nessa resposta e deve ser guardado pela pessoa. A gravação do chamado e do e-mail privado ocorre na mesma transação.

### Acompanhamento por relato

`POST /api/chamados/consulta`

Entrada:

```json
{
  "protocol": "protocolo-retornado-na-abertura",
  "accessCode": "codigo-individual-retornado-na-abertura"
}
```

O backend deriva um código HMAC-SHA256 exclusivo a partir do protocolo, usando uma chave derivada da chave de criptografia estável. O código não é salvo no banco nem enviado por e-mail; é retornado somente quando o relato é criado. Se a pessoa perder o código, esta demonstração não oferece recuperação. A resposta contém `protocol`, `status`, `createdAt`, `updatedAt` e `teamResponse`, sem e-mail. Código incorreto ou protocolo inexistente retorna `404`.

### Fila da equipe — autenticação temporária

As rotas usam HTTP Basic com `OUVIDORIA_ADMIN_USER` e `OUVIDORIA_ADMIN_PASSWORD`. O Spring verifica a senha configurada com BCrypt. Não é Supabase Auth; a conta é uma credencial única da demonstração.

- `GET /api/admin/chamados?status=RECEBIDO&type=...&priority=...` — lista relatos, com filtros opcionais.
- `PATCH /api/admin/chamados/{id}` — atualiza `status`, `type`, `priority`, `humanReviewConfirmed` e `teamResponse`; tipo e prioridade são obrigatórios, e `humanReviewConfirmed` precisa ser `true`.

As respostas da fila incluem `suggestedType`/`suggestedPriority` e `reviewedType`/`reviewedPriority`. As rotas exigem autenticação e as respostas não incluem e-mail. O frontend mantém a credencial Basic em `sessionStorage` durante a demonstração. Use HTTPS em qualquer hospedagem, dados fictícios apenas e credenciais fortes; isso não substitui autenticação/autorização de produção.

## Testes e execução

Na pasta `backend`:

```powershell
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

Os testes MockMvc verificam abertura, persistência privada, consulta, autenticação, filtros, atualização e CORS usando H2. A execução normal precisa de conexão/configuração Supabase válida.

## Pendências antes de produção

1. Aprovar o esquema e as migrations com o responsável pelo Supabase.
2. Decidir se a versão de produção precisa de expiração, limite de tentativas e recuperação/envio por e-mail; o código atual é exibido uma vez e não pode ser recuperado.
3. Definir autenticação e autorização de usuários da equipe (por exemplo, integração aprovada com Supabase Auth), sessões seguras e auditoria.
4. Definir armazenamento/rotação da chave de criptografia e política de retenção.
5. Integrar Supabase Storage e validar permissões/limites antes do upload de fotos.
6. Implantar frontend e backend em HTTPS, configurar segredos no provedor e restringir CORS às origens finais.

Não declare o MVP integralmente concluído enquanto os requisitos do briefing acima continuarem pendentes.
