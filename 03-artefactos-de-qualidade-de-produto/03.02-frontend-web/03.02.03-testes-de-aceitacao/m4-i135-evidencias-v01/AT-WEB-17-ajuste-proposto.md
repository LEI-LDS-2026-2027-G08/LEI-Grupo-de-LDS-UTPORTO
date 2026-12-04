# AT-WEB-17 - proposta de ajuste para revisão

Estado: proposta de trabalho de 04/12/2026; não substitui a I134 v01 nem constitui aprovação do grupo.

## Fundamento

A D-03 da I134 prevê atualizar o cenário numa v02 revista se mudar a informação clínica autorizada ao Auxiliar. A aplicação em fd7047b e o ST-WEB-F004-07 da I128 v02 já usam uma leitura reduzida. A API v04, EP-033/EP-034, e os Requisitos v03, RF036, descrevem essa regra e remetem para a deliberação 5 da Sprint Review S07, mas assinalam revisão e auditoria documentais pendentes. Confirmar a decisão formal antes de aprovar a alteração. A ata assinada referida não foi localizada na cópia local nesta preparação.

## Texto proposto

Regra: o Auxiliar consulta tratamentos e prescrições, só em leitura; as notas clínicas e o diagnóstico são omitidos no histórico, no detalhe e nas respostas da API.

Os passos, as contas e os dados de demonstração mantêm-se. Os critérios passam a ser:

1. Carla vê os registos do Bobi do mais recente para o mais antigo, com data, Veterinário e contagens de tratamentos e prescrições, sem diagnóstico.
2. No registo de 14/10/2026 vê a Dra. Ana, o tratamento «Limpeza auricular com solução fisiológica» e a prescrição «Gotas auriculares (fictício)», «3 gotas no ouvido esquerdo», «2 vezes por dia», durante 7 dias.
3. Carla não vê notas clínicas, diagnóstico, opções de criação/alteração clínica nem ligação para Vacinação. As respostas EP-033 e EP-034 também não incluem notasClinicas/diagnostico; a autorização de registo de apoio não alarga a leitura clínica.
4. A Rececionista não vê área clínica nem ligação para registo clínico na ficha do Bobi.

## Ações antes da sessão

Confirmar a decisão; incorporar o texto na I134 v02 com histórico e fontes atualizados; rever e aprovar a versão aplicável; identificar essa versão no relatório da sessão. Não atribuir resultados manuais com base nos ST.
