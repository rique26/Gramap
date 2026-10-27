# Procedimento editorial do conteúdo piloto

## Responsabilidades

- **Autoria:** prepara cada questão, suas quatro alternativas, a resposta correta, o tópico gramatical, a explicação e a referência usada na revisão.
- **Revisão gramatical:** uma pessoa diferente da autoria confere se a questão pertence ao tópico, se há exatamente uma resposta correta e se a explicação está correta e compreensível.
- **Aprovação final:** cabe à pessoa designada como **Responsável editorial do MVP**. Essa pessoa aprova a versão exata do catálogo que será publicada; sem uma aprovação registrada, o conteúdo não pode ser incluído em uma versão distribuída.

A designação nominal do Responsável editorial deve constar no registro da versão do catálogo antes da publicação. A responsabilidade não é transferida automaticamente para a autoria da questão.

## Fluxo antes da publicação

1. A autoria registra a questão, as alternativas, a resposta correta, o tópico e uma explicação curta, além da referência consultada.
2. A revisão gramatical verifica a adequação ao tópico, a unicidade da resposta correta, a plausibilidade das alternativas e a precisão da explicação. Questões com correções voltam à autoria e passam por nova revisão.
3. A pessoa responsável pelo catálogo executa `PilotCatalogTest` e confirma que cada lição contém de 3 a 6 questões, cada questão tem quatro alternativas e uma resposta válida, todos os tópicos usados têm questão fixa de revisão e não há campos obrigatórios vazios.
4. O Responsável editorial do MVP confere que todas as questões da versão passaram pela autoria e pela revisão, registra a aprovação do catálogo e autoriza a inclusão daquela versão no pacote do app.
5. O registro da aprovação acompanha a versão do catálogo e identifica o responsável editorial, a pessoa revisora, a referência da versão aprovada e a data. Qualquer alteração posterior exige nova revisão e aprovação.

## Critério de bloqueio

Uma questão sem autoria identificável, revisão gramatical concluída, resposta correta validada, explicação revisada ou aprovação editorial permanece fora do catálogo distribuído. A validação automática verifica estrutura e consistência; ela não substitui a revisão humana nem a aprovação editorial.
