# Relatório de avaliação do EP02

Enunciado: [ep02.pdf](../src/ep02.pdf). Relatório: [PDF](relatorio-final.pdf) e [fonte LaTeX](relatorio-final.tex).

A coleta oficial está concluída em `dados/coleta-final-02/`. Os nomes e números USP foram deixados como template por solicitação do usuário; editar `integrantes.tex` antes da entrega. Não é necessário executar novamente o benchmark.
`docs/` permanece ignorada pelo Git. Esta pasta contém a documentação versionada do experimento.

## Comandos

Na raiz, com Bash e JDK 21 ou superior:

```bash
bash scripts/test-benchmark.sh
bash scripts/test-collection.sh
bash scripts/run-benchmark.sh --smoke relatorio/dados/teste-local
```

Os dois primeiros comandos são verificações funcionais. O terceiro realiza somente seis rodadas de teste com a base real. O diretório de saída deve ser novo, e seu diretório pai deve existir.

Comando usado pelo usuário para a coleta oficial já concluída (não reexecutar):

```bash
bash scripts/run-benchmark.sh relatorio/dados/coleta-final-02
```

Sem `--smoke`, a coleta sempre realiza 101 proporções × 50 repetições × 2 implementações: 10.100 rodadas e 1.010.000 threads ao longo do experimento. Não depende de Maven, JFreeChart ou ambiente gráfico. Executar sem outros benchmarks/builds simultâneos; aguardar a mensagem de conclusão. A coleta oficial durou aproximadamente 15 minutos e 5 segundos em 09/11/2026. `dados/coleta-final/` é uma tentativa incompleta e não fornece resultados para o relatório.

## Arquivos de saída

- `rodadas.csv`: implementação, leitores, escritores, repetição e tempo individual em ms (10.100 registros na coleta completa).
- `medias.csv`: 101 registros com as médias RW/SL das 50 repetições e ganho percentual.
- `ambiente.txt`: modo, início, Java, SO, arquitetura, processadores disponíveis e hash da base.
- `CONCLUIDO`: criado por último; sua ausência significa que a coleta não deve ser tratada como concluída.

Os dados são acumulados em RAM, e os CSV são gravados somente após todas as medições. Nenhuma alteração de palavras da base é gravada. A execução aborta diante de erro de carga, falha de worker ou interrupção detectada pelo manager. Diretórios existentes são rejeitados, evitando sobrescrever medições anteriores. Falhas podem deixar metadados/arquivos parciais sem `CONCLUIDO`: usar outro diretório para tentar novamente. Em falha de worker ou interrupção, o coletor tenta preservar as rodadas já concluídas em `rodadas.csv`, marca `FALHOU` e não publica médias. Se a gravação também falhar, o erro é associado à falha original; a ausência de `CONCLUIDO` continua indicando coleta incompleta.

O modo `--smoke` é identificado em `ambiente.txt`, usa 0/100, 50/50 e 100/0 com uma repetição em cada versão e **não gera dados válidos para as conclusões finais**.

O ganho é `100 * (media_SL - media_RW) / media_SL`; positivo significa menor tempo com RW. Denominador zero deixa o campo vazio. As médias e o ganho usam ponto decimal independentemente da configuração regional.

## Rastreabilidade do enunciado

| ID | Requisito | Implementação / verificação |
| --- | --- | --- |
| R01 | 36.242 palavras em memória | `PopulateArray`: carga UTF-8 validada antes de publicar; testes de arquivo ausente, truncado e base real |
| R02 | 100 threads novas, arranjo aleatório | Managers criam workers em posições aleatórias vazias; teste das 101 proporções verifica contagens, estado NEW e identidades distintas |
| R03 | Iniciar na ordem do arranjo e aguardar todas | Laços de `start()`/`join()`; testes de interrupção e falha |
| R04 | 100 posições aleatórias; leitura local ou MODIFICADO | Quatro workers; testes de 100 acessos individuais, 10.000 por lote e valor escrito |
| R05 | Região crítica inclui os 100 acessos e sleep(1) | Revisão dos blocos `try/finally` RW e `synchronized` SL; pausa antes de liberar |
| R06 | RW com preferência a leitores | Teste de segundo leitor entrando com primeiro ativo e escritor aguardando; leitor bloqueia diante de escritor ativo |
| R07 | Exclusão de qualquer acesso no Single Lock | Todos os workers compartilham o mesmo monitor; teste de manager bloqueado no monitor e liberação após interrupção |
| R08 | Medir após criar e até o último término | `RWImplementation` e `SLImplementation` medem em torno de `start()` do manager, após `create()`; join/falhas testados |
| R09 | 101 proporções, 50 repetições em cada versão | Laços fixos do modo completo de `BenchmarkMain`; teste integrado do modo curto e médias CSV |
| R10 | Não gravar base; não fazer I/O desnecessário medido | Revisão dos workers; coletor grava os resultados após todas as rodadas |
| R11 | Tabelas/gráficos com médias e análise do ganho | `relatorio-final.pdf`: gráfico com 101 pontos por série, tabela completa das médias e reduções e análise dos ganhos |
| R12 | PDF com integrantes; ZIP com código | PDF compilado e fontes LaTeX; identificação mantida como template a pedido do usuário; ZIP e envio não solicitados |

A preferência adotada é a clássica: novos leitores não esperam escritores em fila quando não há escritor ativo. Não há garantia FIFO; escritores podem esperar enquanto leitores continuam entrando.

## Evidências e limites

Verificação em 09/11/2026, Java Temurin 27.0.1, compilação com `--release 21`:

- Os 17 testes preexistentes passaram após as alterações.
- Novos testes reproduziram falhas da carga e dos parâmetros antes da correção e passaram depois dela.
- Testes adicionais verificam concorrência de leitores, preferência, exclusão por escritor e acessos/valores individuais.
- Teste integrado executa seis rodadas com a base real, confere CSV/médias e rejeição de sobrescrita.
- Atualização em 10/11/2026: coleta integral concluída, com 10.100 rodadas e 101 médias recalculadas e conferidas. RW apresentou menor média em todas as proporções; reduções entre 4,17% e 93,31%. Ver `gerados/validacao-dados.json`. Os registros de testes acima são históricos; esta produção não reexecutou o benchmark.
- A entrada gráfica antiga `usp.Main` continua disponível, mas depende de Maven/JFreeChart e display. Maven está ausente neste ambiente; build Maven e janelas não foram validados. Isso não impede a coleta pelo novo script.
- A suíte própria é executada pelos scripts e não é automaticamente descoberta pelo Maven como JUnit.

## Edição e recompilação do relatório

1. Editar `integrantes.tex`: substituir os nomes e números, excluir as linhas não utilizadas e esvaziar `\AvisoIdentificacao` depois de preencher tudo. O enunciado admite até cinco integrantes. Atualizar também `pdfauthor` em `relatorio-final.tex`.
2. Compilar a partir da raiz com `bash relatorio/compilar.sh`. É necessário Tectonic ou uma instalação TeX Live com `abntex2`, `lmodern`, `microtype`, `geometry`, `graphicx`, `booktabs` e `amsmath`. Referências e formulário final foram removidos a pedido do usuário; `referencias.tex` foi preservado como arquivo histórico e não participa da compilação. Tectonic pode baixar pacotes no primeiro uso.
3. A compilação usa os arquivos já gerados em `gerados/` e `graficos/`; Python não é necessário para recompilar. Auxiliares e logs ficam em um diretório `/tmp/ep2-relatorio-build.*`. Havendo Poppler, o script rejeita PDFs fora do limite de 3–7 páginas antes de substituir o PDF principal.
4. Para regenerar os resultados, instalar `requirements.txt` em um ambiente virtual e executar `python relatorio/gerar-resultados.py`. O script valida completude, médias, ganhos e hash da base, gera os dois painéis da tabela e o gráfico vetorial. **Não modifica os CSV nem executa o benchmark.**
5. Para conferir o PDF: `python relatorio/verificar-pdf.py`. Para revisão visual: `pdftoppm -r 130 -png relatorio/relatorio-final.pdf /tmp/relatorio-pagina`. Repetir a inspeção após alterar a identificação, pois nomes longos podem mudar a paginação.

Fontes recompiláveis: `relatorio-final.tex`, `integrantes.tex`, `gerados/tabela-completa.tex` e `graficos/tempos-medios.pdf`. Os CSV oficiais, o gerador e a figura PNG também permanecem disponíveis nesta pasta. Não foi criado ZIP nem efetuado envio.

## Formatação ABNT adotada

Foi adotada a classe `abntex2`, configurada com base na **ABNT NBR 10719:2015**, com a estrutura adaptada ao pedido do usuário, em vez da estrutura de tese/dissertação da NBR 14724. Consulta da norma em 10/11/2026: [NBR 10719, cópia disponibilizada pela Escola GHC](https://escolaghc.ghc.com.br/mestradoprofissional/ABNT_NBR_10719_de_2015.pdf).

- A4, margens superior/esquerda de 3 cm e inferior/direita de 2 cm; texto em fonte serifada de 12 pt, espaçamento simples.
- Folha de rosto, resumo, sumário, introdução, desenvolvimento e considerações finais. As referências e o formulário de identificação foram retirados por solicitação expressa do usuário, inclusive do sumário. Capa externa opcional omitida. Não foram presumidas exigências adicionais de TCC ou de unidade/curso não informados.
- Folhas pré-textuais contadas sem número visível; numeração arábica visível a partir da página 4, no alto à direita.
- Títulos sem indicativo numérico centralizados, títulos numerados à esquerda; título do gráfico e da tabela acima, fonte e notas abaixo; tabela sem bordas verticais.
- Tabela completa em dois painéis com cabeçalhos próprios e corpo de 10 pt. Essa redução localizada mantém as 101 proporções em uma página, sem diminuir o texto de 12 pt. A edição adota o máximo autorizado de **7 páginas**, incluindo os elementos pré-textuais, para preservar a legibilidade.
- A autoria permanece na folha de rosto, com campos editáveis em `integrantes.tex`. O enunciado continua identificado no texto; não há seção de referências ao final, conforme solicitado.

A conformidade visual e os requisitos do experimento são registrados em `REVISAO-FINAL.md`. A identificação deve ser preenchida antes da entrega.

## Entrega prevista pelo enunciado

O enunciado indica 08/11/2026 como prazo, atribui 70% da nota ao relatório e prevê um arquivo `Nº USP.zip` com código Java e PDF, enviado por um integrante via eDisciplinas. Essa data não é a data real da coleta, que ocorreu em 09/11/2026. Esta tarefa produz os artefatos locais; empacotamento e envio ficam fora do escopo autorizado.

## Revisão independente

Revisão final pelo fluxo Superpowers em 09/11/2026: nenhum achado crítico. Os dois achados importantes foram tratados: documentação atualizada e preservação identificada do CSV parcial no caminho de falha, com teste RED→GREEN de interrupção. A revisão confirmou os contratos centrais e os laços do modo completo.

Limites de cobertura registrados pela revisão: não há teste isolado de escritor contra escritor, da posse do bloqueio durante o `sleep(1)`, nem de arquivo sem permissão ou preservação de destino preexistente em falha de carga. Os respectivos caminhos foram inspecionados; não se afirma cobertura automatizada desses casos.
