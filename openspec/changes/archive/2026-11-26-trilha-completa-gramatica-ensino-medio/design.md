# Desenho da trilha completa

## Contexto

O código possui um catálogo em memória com três lições, três tópicos e revisão fixa. O mapa renderiza uma fase para cada lição e a persistência usa IDs de lição, questão e tópico. O catálogo atual valida a presença obrigatória dos três formatos em cada lição. A revisão recebe um ID estável de questão fixa e a integração do corretor identifica erros por tópico.

A mudança `mapa-fases-exercicios-piloto` já descreve os formatos e o mapa em funcionamento e ainda está aberta. Sincronize e arquive essa mudança antes de aplicar esta proposta. Use as specs resultantes como base e preserve os requisitos individuais de interação de cada formato.

## Objetivos e limites

- Representar 5 mundos e 50 fases, com catálogo completo de 150 lições distribuído por lotes.
- Permitir manutenção editorial do curso sem editar listas extensas de chamadas Kotlin.
- Preservar aprendizado offline, IDs históricos, dados persistidos e a política de XP.
- Separar os rascunhos de autoria de pacotes aprovados e de versões efetivamente distribuídas.

O plano usa os formatos atuais da prática. Produção textual aberta aparece como atividade guiada no material editorial. Avaliação automática, tutoria de redação e ampliação do serviço de correção têm entregas próprias.

## Decisões

### Modelo e distribuição

Usar recursos locais versionados e validados antes do empacotamento. O manifesto guarda hierarquia, título, ordem, pré-requisitos e disponibilidade. Cada lição tem ID estável, versão de conteúdo, teoria e exemplo, seis questões e referência a uma revisão inédita. Cada questão tem ID próprio, tópico, gabarito e explicação. O conteúdo publicado viaja no pacote do app. Um catálogo remoto daria mais autonomia de distribuição, mas exigiria armazenamento, compatibilidade e recuperação novos.

Os códigos como `m01-f04-l03` identificam lugares na matriz editorial, não são posições que o repositório usa para identificar o progresso. Na primeira integração, atribuir IDs imutáveis baseados no conteúdo e usar a ordem como propriedade separada. Durante a importação, expandir as alternativas compartilhadas do documento para quatro alternativas por pergunta. Fixar a ordem das alternativas por versão e variar a posição correta entre itens novos. Não alterar ordem e significado de alternativas com respostas já persistidas.

### Navegação e progresso

Na Home, Continuar abre a tentativa pendente ou a próxima lição elegível. O mapa mostra fases e, após seleção, lista as lições da fase. Uma fase concluída tem todas as lições publicadas concluídas. A disponibilidade sequencial usa conclusão, não nota. A fase fechada por pré-requisito explica o que precisa ser concluído. O manifesto libera o mundo ou fase quando o lote aprovado tem conteúdo completo disponível. No piloto, a apresentação preserva os três acessos existentes enquanto a expansão é preparada.

Uma atualização pode elevar o total publicado. Calcular o progresso geral pelas lições do manifesto publicado e o progresso local pelo recorte indicado. Contar IDs únicos de lições concluídas. Mostrar quantidade e percentual juntos, com denominador e rótulo consistentes. No primeiro lote, mostrar as conclusões de crase e concordância fora do denominador da trilha enquanto essas duas lições estiverem disponíveis apenas como histórico do piloto. XP total continua histórico, independentemente da versão e do escopo exibido.

### Exercícios e revisão

Usar os três formatos segundo o objetivo. Um exercício de classificação ou interpretação pode ter quatro alternativas e uma única resposta. Montagem exige peças com sequência única. Caça ao erro exige um único trecho selecionável com erro intencional. A possibilidade de uma lição só com múltipla escolha substitui a exigência atual de todos os formatos em cada lição. A teoria e o exemplo aparecem antes do primeiro exercício e podem ser revisitados sem contar como resposta.

Registrar no catálogo a ligação entre um exercício de prática e a questão de revisão daquela habilidade na lição. A revisão pode usar mais de uma questão para um tópico quando há lições distintas. Errar novamente o mesmo par de tópico e questão reinicia o item já existente. O corretor de texto usa uma referência preferencial explícita por tópico da API. Uma mudança de ordenação do catálogo não muda essa referência. Para os três tópicos atuais, preservar os IDs preferenciais já usados.

### Histórico do piloto

| ID atual | Lugar editorial definitivo | Compatibilidade |
| --- | --- | --- |
| `alicerce-acentuacao` | `m01-f04-l03` · Hiatos, ditongos e acentos diferenciais | Preservar ID da lição, seis exercícios e revisão legados para tentativas em curso. |
| `alicerce-crase` | `m03-f11-l02` · Horários, locuções e casos comuns | Preservar ID, versão anterior e vínculo da revisão. |
| `alicerce-concordancia-verbal` | `m03-f09-l01` · Regra geral e núcleo | Preservar ID, versão anterior, XP e vínculo da revisão. |

O piloto de concordância também antecipa casos impessoais. O gabarito de um item legado sobre existência precisa de revisão editorial antes de reaparecer em novas tentativas, porque a frase admite tanto uma construção com “existem” quanto outra com “havia”. Manter o resultado histórico como foi registrado. Corrigir ou substituir o item em uma nova versão, com identidade distinta se mudar a interpretação da resposta.

Durante a expansão, manter acesso a tentativas e revisões do piloto mesmo quando as lições ainda não pertencem a um mundo publicável. Ao liberar a fase correspondente, contar a conclusão antiga no mesmo ID, sem novo XP. Uma nova versão de uma lição usa IDs novos quando muda a pergunta ou o gabarito, sem alterar o exercício de uma tentativa em andamento. Concluir o piloto não libera automaticamente as lições intermediárias ainda não estudadas.

## Riscos e como tratar

- **A ordem da trilha muda.** Derivar elegibilidade de pré-requisitos e conclusão registrada. Retomar a tentativa salva antes de consultar a nova ordem.
- **Opções ou explicações ambíguas.** Revisar a unicidade em contexto, testar distratores e substituir o item antes de aprovar o pacote.
- **Conteúdo preparado, porém não aprovado.** Controlar status por versão e impedir que rascunhos sejam empacotados como conteúdo disponível.
- **Maior volume na navegação.** Exibir um mundo e suas fases por vez, com acesso à lista da fase e posição atual.
- **Percentual diminui em expansão.** Manter o número de lições concluídas e deixar explícito o novo total disponível.

## Implantação

1. Registrar IDs históricos e exemplos de base com progresso parcial, XP e revisão pendente.
2. Introduzir o modelo com a configuração equivalente ao piloto e comprovar que os dados e as tentativas continuam legíveis, inclusive offline.
3. Publicar O Alicerce aprovado e validar atualização, fase concluída, bloqueios, retomada e denominador.
4. Publicar os demais mundos por lote aprovado, em ordem. Preservar o acesso ao material aceito pelo pacote já instalado, com IDs legados mantidos numa correção ou substituição de conteúdo.
