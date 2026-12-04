# Arquivos internos extraídos para entrega M4

Os sete ZIPs internos foram extraídos sem alteração dos bytes dos ficheiros. Nenhum ZIP interno deve integrar o pacote final. O manifesto `m4-extracao-arquivos-internos-v01.json` identifica os caminhos e SHA-256 de todos os ficheiros extraídos e os hashes históricos dos arquivos.

As referências aos ZIPs em relatórios assinados e manifestos anteriores são históricas; esses documentos não foram alterados. Os arquivos de fontes originais estão nas pastas com sufixo `-extraido`. As evidências I125 estão em `04-artefactos-tecnicos/04.14-frontend-web/m4-v01/evidencias/`.

Os dois arquivos de trace do Playwright foram preservados como pastas com o mesmo nome sem `.zip`. O botão de abertura de trace do relatório HTML original espera o ZIP e deixa de funcionar nesta distribuição extraída. Permanecem disponíveis o relatório, as capturas, o contexto do erro e todos os ficheiros do trace. Para usar um visualizador que exija ZIP, é necessário recriar o arquivo fora da pasta de entrega, sem o incluir no ZIP final.
