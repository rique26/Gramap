#!/usr/bin/env python3
"""Valida o schema Room exportado e bloqueia colunas que poderiam reter texto enviado."""

import json
import sys
from pathlib import Path


EXPECTED_COLUMNS = {
    "user_profiles": {"id", "displayName", "xpTotal"},
    "lesson_progress": {
        "lessonId", "currentAttemptId", "currentQuestionIndex", "startedAtEpochMillis",
        "completedAtEpochMillis", "firstCompletionXp",
    },
    "answers": {
        "id", "attemptId", "lessonId", "questionId", "selectedOptionIndex", "isCorrect",
        "answeredAtEpochMillis",
    },
    "error_occurrences": {
        "id", "origin", "lessonId", "questionId", "topicId", "occurredAtEpochMillis",
    },
    "review_items": {
        "id", "topicId", "fixedReviewQuestionId", "dueAtEpochMillis", "intervalIndex",
        "consecutiveCorrect", "isActive", "createdAtEpochMillis", "updatedAtEpochMillis",
    },
    "valid_quota_uses": {"id", "localDateEpochDay", "recordedAtEpochMillis"},
}
FORBIDDEN_COLUMN_PARTS = (
    "text", "trecho", "fragment", "hash", "snippet", "excerpt", "payload", "requestbody",
    "userinput", "correctiontext", "derivedidentifier",
)


def main() -> int:
    schema_root = Path(__file__).resolve().parents[1] / "shared" / "schemas"
    matches = []
    for schema_file in schema_root.rglob("*.json"):
        schema = json.loads(schema_file.read_text(encoding="utf-8"))
        database = schema.get("database", {})
        entities = database.get("entities", [])
        tables = {entity.get("tableName"): entity for entity in entities}
        if database.get("version") == 1 and set(EXPECTED_COLUMNS).issubset(tables):
            matches.append((schema_file, tables))

    if len(matches) != 1:
        raise AssertionError(f"Esperava um schema Room v1 com as seis tabelas; encontrados: {len(matches)}")

    schema_file, tables = matches[0]
    for table_name, expected in EXPECTED_COLUMNS.items():
        columns = {field.get("columnName") for field in tables[table_name].get("fields", [])}
        missing = expected - columns
        if missing:
            raise AssertionError(f"{table_name}: colunas ausentes: {sorted(missing)}")
        forbidden = {
            column for column in columns
            if any(part in column.replace("_", "").lower() for part in FORBIDDEN_COLUMN_PARTS)
        }
        if forbidden:
            raise AssertionError(f"{table_name}: colunas proibidas: {sorted(forbidden)}")

    review_unique_indexes = [
        index for index in tables["review_items"].get("indices", [])
        if index.get("unique") and set(index.get("columnNames", [])) == {"topicId", "fixedReviewQuestionId"}
    ]
    if len(review_unique_indexes) != 1:
        raise AssertionError("review_items precisa de chave única em tópico + questão fixa")

    occurrence_unique_indexes = [
        index for index in tables["error_occurrences"].get("indices", []) if index.get("unique")
    ]
    if occurrence_unique_indexes:
        raise AssertionError("error_occurrences não pode deduplicar erros repetidos")

    print(f"Schema validado: {schema_file}")
    print("Tabelas, colunas esperadas, deduplicação de revisão e privacidade conferidas.")
    return 0


if __name__ == "__main__":
    try:
        raise SystemExit(main())
    except (AssertionError, OSError, json.JSONDecodeError) as error:
        print(f"Falha na validação do schema: {error}", file=sys.stderr)
        raise SystemExit(1)
