package com.rique.gramap.features.learning.data.catalog

import com.rique.gramap.features.learning.domain.model.CatalogQuestion
import com.rique.gramap.features.learning.domain.model.GrammarTopic
import com.rique.gramap.features.learning.domain.model.LearningCatalog
import com.rique.gramap.features.learning.domain.model.CurriculumLesson
import com.rique.gramap.features.learning.domain.model.PhraseBuildingExercise
import com.rique.gramap.features.learning.domain.model.PhrasePiece
import com.rique.gramap.features.learning.domain.model.ErrorHuntExercise
import com.rique.gramap.features.learning.domain.model.ErrorHuntSpan

/** Catálogo fixo e empacotado do piloto; nenhuma questão é gerada durante o uso. */
object PilotCatalog {
    val content = LearningCatalog(
        preferredReviewByTopic = mapOf(
            "acentuacao" to "revisao-acentuacao-01",
            "crase" to "revisao-crase-01",
            "concordancia-verbal" to "revisao-concordancia-01",
        ),
        topics = listOf(
            GrammarTopic(id = "acentuacao", name = "Acentuação gráfica"),
            GrammarTopic(id = "crase", name = "Crase"),
            GrammarTopic(id = "concordancia-verbal", name = "Concordância verbal"),
        ),
        lessons = listOf(
            CurriculumLesson(
                id = "alicerce-acentuacao",
                title = "Acentuação gráfica",
                theme = "O Alicerce",
                questions = listOf(
                    CatalogQuestion(
                        id = "acentuacao-01",
                        prompt = "Complete: “Ela não ___ participar da reunião ontem.”",
                        options = listOf("pôde", "pode", "podê", "pôde-se"),
                        correctOptionIndex = 0,
                        topicId = "acentuacao",
                        explanation = "“Pôde” é a forma do passado; “pode”, sem acento, indica o presente.",
                    ),
                    CatalogQuestion(
                        id = "acentuacao-02",
                        prompt = "Em qual palavra o acento agudo marca um hiato?",
                        options = listOf("saúde", "caixa", "pai", "muito"),
                        correctOptionIndex = 0,
                        topicId = "acentuacao",
                        explanation = "Em “saúde”, o u tônico fica separado da vogal anterior: sa-ú-de.",
                    ),
                    CatalogQuestion(
                        id = "acentuacao-03",
                        prompt = "Qual é a grafia atual do substantivo que significa ‘ato de voar’?",
                        options = listOf("voo", "vôo", "voô", "vóo"),
                        correctOptionIndex = 0,
                        topicId = "acentuacao",
                        explanation = "Depois do Acordo Ortográfico, “voo” não recebe acento circunflexo.",
                    ),
                    CatalogQuestion(
                        id = "acentuacao-04",
                        prompt = "Complete: “Vou ___ a mesa para o jantar.”",
                        options = listOf("pôr", "por", "pó", "pô"),
                        correctOptionIndex = 0,
                        topicId = "acentuacao",
                        explanation = "O verbo “pôr” recebe acento para se distinguir da preposição “por”.",
                    ),
                    PhraseBuildingExercise(
                        id = "acentuacao-frase-01",
                        prompt = "Monte a frase com a forma verbal que indica passado.",
                        pieces = listOf(PhrasePiece("sujeito", "Ela"), PhrasePiece("verbo", "pôde"), PhrasePiece("complemento", "participar ontem.")),
                        correctPieceIds = listOf("sujeito", "verbo", "complemento"), topicId = "acentuacao",
                        explanation = "“Pôde” é a forma do passado do verbo poder.",
                    ),
                    ErrorHuntExercise(
                        id = "acentuacao-erro-01", prompt = "Toque no trecho com erro de acentuação.",
                        spans = listOf(ErrorHuntSpan("inicio", "O"), ErrorHuntSpan("erro", "vôo"), ErrorHuntSpan("fim", "do avião atrasou por causa da chuva.")),
                        targetSpanId = "erro", correction = "voo", topicId = "acentuacao",
                        explanation = "“Voo” perdeu o acento circunflexo com o Acordo Ortográfico.",
                    ),
                ),
            ),
            CurriculumLesson(
                id = "alicerce-crase",
                title = "Crase em situações comuns",
                theme = "O Alicerce",
                questions = listOf(
                    CatalogQuestion(
                        id = "crase-01",
                        prompt = "Complete: “Enviei a mensagem ___ professora.”",
                        options = listOf("à", "a", "há", "á"),
                        correctOptionIndex = 0,
                        topicId = "crase",
                        explanation = "O verbo “enviar” pede a preposição a; antes de “a professora”, ocorre a contração à.",
                    ),
                    CatalogQuestion(
                        id = "crase-02",
                        prompt = "Complete: “Chegarei ___ partir das nove.”",
                        options = listOf("à", "a", "há", "á"),
                        correctOptionIndex = 1,
                        topicId = "crase",
                        explanation = "A expressão fixa “a partir de” é escrita sem crase.",
                    ),
                    CatalogQuestion(
                        id = "crase-03",
                        prompt = "Complete: “O atendimento começa ___ 8h.”",
                        options = listOf("as", "às", "à", "há"),
                        correctOptionIndex = 1,
                        topicId = "crase",
                        explanation = "Na indicação de horas determinadas, usa-se a preposição com artigo: às 8h.",
                    ),
                    CatalogQuestion(
                        id = "crase-04",
                        prompt = "Em qual frase a crase está empregada corretamente?",
                        options = listOf(
                            "Voltei à escola depois do almoço.",
                            "Entreguei o documento à ele.",
                            "Comecei à estudar cedo.",
                            "Ficamos frente à frente.",
                        ),
                        correctOptionIndex = 0,
                        topicId = "crase",
                        explanation = "“Voltar” rege a preposição a e “escola” admite o artigo a; a contração é à.",
                    ),
                    PhraseBuildingExercise(
                        id = "crase-frase-01", prompt = "Monte a frase com a indicação correta de horário.",
                        pieces = listOf(PhrasePiece("a", "A reunião"), PhrasePiece("b", "começa"), PhrasePiece("c", "às 8h.")),
                        correctPieceIds = listOf("a", "b", "c"), topicId = "crase",
                        explanation = "Em horas determinadas, usa-se crase: “às 8h”.",
                    ),
                    ErrorHuntExercise(
                        id = "crase-erro-01", prompt = "Toque no trecho com uso indevido da crase.",
                        spans = listOf(ErrorHuntSpan("inicio", "Entreguei o documento"), ErrorHuntSpan("erro", "à ele"), ErrorHuntSpan("fim", "ontem.")),
                        targetSpanId = "erro", correction = "a ele", topicId = "crase",
                        explanation = "Não ocorre crase antes de pronome pessoal: o correto é “a ele”.",
                    ),
                ),
            ),
            CurriculumLesson(
                id = "alicerce-concordancia-verbal",
                title = "Concordância verbal",
                theme = "O Alicerce",
                questions = listOf(
                    CatalogQuestion(
                        id = "concordancia-01",
                        prompt = "Complete: “Os relatórios ___ prontos.”",
                        options = listOf("está", "estão", "esteja", "estará"),
                        correctOptionIndex = 1,
                        topicId = "concordancia-verbal",
                        explanation = "O sujeito “os relatórios” está no plural; o verbo também fica no plural: “estão”.",
                    ),
                    CatalogQuestion(
                        id = "concordancia-02",
                        prompt = "Complete: “___ dois anos que ela trabalha aqui.”",
                        options = listOf("Faz", "Fazem", "Faziam", "Fizeram"),
                        correctOptionIndex = 0,
                        topicId = "concordancia-verbal",
                        explanation = "O verbo “fazer”, indicando tempo decorrido, é impessoal e fica na 3ª pessoa do singular.",
                    ),
                    CatalogQuestion(
                        id = "concordancia-03",
                        prompt = "Complete: “___ bons motivos para revisar o texto.”",
                        options = listOf("Existe", "Existem", "Haviam", "Havia"),
                        correctOptionIndex = 1,
                        topicId = "concordancia-verbal",
                        explanation = "O verbo “existir” concorda com o sujeito plural “bons motivos”.",
                    ),
                    CatalogQuestion(
                        id = "concordancia-04",
                        prompt = "Qual frase apresenta concordância verbal adequada?",
                        options = listOf(
                            "A turma chegaram cedo.",
                            "Os aluno chegou cedo.",
                            "Nós revisamos o texto antes de enviar.",
                            "As mensagens foi enviada ontem.",
                        ),
                        correctOptionIndex = 2,
                        topicId = "concordancia-verbal",
                        explanation = "O sujeito “nós” e o verbo “revisamos” estão ambos na 1ª pessoa do plural.",
                    ),
                    PhraseBuildingExercise(
                        id = "concordancia-frase-01", prompt = "Monte a frase com a concordância adequada.",
                        pieces = listOf(PhrasePiece("sujeito", "Os relatórios"), PhrasePiece("verbo", "estão"), PhrasePiece("predicativo", "prontos.")),
                        correctPieceIds = listOf("sujeito", "verbo", "predicativo"), topicId = "concordancia-verbal",
                        explanation = "O sujeito plural “os relatórios” pede o verbo “estão” no plural.",
                    ),
                    ErrorHuntExercise(
                        id = "concordancia-erro-01", prompt = "Toque no trecho em que o verbo não concorda com o sujeito.",
                        spans = listOf(ErrorHuntSpan("inicio", "As mensagens"), ErrorHuntSpan("erro", "foi enviada"), ErrorHuntSpan("fim", "ontem.")),
                        targetSpanId = "erro", correction = "foram enviadas", topicId = "concordancia-verbal",
                        explanation = "O sujeito plural “as mensagens” exige “foram enviadas”.",
                    ),
                ),
            ),
        ),
        reviewQuestions = listOf(
            CatalogQuestion(
                id = "revisao-acentuacao-01",
                prompt = "Escolha a forma correta: “Ontem, ela não ___ comparecer.”",
                options = listOf("pôde", "pode", "podê", "pôde-se"),
                correctOptionIndex = 0,
                topicId = "acentuacao",
                explanation = "“Pôde” indica passado e leva acento circunflexo; “pode” indica presente.",
            ),
            CatalogQuestion(
                id = "revisao-crase-01",
                prompt = "Complete: “A encomenda foi entregue ___ recepcionista.”",
                options = listOf("à", "a", "há", "á"),
                correctOptionIndex = 0,
                topicId = "crase",
                explanation = "O verbo “entregar” rege a preposição a; antes de “a recepcionista”, ocorre crase.",
            ),
            CatalogQuestion(
                id = "revisao-concordancia-01",
                prompt = "Complete: “As instruções ___ disponíveis no portal.”",
                options = listOf("está", "estão", "esteja", "estará"),
                correctOptionIndex = 1,
                topicId = "concordancia-verbal",
                explanation = "O sujeito plural “as instruções” exige o verbo no plural: “estão”.",
            ),
        ),
    )
}
