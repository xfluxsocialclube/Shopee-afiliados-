# XFLUX Shopee Afiliados

Aplicativo Android gratuito para acompanhar resultados de afiliado com dados importados pelo próprio usuário.

## Primeira versão
- Painel com cliques, pedidos, itens, vendas e comissão.
- Gráficos por dia e comparativos por período.
- Importação local de CSV (sem enviar relatórios para servidores).
- Histórico de importações e indicadores calculados a partir dos dados disponíveis.
- Estrutura preparada para relatórios, metas, ranking de produtos e vídeos.

> Os números só serão apresentados como reais quando vierem de uma importação do usuário. A versão inicial não simula conexão oficial com a Shopee nem inventa dados.

## Importação
Use o modelo `docs/modelo-importacao.csv`. A disponibilidade de colunas depende do relatório exportado pela Shopee; a tela de importação orienta o mapeamento.

## Build
O GitHub Actions instala o Gradle 8.9 e compila o APK de debug. O arquivo fica disponível em Actions → workflow → Artifacts.
