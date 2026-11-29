# Retomada do backend — estado atual

Para contexto de trabalho entre computadores, consulte [CONTINUIDADE_BACKEND_OUTRO_PC.pt-BR.md](CONTINUIDADE_BACKEND_OUTRO_PC.pt-BR.md). Este documento complementa o contrato técnico, não substitui o briefing do projeto.

## Git

- Branch local: `feat/mvp-final-demo`.
- Base: `origin/feat/conexao-abertura-chamado` (`2a499c1`).
- A branch `feat/mvp-final-demo` foi enviada ao remoto; `main` não foi alterada.
- Antes de trocar de computador, confira o estado local: alterações não commitadas não são transferidas pelo `git fetch`.

## Implementado nesta cópia

- `POST /api/chamados`: valida dados, grava relato e e-mail cifrado separadamente e retorna protocolo/status/data, sem o endereço privado.
- `POST /api/chamados/consulta`: acompanhamento por protocolo e código individual derivado de chave estável; código retornado uma vez na criação, sem envio de e-mail.
- `GET /api/admin/chamados`: fila protegida por HTTP Basic e filtros por status, tipo e prioridade.
- `PATCH /api/admin/chamados/{id}`: edição de status, tipo/prioridade revisados e resposta da equipe.
- Páginas frontend de consulta, login demo e fila administrativa.
- Testes com H2, CORS configurável e workflow GitHub Actions com `mvn verify` e ESLint.
- Sugestões de tipo e prioridade pelo Gemini, usando somente título, descrição e local; a equipe revisa e confirma antes de salvar. Uma chamada real com dados sintéticos foi validada localmente; os testes automatizados simulam o provedor.
- Conexão ao Supabase e validação do esquema confirmadas na inicialização. O teste ponta a ponta com dados sintéticos passou para abertura, acompanhamento, fila, filtros e atualização; os três registros identificados como testes foram removidos, e os demais foram preservados.
- Os novos protocolos têm formato compacto com prefixo `OUV-`; códigos de acesso novos têm 22 caracteres, e códigos longos já emitidos continuam aceitos.

## Estado do escopo combinado (sem contar a IA)

- A divergência do requisito 6 do briefing foi aceita explicitamente para o trabalho do curso: o e-mail permanece obrigatório e privado, sem escolha de visibilidade. A decisão está registrada em `DECISIONS.pt-BR.md`.
- Preparar o acompanhamento para uso real: o código individual não é enviado por e-mail, não pode ser recuperado e ainda não há expiração nem limitação de tentativas.
- Autenticação/autorização apropriadas para a equipe: HTTP Basic com uma credencial de demonstração não é adequada para dados reais.
- Confirmar no GitHub a execução remota da CI e revisão de PR; o workflow localmente configurado inclui build/testes do backend e lint do frontend.
- Confirmar com o responsável qualquer mudança de esquema/migration; a aplicação valida o esquema existente e não o altera.

Classificação por IA está implementada como sugestão Gemini com revisão humana. Upload de fotos é opcional no briefing e pode ficar fora do MVP. Hospedagem não é necessária para a demonstração local; qualquer publicação deve usar apenas dados fictícios enquanto a autenticação de demonstração estiver ativa.

O código individual é mostrado apenas na abertura e não pode ser recuperado se perdido; a equipe usa uma conta HTTP Basic de demonstração. Os fluxos principais, incluindo sugestões Gemini com revisão humana, estão implementados e validados localmente; a entrega do curso ainda precisa do PR/revisão e da confirmação da CI remota. A hospedagem da apresentação ainda exige URLs públicas do frontend/backend, HTTPS, CORS restrito e segredos configurados no provedor.

## Validação

Os testes automatizados usam H2 isolado e não precisam de conexão Supabase. O teste ponta a ponta no Supabase configurado passou com dados fictícios; três registros claramente identificados como testes foram removidos e dois registros não identificados como teste foram preservados. O runtime normal requer configuração local no `.env`, que não deve ser commitado.
