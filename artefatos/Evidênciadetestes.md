# Evidência de Testes da Aplicação

A aplicação foi submetida a testes funcionais baseados nas principais User Stories implementadas. A tabela abaixo apresenta os cenários testados, os resultados esperados, os resultados obtidos e o status de cada teste.

## Tabela de Execução de Testes

| ID | User Story | Cenário de Teste | Resultado Esperado | Resultado Obtido | Status |
|----|------------|------------------|--------------------|------------------|--------|
| CT01 | US002 | Cadastrar ocorrência e exibir recomendação | Recomendação aparece na mesma tela com rastreador e recursos | A recomendação foi exibida corretamente na interface | ✅ Passou |
| CT02 | US003 | Visualizar focos no mapa com cores de prioridade | Focos exibidos com cores (vermelho, laranja, amarelo) | Focos apareceram corretamente com diferenciação por cor | ✅ Passou |
| CT03 | US003 | Interagir com o mapa (zoom e pan) | Mapa permite navegação mantendo clareza visual | Zoom e movimentação funcionaram corretamente | ✅ Passou |
| CT04 | US004 | Visualizar painel executivo com métricas | Exibição de cards com ocorrências e status | Os cards foram exibidos corretamente com os dados esperados | ✅ Passou |
| CT05 | Melhoria do sistema | Cadastrar múltiplas ocorrências em um único fluxo | Permitir múltiplas ocorrências com sugestões associadas | Sistema permitiu múltiplos cadastros e exibiu corretamente as sugestões | ✅ Passou |
| CT06 | US005 | Buscar e filtrar ocorrências no histórico | Lista filtrada por texto, núcleo, fazenda ou período | Filtros funcionaram corretamente e exibiram dados coerentes | ✅ Passou |
| CT07 | US008 | Exportar dados em CSV | Arquivo CSV gerado com dados estruturados | CSV foi exportado corretamente com os dados esperados | ✅ Passou |
| CT08 | US009 | Adicionar/editar rastreador | Cadastro ou edição atualiza corretamente os dados | Rastreador foi salvo/atualizado e exibido na tabela | ✅ Passou |

---

## Conclusão dos Testes

Os testes realizados demonstram que as principais funcionalidades do sistema estão operando corretamente, cobrindo os fluxos essenciais tanto do operador quanto do gestor:

- Exibição de recomendações de alocação (US002)  
- Visualização e interação com o mapa (US003)  
- Monitoramento via painel executivo (US004)  
- Consulta e análise de ocorrências (US005)  
- Exportação de dados (US008)  
- Gerenciamento de rastreadores (US009)  

Os resultados indicam que o sistema está funcional, consistente com os requisitos definidos.