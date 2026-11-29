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
- Conexão ao Supabase e validação do esquema confirmadas na inicialização. O teste ponta a ponta com dados sintéticos passou para abertura, acompanhamento, fila, filtros e atualização; os três registros identificados como testes foram removidos, e os demais foram preservados.
- Os novos protocolos têm formato compacto com prefixo `OUV-`; códigos de acesso novos têm 22 caracteres, e códigos longos já emitidos continuam aceitos.

## O que falta para cumprir o briefing (sem contar a IA)

- A opção de relato com menos dados pessoais: hoje o e-mail é obrigatório, embora o briefing peça uma opção identificada ou com menos dados à mostra e explicação das consequências.
- Preparar o acompanhamento para uso real: o código individual não é enviado por e-mail, não pode ser recuperado e ainda não há expiração nem limitação de tentativas.
- Autenticação/autorização apropriadas para a equipe: HTTP Basic com uma credencial de demonstração não é adequada para dados reais.
- Confirmar no GitHub a execução remota da CI, proteção da `main` e revisão de PR; o workflow localmente configurado inclui build/testes do backend e lint do frontend.
- Confirmar com o responsável qualquer mudança de esquema/migration; a aplicação valida o esquema existente e não o altera.

Classificação por IA é uma pendência separada que a equipe quer avaliar, mas não está implementada. Upload de fotos é opcional no briefing e pode ficar fora do MVP se essa decisão for registrada. Hospedagem também não é necessária para uma demonstração local; se houver deploy, usar HTTPS e configuração segura.

O código individual é mostrado apenas na abertura e não pode ser recuperado se perdido; a equipe usa uma conta HTTP Basic de demonstração. O MVP não deve ser descrito como 100% concluído até resolver os requisitos obrigatórios acima.

## Validação

Os testes automatizados usam H2 isolado e não precisam de conexão Supabase. O teste ponta a ponta no Supabase configurado passou com dados fictícios; três registros claramente identificados como testes foram removidos e dois registros não identificados como teste foram preservados. O runtime normal requer configuração local no `.env`, que não deve ser commitado.
