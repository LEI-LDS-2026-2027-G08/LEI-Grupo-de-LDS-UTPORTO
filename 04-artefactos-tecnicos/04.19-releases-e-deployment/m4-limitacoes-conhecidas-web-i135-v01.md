# Limitações conhecidas do frontend web - entrega m4 / I135

| Campo | Valor |
|---|---|
| Versão / data | v01 - 04/12/2026 |
| Origem | Simulação guiada I135; relatório v02; Issue #123 e PR #320 |
| Decisão comunicada | Ivan Cristiano Silva Mendes, responsável da I135 e líder do grupo |
| Tratamento nesta entrega | Documentar os resultados reais e entregar com as limitações observadas; sem novas correções ou repetições planeadas |
| Trabalho posterior | Sem compromisso de correção futura, prazo, executor ou tarefa posterior atribuída |

## Limitações e ocorrências

- **Sessão:** recarregamentos rápidos podem conduzir ao início de sessão. Causa não determinada; funcionamento normal e resultado da reprodução complementar descritos no relatório.
- **Auxiliar:** a página de preparação não oferece caminho para a ficha/histórico clínico do paciente. O AT-WEB-17 não foi concluído e mantém resultado Não aceite. Não se concluiu sobre autorização da API ou acesso por endereço direto.
- **Especificação:** o AT-WEB-17 da I134 v01 pede notas clínicas e diagnóstico ao Auxiliar, em divergência com a leitura reduzida descrita na implementação e I128 v02. A divergência é mantida explícita nesta entrega.
- **Vacinação:** o primeiro registo ficou sem intervalo; uma nova administração com 365 dias apresentou a próxima data correta. Causa do primeiro resultado por determinar; não se declara correção de código.
- **Evidência e processo:** sessão realizada por Ivan sem registador humano; independência e rastreabilidade após reinício não certificadas, com lacunas de capturas identificadas no relatório.

## Efeito na conclusão

A aceitação global não foi demonstrada. Documentar estas limitações não converte um cenário Não aceite em Aceite nem substitui revisão e auditoria. Este ficheiro é um anexo das limitações observadas na I135, não uma afirmação de que as Notas de Versão finais do sistema estão aprovadas.
