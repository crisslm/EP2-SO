# Comparação da coleta de revisão com a coleta do relatório

**Conclusão:** a nova execução reproduz o comportamento central da coleta usada no relatório: RW apresenta menor média nas 101 proporções, e a vantagem cresce em termos gerais com a participação dos leitores. Os valores não são idênticos, mas as diferenças entre médias são pequenas em escala absoluta.

## Integridade e ambiente

As duas coletas foram validadas: 10.100 registros individuais, 202 grupos de 50 repetições, 101 proporções, chaves únicas, leitores + escritores = 100, tempos positivos, repetições de 1 a 50, modo completo e marcador CONCLUIDO. Todas as médias e ganhos foram recalculados dos tempos individuais e coincidem com os CSV na tolerância de 0,000001. Os hashes da coleta original coincidem com a validação registrada na produção do relatório.

| Item | Coleta do relatório | Revisão |
| --- | --- | --- |
| Diretório | `dados/coleta-final-02/` | `dados/coleta-revisão/` |
| Data | 09/11/2026 | 10/11/2026 |
| Horário em São Paulo | 20:06:14–20:21:19 | 20:21:36–20:36:41 |
| Duração aproximada | 904,973 s | 904,734 s |

Os metadados coincidem para Java `27.0.1.0.2+1`, OpenJDK 64-Bit Server VM, Linux `7.2.15-1-omarchy`, arquitetura `amd64`, 12 processadores disponíveis à JVM e hash SHA-256 da base `2429cdead466d0de776c73f0576aadd69730fb830b11c12a4a4f6f345668bd32`. Isso não comprova igualdade de carga do sistema, condições térmicas ou estado do código, que não foram registrados.

## Comparação das médias

Cada diferença usa a mesma proporção e a mesma versão: Δ = revisão − original. A diferença absoluta média é a média de |Δ| nas 101 proporções, sem cancelamento entre aumentos e reduções. A diferença relativa usa a média original como denominador.

| Medida | RW | SL |
| --- | ---: | ---: |
| Diferença média com sinal (ms) | 0,060 | -0,109 |
| Diferença absoluta média (ms) | 0,285 | 0,203 |
| Mediana da diferença absoluta (ms) | 0,240 | 0,140 |
| Proporções com diferença absoluta ≤ 1 ms | 98/101 | 98/101 |
| Maior diferença absoluta | 1,58 ms, 60 leitores | 1,58 ms, 63 leitores |
| Maior diferença relativa absoluta | 5,14%, 100 leitores | 1,36%, 63 leitores |

O maior percentual de mudança em RW ocorre sobre um tempo pequeno: 7,78 → 8,18 ms com 100 leitores, aumento de somente 0,40 ms. A redução de tempo frente a SL continua alta nesse caso.

| Leitores / escritores | RW original (ms) | RW revisão (ms) | SL original (ms) | SL revisão (ms) | Ganho original (%) | Ganho revisão (%) |
| --- | ---: | ---: | ---: | ---: | ---: | ---: |
| 0/100 | 111,52 | 111,86 | 116,48 | 116,28 | 4,26 | 3,80 |
| 1/99 | 111,30 | 111,98 | 116,14 | 116,12 | 4,17 | 3,57 |
| 25/75 | 89,20 | 88,74 | 116,24 | 116,28 | 23,26 | 23,68 |
| 50/50 | 63,46 | 63,84 | 116,32 | 116,38 | 45,44 | 45,15 |
| 75/25 | 36,58 | 36,94 | 116,40 | 116,26 | 68,57 | 68,23 |
| 100/0 | 7,78 | 8,18 | 116,26 | 116,24 | 93,31 | 92,96 |

O menor ganho ocorre em 1 leitor/99 escritores nas duas coletas: 4,17% → 3,57%. O maior ocorre em 100 leitores/0 escritores: 93,31% → 92,96%. A mudança absoluta média do ganho é de 0,255 ponto percentual; a maior é de 1,413 ponto percentual, com 60 leitores.

![Comparação das médias e diferenças entre as duas coletas](graficos/comparacao-coletas.png)

As linhas usam todas as 101 proporções. O painel inferior amplia as diferenças; seu eixo vertical não é o tempo total da rodada. Fonte: elaboração própria a partir dos CSV das duas coletas.

## Dispersão e diferenças pontuais

Foi calculado o desvio-padrão amostral dos 50 tempos em cada grupo (divisor n − 1). A tabela resume a mediana desses 101 desvios por versão. Não é intervalo de confiança nem desvio dos tempos de todas as proporções misturadas.

| Versão | Mediana dos desvios-padrão: original (ms) | Revisão (ms) |
| --- | ---: | ---: |
| RW | 1,457 | 1,484 |
| SL | 0,683 | 0,730 |

As diferenças absolutas acima de 1 ms se restringem aos casos abaixo; todos continuam favoráveis a RW na comparação com SL da mesma coleta.

| Versão | Leitores | Original (ms) | Revisão (ms) | Δ (ms) |
| --- | ---: | ---: | ---: | ---: |
| RW | 28 | 85,36 | 86,66 | 1,30 |
| RW | 32 | 81,84 | 82,86 | 1,02 |
| RW | 60 | 53,14 | 54,72 | 1,58 |
| SL | 62 | 116,22 | 114,84 | -1,38 |
| SL | 63 | 116,42 | 114,84 | -1,58 |
| SL | 71 | 116,50 | 115,00 | -1,50 |

O grupo RW com 60 leitores teve maior dispersão na revisão: desvio-padrão de 1,40 → 4,12 ms, mediana de 53 → 54 ms e máximo de 55 → 72 ms. Isso ajuda a caracterizar a diferença de média, mas não identifica sua causa. Nenhuma rodada foi removida.

## Consequência para o relatório de entrega

A revisão sustenta a consistência observada das conclusões existentes. Os números do PDF continuam corretos para `coleta-final-02`; não há indicação de erro aritmético ou necessidade de substituí-los. A vantagem com 100 escritores também reapareceu (4,26% → 3,80%), mas sua causa continua não isolada.

Não foram alterados o PDF, seus fontes, a tabela de entrega ou os CSV. As duas execuções não foram combinadas em uma média de 100 repetições. Se a revisão for incorporada futuramente ao texto, deve ser identificada como uma segunda coleta, mantendo as limitações de ordem fixa RW–SL e ausência de aquecimento formal. Esta análise é descritiva, sem teste de significância ou alegação de equivalência estatística.

## Tabela completa de diferenças

L = leitores; E = escritores; O = original; R = revisão; G = redução percentual de RW frente a SL. Tempos e deltas em ms. ΔG em pontos percentuais. Valores arredondados somente para apresentação.

| L | E | RW O | RW R | ΔRW | SL O | SL R | ΔSL | G O (%) | G R (%) | ΔG (p.p.) |
| ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| 0 | 100 | 111,52 | 111,86 | 0,34 | 116,48 | 116,28 | -0,20 | 4,26 | 3,80 | -0,46 |
| 1 | 99 | 111,30 | 111,98 | 0,68 | 116,14 | 116,12 | -0,02 | 4,17 | 3,57 | -0,60 |
| 2 | 98 | 110,56 | 111,26 | 0,70 | 116,10 | 116,24 | 0,14 | 4,77 | 4,28 | -0,49 |
| 3 | 97 | 109,74 | 109,38 | -0,36 | 116,14 | 115,84 | -0,30 | 5,51 | 5,58 | 0,07 |
| 4 | 96 | 108,70 | 108,44 | -0,26 | 116,38 | 116,06 | -0,32 | 6,60 | 6,57 | -0,03 |
| 5 | 95 | 107,62 | 107,74 | 0,12 | 116,20 | 116,06 | -0,14 | 7,38 | 7,17 | -0,22 |
| 6 | 94 | 106,48 | 106,60 | 0,12 | 116,32 | 116,22 | -0,10 | 8,46 | 8,28 | -0,18 |
| 7 | 93 | 105,88 | 105,90 | 0,02 | 116,30 | 116,20 | -0,10 | 8,96 | 8,86 | -0,10 |
| 8 | 92 | 104,54 | 104,62 | 0,08 | 116,12 | 116,30 | 0,18 | 9,97 | 10,04 | 0,07 |
| 9 | 91 | 104,10 | 103,38 | -0,72 | 116,36 | 115,92 | -0,44 | 10,54 | 10,82 | 0,28 |
| 10 | 90 | 102,72 | 102,60 | -0,12 | 116,32 | 115,92 | -0,40 | 11,69 | 11,49 | -0,20 |
| 11 | 89 | 102,10 | 102,06 | -0,04 | 116,18 | 116,16 | -0,02 | 12,12 | 12,14 | 0,02 |
| 12 | 88 | 100,86 | 100,70 | -0,16 | 116,32 | 116,34 | 0,02 | 13,29 | 13,44 | 0,15 |
| 13 | 87 | 99,90 | 100,06 | 0,16 | 116,26 | 116,30 | 0,04 | 14,07 | 13,96 | -0,11 |
| 14 | 86 | 99,32 | 99,20 | -0,12 | 116,22 | 116,24 | 0,02 | 14,54 | 14,66 | 0,12 |
| 15 | 85 | 98,22 | 98,18 | -0,04 | 116,26 | 116,34 | 0,08 | 15,52 | 15,61 | 0,09 |
| 16 | 84 | 97,24 | 97,48 | 0,24 | 116,14 | 116,30 | 0,16 | 16,27 | 16,18 | -0,09 |
| 17 | 83 | 95,96 | 96,06 | 0,10 | 116,04 | 116,38 | 0,34 | 17,30 | 17,46 | 0,16 |
| 18 | 82 | 95,66 | 95,70 | 0,04 | 116,30 | 116,28 | -0,02 | 17,75 | 17,70 | -0,05 |
| 19 | 81 | 94,34 | 94,82 | 0,48 | 116,18 | 116,18 | 0,00 | 18,80 | 18,39 | -0,41 |
| 20 | 80 | 93,40 | 93,42 | 0,02 | 116,20 | 116,36 | 0,16 | 19,62 | 19,71 | 0,09 |
| 21 | 79 | 92,56 | 92,86 | 0,30 | 116,36 | 116,28 | -0,08 | 20,45 | 20,14 | -0,31 |
| 22 | 78 | 91,88 | 91,66 | -0,22 | 116,28 | 116,10 | -0,18 | 20,98 | 21,05 | 0,07 |
| 23 | 77 | 91,02 | 91,14 | 0,12 | 116,18 | 116,12 | -0,06 | 21,66 | 21,51 | -0,14 |
| 24 | 76 | 89,72 | 89,38 | -0,34 | 116,44 | 116,22 | -0,22 | 22,95 | 23,09 | 0,15 |
| 25 | 75 | 89,20 | 88,74 | -0,46 | 116,24 | 116,28 | 0,04 | 23,26 | 23,68 | 0,42 |
| 26 | 74 | 88,70 | 87,88 | -0,82 | 116,02 | 116,12 | 0,10 | 23,55 | 24,32 | 0,77 |
| 27 | 73 | 87,20 | 86,56 | -0,64 | 116,20 | 116,10 | -0,10 | 24,96 | 25,44 | 0,49 |
| 28 | 72 | 85,36 | 86,66 | 1,30 | 116,24 | 116,26 | 0,02 | 26,57 | 25,46 | -1,11 |
| 29 | 71 | 85,92 | 85,04 | -0,88 | 116,20 | 116,46 | 0,26 | 26,06 | 26,98 | 0,92 |
| 30 | 70 | 84,10 | 84,20 | 0,10 | 116,26 | 116,16 | -0,10 | 27,66 | 27,51 | -0,15 |
| 31 | 69 | 83,14 | 82,88 | -0,26 | 116,12 | 116,30 | 0,18 | 28,40 | 28,74 | 0,33 |
| 32 | 68 | 81,84 | 82,86 | 1,02 | 116,22 | 116,36 | 0,14 | 29,58 | 28,79 | -0,79 |
| 33 | 67 | 80,90 | 81,18 | 0,28 | 116,36 | 116,58 | 0,22 | 30,47 | 30,37 | -0,11 |
| 34 | 66 | 79,82 | 79,90 | 0,08 | 116,16 | 116,42 | 0,26 | 31,28 | 31,37 | 0,08 |
| 35 | 65 | 79,24 | 79,56 | 0,32 | 116,24 | 116,28 | 0,04 | 31,83 | 31,58 | -0,25 |
| 36 | 64 | 78,00 | 78,30 | 0,30 | 116,36 | 116,38 | 0,02 | 32,97 | 32,72 | -0,25 |
| 37 | 63 | 76,98 | 77,36 | 0,38 | 116,26 | 116,42 | 0,16 | 33,79 | 33,55 | -0,24 |
| 38 | 62 | 76,16 | 76,26 | 0,10 | 116,28 | 116,34 | 0,06 | 34,50 | 34,45 | -0,05 |
| 39 | 61 | 75,40 | 75,44 | 0,04 | 116,34 | 116,02 | -0,32 | 35,19 | 34,98 | -0,21 |
| 40 | 60 | 74,28 | 73,72 | -0,56 | 116,32 | 116,28 | -0,04 | 36,14 | 36,60 | 0,46 |
| 41 | 59 | 73,54 | 73,40 | -0,14 | 116,16 | 116,10 | -0,06 | 36,69 | 36,78 | 0,09 |
| 42 | 58 | 72,20 | 71,88 | -0,32 | 116,06 | 116,12 | 0,06 | 37,79 | 38,10 | 0,31 |
| 43 | 57 | 70,98 | 71,38 | 0,40 | 116,40 | 116,28 | -0,12 | 39,02 | 38,61 | -0,41 |
| 44 | 56 | 70,00 | 69,88 | -0,12 | 116,48 | 116,30 | -0,18 | 39,90 | 39,91 | 0,01 |
| 45 | 55 | 69,18 | 69,28 | 0,10 | 116,26 | 116,20 | -0,06 | 40,50 | 40,38 | -0,12 |
| 46 | 54 | 67,98 | 68,36 | 0,38 | 116,36 | 116,14 | -0,22 | 41,58 | 41,14 | -0,44 |
| 47 | 53 | 66,82 | 67,00 | 0,18 | 116,24 | 116,30 | 0,06 | 42,52 | 42,39 | -0,13 |
| 48 | 52 | 66,06 | 65,78 | -0,28 | 116,40 | 115,62 | -0,78 | 43,25 | 43,11 | -0,14 |
| 49 | 51 | 65,02 | 65,26 | 0,24 | 116,28 | 116,30 | 0,02 | 44,08 | 43,89 | -0,20 |
| 50 | 50 | 63,46 | 63,84 | 0,38 | 116,32 | 116,38 | 0,06 | 45,44 | 45,15 | -0,30 |
| 51 | 49 | 62,58 | 62,98 | 0,40 | 116,36 | 116,42 | 0,06 | 46,22 | 45,90 | -0,32 |
| 52 | 48 | 61,42 | 61,72 | 0,30 | 116,32 | 116,54 | 0,22 | 47,20 | 47,04 | -0,16 |
| 53 | 47 | 60,76 | 60,68 | -0,08 | 116,22 | 116,48 | 0,26 | 47,72 | 47,91 | 0,19 |
| 54 | 46 | 59,52 | 59,88 | 0,36 | 116,22 | 116,48 | 0,26 | 48,79 | 48,59 | -0,19 |
| 55 | 45 | 58,36 | 58,54 | 0,18 | 116,48 | 116,30 | -0,18 | 49,90 | 49,66 | -0,23 |
| 56 | 44 | 57,26 | 57,58 | 0,32 | 116,34 | 116,14 | -0,20 | 50,78 | 50,42 | -0,36 |
| 57 | 43 | 56,60 | 56,10 | -0,50 | 116,30 | 116,42 | 0,12 | 51,33 | 51,81 | 0,48 |
| 58 | 42 | 55,54 | 55,56 | 0,02 | 116,44 | 116,36 | -0,08 | 52,30 | 52,25 | -0,05 |
| 59 | 41 | 54,16 | 54,46 | 0,30 | 116,38 | 116,36 | -0,02 | 53,46 | 53,20 | -0,27 |
| 60 | 40 | 53,14 | 54,72 | 1,58 | 116,44 | 116,30 | -0,14 | 54,36 | 52,95 | -1,41 |
| 61 | 39 | 52,18 | 51,58 | -0,60 | 116,46 | 116,14 | -0,32 | 55,19 | 55,59 | 0,39 |
| 62 | 38 | 50,90 | 50,90 | 0,00 | 116,22 | 114,84 | -1,38 | 56,20 | 55,68 | -0,53 |
| 63 | 37 | 49,98 | 49,58 | -0,40 | 116,42 | 114,84 | -1,58 | 57,07 | 56,83 | -0,24 |
| 64 | 36 | 48,94 | 49,08 | 0,14 | 116,36 | 115,88 | -0,48 | 57,94 | 57,65 | -0,30 |
| 65 | 35 | 47,76 | 47,96 | 0,20 | 116,32 | 116,00 | -0,32 | 58,94 | 58,66 | -0,29 |
| 66 | 34 | 46,64 | 46,74 | 0,10 | 116,40 | 116,08 | -0,32 | 59,93 | 59,73 | -0,20 |
| 67 | 33 | 45,62 | 45,68 | 0,06 | 116,40 | 116,38 | -0,02 | 60,81 | 60,75 | -0,06 |
| 68 | 32 | 44,50 | 44,84 | 0,34 | 116,42 | 116,14 | -0,28 | 61,78 | 61,39 | -0,38 |
| 69 | 31 | 43,40 | 43,78 | 0,38 | 116,42 | 115,84 | -0,58 | 62,72 | 62,21 | -0,51 |
| 70 | 30 | 42,54 | 42,28 | -0,26 | 116,54 | 116,32 | -0,22 | 63,50 | 63,65 | 0,15 |
| 71 | 29 | 41,72 | 41,52 | -0,20 | 116,50 | 115,00 | -1,50 | 64,19 | 63,90 | -0,29 |
| 72 | 28 | 40,36 | 39,94 | -0,42 | 116,32 | 116,18 | -0,14 | 65,30 | 65,62 | 0,32 |
| 73 | 27 | 38,98 | 39,26 | 0,28 | 116,22 | 116,28 | 0,06 | 66,46 | 66,24 | -0,22 |
| 74 | 26 | 38,14 | 38,14 | 0,00 | 116,48 | 116,44 | -0,04 | 67,26 | 67,24 | -0,01 |
| 75 | 25 | 36,58 | 36,94 | 0,36 | 116,40 | 116,26 | -0,14 | 68,57 | 68,23 | -0,35 |
| 76 | 24 | 35,74 | 35,82 | 0,08 | 116,62 | 116,28 | -0,34 | 69,35 | 69,20 | -0,16 |
| 77 | 23 | 34,56 | 35,06 | 0,50 | 116,56 | 116,14 | -0,42 | 70,35 | 69,81 | -0,54 |
| 78 | 22 | 33,68 | 33,78 | 0,10 | 116,42 | 116,30 | -0,12 | 71,07 | 70,95 | -0,12 |
| 79 | 21 | 32,46 | 32,50 | 0,04 | 116,42 | 116,34 | -0,08 | 72,12 | 72,06 | -0,05 |
| 80 | 20 | 31,06 | 31,58 | 0,52 | 116,40 | 116,52 | 0,12 | 73,32 | 72,90 | -0,42 |
| 81 | 19 | 30,32 | 30,68 | 0,36 | 116,62 | 116,34 | -0,28 | 74,00 | 73,63 | -0,37 |
| 82 | 18 | 29,30 | 29,50 | 0,20 | 116,62 | 116,50 | -0,12 | 74,88 | 74,68 | -0,20 |
| 83 | 17 | 28,18 | 28,10 | -0,08 | 116,46 | 116,38 | -0,08 | 75,80 | 75,85 | 0,05 |
| 84 | 16 | 26,94 | 27,20 | 0,26 | 116,48 | 116,16 | -0,32 | 76,87 | 76,58 | -0,29 |
| 85 | 15 | 26,00 | 25,68 | -0,32 | 116,34 | 116,38 | 0,04 | 77,65 | 77,93 | 0,28 |
| 86 | 14 | 24,96 | 25,02 | 0,06 | 116,36 | 116,48 | 0,12 | 78,55 | 78,52 | -0,03 |
| 87 | 13 | 23,58 | 23,76 | 0,18 | 116,48 | 116,28 | -0,20 | 79,76 | 79,57 | -0,19 |
| 88 | 12 | 22,72 | 22,58 | -0,14 | 116,72 | 116,44 | -0,28 | 80,53 | 80,61 | 0,07 |
| 89 | 11 | 21,56 | 21,40 | -0,16 | 116,42 | 116,16 | -0,26 | 81,48 | 81,58 | 0,10 |
| 90 | 10 | 20,36 | 20,28 | -0,08 | 116,44 | 116,26 | -0,18 | 82,51 | 82,56 | 0,04 |
| 91 | 9 | 19,48 | 19,02 | -0,46 | 116,38 | 116,38 | 0,00 | 83,26 | 83,66 | 0,40 |
| 92 | 8 | 18,24 | 18,06 | -0,18 | 116,60 | 116,34 | -0,26 | 84,36 | 84,48 | 0,12 |
| 93 | 7 | 16,98 | 16,70 | -0,28 | 116,34 | 116,44 | 0,10 | 85,40 | 85,66 | 0,25 |
| 94 | 6 | 15,62 | 15,56 | -0,06 | 116,34 | 116,28 | -0,06 | 86,57 | 86,62 | 0,04 |
| 95 | 5 | 14,54 | 14,60 | 0,06 | 116,40 | 116,48 | 0,08 | 87,51 | 87,47 | -0,04 |
| 96 | 4 | 13,12 | 13,24 | 0,12 | 116,38 | 116,42 | 0,04 | 88,73 | 88,63 | -0,10 |
| 97 | 3 | 11,92 | 11,84 | -0,08 | 116,24 | 116,42 | 0,18 | 89,75 | 89,83 | 0,08 |
| 98 | 2 | 10,60 | 10,68 | 0,08 | 115,90 | 116,18 | 0,28 | 90,85 | 90,81 | -0,05 |
| 99 | 1 | 9,34 | 9,16 | -0,18 | 116,54 | 116,34 | -0,20 | 91,99 | 92,13 | 0,14 |
| 100 | 0 | 7,78 | 8,18 | 0,40 | 116,26 | 116,24 | -0,02 | 93,31 | 92,96 | -0,35 |

## Rastreabilidade

| Arquivo de entrada | SHA-256 |
| --- | --- |
| `dados/coleta-final-02/ambiente.txt` | `003e88a8a89ccb7eb5332a0a3f48257e49d55d563ca1e6bb4c4b090fc4d53ae6` |
| `dados/coleta-final-02/rodadas.csv` | `5d9d704e757b0ec440a0580dcf228d7ad4e61f03525cb205201f195c150ca2e0` |
| `dados/coleta-final-02/medias.csv` | `dacbb87bdebc30bd6d635b54d71c821494695a9cd351f7d48acc64f2b5a89098` |
| `dados/coleta-final-02/CONCLUIDO` | `4f2de859aa1796fc1a89a1fde392e40f2c93731b13a614453d707e41bb7ba891` |
| `dados/coleta-revisão/ambiente.txt` | `4e222b1ec89b65b3b98320ce0c3a9867c9f35d02ed2bf388740ee2ddc674ed03` |
| `dados/coleta-revisão/rodadas.csv` | `de8cfa7b5cefd31bc87afeb215275243ae6a0fe4ebfcd36852fe93256aa4d1f9` |
| `dados/coleta-revisão/medias.csv` | `a7c85c0200fd063c7a027d83197d7552d16fea65c95dde5a517895bfe96f1fec` |
| `dados/coleta-revisão/CONCLUIDO` | `5d4c7a274d76b5851aa2471ca89b02fd22f6817ca812e9a9c9c2efe7b1620760` |
| `relatorio-final.pdf` | `db6621ec3e18088a0577361236f38a66773c814d8d731450670e5cf0b6c910f7` |
| `relatorio-final.tex` | `eb9fa81216d115a032e627c8c0d9c85a67c3081673fefa7a47d190dc31692496` |
