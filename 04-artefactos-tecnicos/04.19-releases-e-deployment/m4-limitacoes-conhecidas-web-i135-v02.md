# Limitações conhecidas do frontend web - fonte para as Notas finais I056

| Campo | Valor |
|---|---|
| Versão / data | v02 - 04/12/2026 |
| Origem | I135 #123, relatório v03 e revisão do PR #320 |
| Destino | I056 #137; m4-notas-release-v02.md, secção Limitações conhecidas |
| Tratamento nesta entrega | Limitações/ocorrências documentadas; sem correção adicional do produto nesta I135 e sem compromisso de implementação posterior |
| Estado | Fonte de integração encaminhada à I056; não substitui nem declara aprovadas as Notas finais |

## Registo a integrar pela I056

| ID | Issue própria | Texto e decisão a considerar nas Notas finais |
|---|---|---|
| D-01 | [#321](https://github.com/LEI-LDS-2026-2027-G08/LEI-Grupo-de-LDS-UTPORTO/issues/321) | Perda de sessão com recarregamentos rápidos; média, ocorrência funcional. Limitação/ocorrência conhecida, sem correção nesta entrega. Causa por determinar; não reproduzida no Chrome do Revisor. I056 #137: registar contexto, métodos e diferença de reprodução. |
| D-02 | [#322](https://github.com/LEI-LDS-2026-2027-G08/LEI-Grupo-de-LDS-UTPORTO/issues/322) | Caminho para histórico clínico em falta no Auxiliar; alta, navegação. Limitação conhecida. O acesso direto funciona segundo o Revisor; falta navegação a partir da preparação. AT-WEB-17 Não aceite. I056 #137: indicar o percurso indisponível e a existência de acesso direto. |
| D-03 | [#323](https://github.com/LEI-LDS-2026-2027-G08/LEI-Grupo-de-LDS-UTPORTO/issues/323) | Guião AT-WEB-17 diverge da leitura reduzida; alta, documental. Divergência documentada; sem alteração retroativa do guião ou ampliação de permissões. I056 #137: identificar restrições e diferença para a I134 v01. |
| D-04 | [#324](https://github.com/LEI-LDS-2026-2027-G08/LEI-Grupo-de-LDS-UTPORTO/issues/324) | Primeira vacinação sem intervalo; média, ocorrência por esclarecer. Preservar ambos os registos e a repetição independente correta; não reproduzida pelo Revisor. I056 #137: ocorrência de causa indeterminada, sem declarar defeito ou correção confirmados. |
| D-05 | [#325](https://github.com/LEI-LDS-2026-2027-G08/LEI-Grupo-de-LDS-UTPORTO/issues/325) | Dados adaptados e lacunas de capturas; baixa, evidência/processo. Entregar o conjunto disponível e discriminar as lacunas. I056 #137: nota sobre o alcance das evidências de aceitação, sem apresentar estas lacunas como defeito funcional. |
| D-06 | [#326](https://github.com/LEI-LDS-2026-2027-G08/LEI-Grupo-de-LDS-UTPORTO/issues/326) | Sessão individual e rastreabilidade após reinício; alta, processo. Descrever a sessão efetiva e os limites de CG-01/CG-06, sem justificar a ausência dos colegas. I056 #137: indicar o alcance da validação de aceitação, sem certificação indevida. |
| D-07 | [#327](https://github.com/LEI-LDS-2026-2027-G08/LEI-Grupo-de-LDS-UTPORTO/issues/327) | Destino após início de sessão de outro perfil; baixa, usabilidade. Limitação conhecida, sem correção nesta entrega; não houve acesso indevido. AT-WEB-01 Aceite com desvio. I056 #137: registar possibilidade de Acesso negado após mudança de perfil e necessidade de escolher uma opção permitida do menu. |

## Alcance e validação

Firefox corresponde à execução de Ivan; Chrome/Windows 11 corresponde à reprodução do Revisor em 284ec16; a reprodução automática inicial foi em Chromium/Playwright. D-01 e D-04 não se reproduziram no Chrome do Revisor, pelo que a causa permanece indeterminada. O acesso direto do Auxiliar à ficha/histórico foi confirmado pelo Revisor: D-02 descreve a falta de navegação.

O resultado global permanece aceitação não demonstrada. D-05 e D-06 descrevem limitações da evidência e do protocolo da simulação, não defeitos funcionais do produto. A I056 deve sintetizar essa distinção sem apresentar o conjunto como certificação de aceitação. A auditoria confirma a inclusão efetiva destas limitações nas Notas de Release finais antes de declarar CG-03 cumprido.
