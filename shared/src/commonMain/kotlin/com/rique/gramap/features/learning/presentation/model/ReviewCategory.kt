package com.rique.gramap.features.learning.presentation.model

internal enum class ReviewCategory {
    SPELLING,
    WORD_CLASSES,
    SYNTAX,
    AGREEMENT_AND_GOVERNMENT,
    PUNCTUATION,
    TEXT_AND_WRITING,
    OTHER,
}

internal fun reviewCategoryFor(topicId: String): ReviewCategory = when (topicId) {
    "acentuacao",
    "alicerce-fonetica-e-fonologia",
    "alicerce-encontros-vocalicos-e-silabas",
    "alicerce-ortografia",
    "alicerce-convencoes-da-escrita",
    "alicerce-palavras-que-confundem",
    "alicerce-revisao-de-o-alicerce" -> ReviewCategory.SPELLING

    "imperio-estrutura-das-palavras",
    "imperio-formacao-de-palavras",
    "imperio-substantivo-e-artigo",
    "imperio-adjetivo-e-numeral",
    "imperio-pronomes-pessoais",
    "imperio-outros-pronomes",
    "imperio-verbos-i",
    "imperio-verbos-ii",
    "imperio-adverbios-e-preposicoes",
    "imperio-conjuncoes-e-interjeicoes" -> ReviewCategory.WORD_CLASSES

    "engenharia-estrutura-da-frase",
    "engenharia-sujeito",
    "engenharia-predicado",
    "engenharia-transitividade",
    "engenharia-complementos-e-adjuntos",
    "engenharia-aposto-e-vocativo",
    "engenharia-vozes-verbais",
    "engenharia-colocacao-pronominal",
    "teia-coordenacao",
    "teia-subordinadas-substantivas",
    "teia-subordinadas-adjetivas",
    "teia-subordinadas-adverbiais-i",
    "teia-subordinadas-adverbiais-ii",
    "teia-oracoes-reduzidas",
    "teia-usos-de-que-e-se",
    "teia-revisao-do-periodo-composto" -> ReviewCategory.SYNTAX

    "concordancia-verbal",
    "engenharia-concordancia-nominal",
    "engenharia-regencia",
    "crase" -> ReviewCategory.AGREEMENT_AND_GOVERNMENT

    "alicerce-pontuacao-inicial",
    "teia-pontuacao-avancada" -> ReviewCategory.PUNCTUATION

    "alicerce-lingua-em-contexto",
    "mestrado-sentido-das-palavras",
    "mestrado-sentidos-implicitos",
    "mestrado-figuras-de-linguagem",
    "mestrado-funcoes-da-linguagem",
    "mestrado-coesao",
    "mestrado-coerencia-tipos-e-generos",
    "mestrado-vozes-no-texto",
    "mestrado-enunciacao-e-variacao",
    "mestrado-redacao-para-o-enem",
    "mestrado-revisao-e-desafio-final" -> ReviewCategory.TEXT_AND_WRITING

    else -> ReviewCategory.OTHER
}
