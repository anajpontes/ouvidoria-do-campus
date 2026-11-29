# Decisões do projeto

[English](DECISIONS.md) · **Português (Brasil)**

Este registro reúne decisões e limites de implementação importantes para a demonstração. O documento em inglês correspondente é mantido alinhado.

## 26/11/2026 — Stack de back-end e banco de dados

- **Decisão:** Usar Java 17 com Spring Boot na API, frontend estático em HTML/CSS/JavaScript e PostgreSQL hospedado no Supabase. O Hibernate valida o esquema do banco e não o cria nem altera.
- **Alternativas consideradas:** Manter a configuração SQLite anterior.
- **Motivo:** A equipe escolheu PostgreSQL no Supabase e precisava que o backend da aplicação usasse o banco já integrado pelo time.

## 26/11/2026 — Dados privados para acompanhamento (decisão inicial)

- **Decisão:** O plano inicial era tornar o e-mail opcional e usá-lo para enviar um código individual de acompanhamento. Esse plano foi substituído em 27/11, quando o e-mail passou a ser obrigatório; o envio de e-mail não foi implementado.
- **Alternativas consideradas:** Não oferecer acompanhamento por e-mail ou validar o código enviado por e-mail.
- **Motivo:** Manter os dados de contato separados dos dados do relato visíveis à equipe enquanto a forma de acompanhamento era definida.

## 27/11/2026 — E-mail obrigatório na abertura

- **Decisão:** Exigir um e-mail para enviar o relato e armazená-lo separado dos dados visíveis à equipe, cifrado com AES-GCM. A API não retorna o e-mail.
- **Alternativas consideradas:** Manter o e-mail opcional ou armazená-lo junto aos campos do relato visíveis à equipe.
- **Motivo:** Proteger o dado de contato e permitir um mecanismo de acompanhamento futuro.

## 28/11/2026 — Abertura real de relatos pelo frontend

- **Decisão:** Conectar o formulário à rota `POST /api/chamados` e mostrar o protocolo retornado pelo backend. Manter o upload de fotos desabilitado porque o armazenamento não está integrado.
- **Alternativas consideradas:** Manter o envio desabilitado, aceitar uma foto que não pode ser armazenada ou apresentar o envio de e-mail como disponível.
- **Motivo:** Tornar real a abertura do relato sem alegar que funções indisponíveis estão prontas.

## 29/11/2026 — Acompanhamento e fila da equipe para demonstração

- **Decisão:** Implementar consulta pelo protocolo com um código de acesso exclusivo por relato, exibido uma vez após o envio, e proteger a fila da equipe com credenciais HTTP Basic configuradas no ambiente. Manter o e-mail obrigatório, cifrado e oculto da equipe. A fila permite filtrar e atualizar status, tipo, prioridade e uma resposta curta.
- **Alternativas consideradas:** Esperar por um provedor de e-mail e autenticação de produção antes de implementar qualquer fluxo de acompanhamento ou equipe.
- **Motivo:** Permitir o acompanhamento sem depender do envio de e-mail, que não está configurado. O código é gerado a partir do protocolo usando uma chave derivada da chave de criptografia estável; a pessoa precisa guardá-lo. HTTP Basic continua sendo apenas uma proteção de demonstração, não autenticação de produção.

## 29/11/2026 — Limites do MVP antes da integração Gemini

- **Decisão:** A demonstração atual usa tipo e prioridade preenchidos/revisados manualmente; classificação por IA não foi implementada. O reclamante precisa informar e-mail, que fica sempre privado da equipe. O código individual é exibido uma vez e não pode ser recuperado se for perdido.
- **Alternativas consideradas:** Integrar um provedor de IA e validação individual por e-mail antes da demonstração, ou deixar as limitações atuais explícitas.
- **Motivo:** Não dar a entender que IA, envio de e-mail ou autenticação pronta para produção já existem. A equipe ainda pode avaliar se é viável implementar um classificador por IA.

## 29/11/2026 — Desvio de privacidade aceito para o MVP do curso

- **Decisão:** Manter o e-mail obrigatório, cifrado e privado da equipe. Não adicionar à demonstração a escolha entre relato identificado ou com menos dados pessoais; registrar isso como desvio aceito do requisito 6 do briefing.
- **Alternativas consideradas:** Implementar a escolha de visibilidade, o que exigiria mudar a regra acordada de e-mail/privacidade e definir quais informações a equipe poderia ver.
- **Motivo:** O usuário confirmou que o e-mail deve continuar obrigatório e privado. O desvio fica explícito para a apresentação do curso; não alegar que a escolha de visibilidade do briefing foi implementada.

## Integração do classificador Gemini

- **Decisão:** Enviar ao Gemini somente título, descrição e local para sugerir tipo e prioridade. Nunca enviar o e-mail. Exibir esse processamento no formulário e manter o resultado separado dos campos revisados; a equipe pode aceitar ou alterar os valores pré-preenchidos, mas precisa confirmar explicitamente antes de salvar a revisão. A IA não altera status nem fecha relatos.
- **Tipos e prioridades:** Reutilizar os tipos da fila (`Equipamento de sala`, `Elétrico`, `Limpeza`, `Acessibilidade`, `Hidráulica` e `Sem classificação`) e as prioridades (`Alta`, `Média`, `Baixa` e `Não definida`). Alta significa risco imediato ou grande interrupção; média, impacto relevante; baixa, problema localizado sem risco imediato; “Não definida” indica informação insuficiente.
- **Falha ou ausência de chave:** Salvar o relato normalmente, sem sugestão, e pedir classificação manual à equipe.
- **Motivo:** Implementar a sugestão de IA prevista no briefing sem automatizar decisões da secretaria nem bloquear relatos por indisponibilidade externa.
