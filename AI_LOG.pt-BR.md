# Registro de uso de IA (AI_LOG)

[English](AI_LOG.md) · **Português (Brasil)**

Este registro documenta usos relevantes de IA no projeto. O documento correspondente em inglês é mantido alinhado. Não inclua chaves de API, senhas ou outros segredos.

## Ferramentas

- GitHub Copilot (Copilot SDK no VS Code).

## Registro

### 26/11/2026 — Configuração do PostgreSQL no Supabase

- **Prompt principal (resumo):** Configurar o projeto para usar o banco PostgreSQL da equipe no Supabase.
- **O que a IA gerou:** Configuração de conexão PostgreSQL por variáveis de ambiente, alterações de dependências e atualizações na documentação.
- **O que o time aproveitou:** A configuração PostgreSQL para o Supabase e a documentação correspondente.
- **O que o time corrigiu ou rejeitou, e por quê:** As credenciais ficaram fora do repositório. Nenhuma integração não relacionada foi adicionada.

### 27/11/2026 — API de relatos e armazenamento privado do e-mail

- **Prompt principal (resumo):** Continuar o backend para receber relatos e armazenar o e-mail do reclamante sem expô-lo nos dados da equipe.
- **O que a IA gerou:** Rota JSON de abertura, geração de protocolo UUID, mapeamento JPA, criptografia AES-GCM do e-mail com chave de ambiente, testes e documentação.
- **O que o time aproveitou:** `POST /api/chamados`, o protocolo UUID, o armazenamento separado e cifrado do e-mail e uma resposta que não inclui esse dado. A aplicação conecta ao PostgreSQL do Supabase; os testes automatizados usam H2 isolado.
- **O que o time corrigiu ou rejeitou, e por quê:** A configuração SQLite anterior foi substituída pelo PostgreSQL do Supabase. Não foi alegado que envio real de código por e-mail, upload de fotos, acesso da equipe ou IA do produto estivessem implementados.

### 28/11/2026 — Abertura de relatos pelo frontend

- **Prompt principal (resumo):** Conectar o formulário existente ao backend real e não apresentar fotos ou envio de e-mail indisponíveis como funcionais.
- **O que a IA gerou:** Envio pelo navegador com `fetch`, mensagens de sucesso/erro, configuração explícita de CORS local e documentação relacionada.
- **O que o time aproveitou:** O formulário envia o contrato da API e exibe o protocolo retornado; o campo de foto continua indisponível.
- **O que o time corrigiu ou rejeitou, e por quê:** O frontend não afirma que envia um e-mail de acompanhamento. Credenciais e chaves de criptografia permanecem fora do controle de versão.

### 29/11/2026 — Acompanhamento, fila da equipe e integração do frontend

- **Prompt principal (resumo):** Integrar o frontend atualizado de várias telas ao backend, incluindo o acompanhamento de demonstração e o fluxo da equipe.
- **O que a IA gerou:** Rotas de acompanhamento e administração, autenticação HTTP Basic de demonstração, chamadas da API e telas do frontend, testes e atualização da documentação técnica.
- **O que o time aproveitou:** Consulta pelo protocolo com código compartilhado de demonstração, fila da equipe autenticada, filtros, atualização de status/tipo/prioridade e resposta curta.
- **O que o time corrigiu ou rejeitou, e por quê:** O código compartilhado e a conta Basic única foram documentados como temporários e inseguros para relatos reais. Não foram inventados provedor SMTP, códigos individuais, Supabase Auth, armazenamento de fotos ou provedor de IA para o produto.

### 29/11/2026 — Revisão do estado da documentação

- **Prompt principal (resumo):** Atualizar os registros desatualizados de decisões e uso de IA e identificar o que falta para completar o MVP, exceto a classificação por IA.
- **O que a IA gerou:** Registros de decisões e uso de IA alinhados em inglês e português, descrevendo o comportamento implementado e as limitações conhecidas.
- **O que o time aproveitou:** Relatos factuais da demonstração atual, a distinção explícita entre implementação e prontidão para produção e a lista de requisitos do briefing ainda não atendidos.
- **O que o time corrigiu ou rejeitou, e por quê:** Foi removido um exemplo fictício de JWT e corrigidas afirmações de que a IA teria criado um arquivo local de ambiente ou uma chave de criptografia; nenhum segredo ou decisão não confirmada foi registrado.

### 29/11/2026 — Código individual de acompanhamento

- **Prompt principal (resumo):** Substituir o código compartilhado por um código exclusivo por relato, mantendo o e-mail obrigatório e privado e sem depender do envio de e-mail.
- **O que a IA gerou:** Código derivado por HMAC-SHA256 a partir do protocolo, retornado uma vez na resposta de criação, além de instruções no frontend e testes.
- **O que o time aproveitou:** O e-mail continua obrigatório, cifrado e inacessível à equipe. A pessoa guarda o protocolo e o código individual na tela de confirmação; nenhum e-mail é enviado.
- **O que o time corrigiu ou rejeitou, e por quê:** A sugestão de tornar o e-mail opcional foi rejeitada pelo usuário. Não foi introduzida alteração de esquema do banco nem integração SMTP.

### 29/11/2026 — Classificação Gemini com revisão humana

- **Prompt principal (resumo):** Integrar sugestões Gemini de tipo e prioridade, mantendo o e-mail privado, exigindo revisão da equipe e salvando os relatos mesmo se o provedor falhar.
- **O que a IA gerou:** Integração Gemini no backend com saída estruturada e validação, separação entre valores sugeridos e revisados, confirmação na fila, configuração, testes e documentação.
- **O que o time aproveitou:** Somente título, descrição e local são enviados ao Gemini. A equipe precisa confirmar ou alterar a sugestão antes de salvar; a IA não altera o status. Uma chamada real com dados sintéticos foi validada após corrigir o modelo configurado.
- **O que o time corrigiu ou rejeitou, e por quê:** O e-mail nunca é incluído na chamada ao provedor. Chave ausente, falha do provedor ou sugestão inválida deixam o relato disponível para classificação manual. Nenhuma chave ou outro segredo foi adicionado ao repositório.
