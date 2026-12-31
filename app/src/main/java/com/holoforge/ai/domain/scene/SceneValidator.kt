package com.holoforge.ai.domain.scene

/** Stable machine-readable validation categories for UI and future provider adapters. */
enum class SceneViolationCode {
    UNSUPPORTED_SCHEMA_VERSION,
    INVALID_ID,
    REQUIRED_TEXT,
    TEXT_TOO_LONG,
    INVALID_COUNT,
    DUPLICATE_ID,
    UNSUPPORTED_ENTITY_KIND,
    UNSUPPORTED_RELATIONSHIP_KIND,
    INVALID_RELATIONSHIP,
    NON_FINITE_NUMBER,
    NUMBER_OUT_OF_RANGE,
    UNKNOWN_ENTITY_REFERENCE,
}

data class SceneViolation(
    val path: String,
    val code: SceneViolationCode,
    val message: String,
)

sealed interface SceneValidationResult {
    data class Valid(val scene: ValidatedScene) : SceneValidationResult
    data class Invalid(val violations: List<SceneViolation>) : SceneValidationResult
}

/** Marker type for a scene snapshot that passed [SceneValidator.validate]. */
class ValidatedScene internal constructor(val spec: SceneSpec)

/**
 * Validates typed scene data before it can cross into the rendering layer.
 * This class intentionally has no Android, Compose, serialization, or PICO dependency.
 */
object SceneValidator {
    const val CURRENT_SCHEMA_VERSION = 1
    const val MAX_ENTITIES = 64
    const val MAX_OBJECTIVES = 8
    const val MAX_STEPS = 24
    const val MAX_RELATIONSHIPS = 128
    const val MAX_TITLE_LENGTH = 100
    const val MAX_SUBJECT_LENGTH = 80
    const val MAX_OBJECTIVE_LENGTH = 180
    const val MAX_EXPLANATION_LENGTH = 500
    const val MAX_LABEL_LENGTH = 80
    const val MAX_DESCRIPTION_LENGTH = 300

    private const val MIN_POSITION_METERS = -10f
    private const val MAX_POSITION_METERS = 10f
    private const val MIN_SCALE = 0.01f
    private const val MAX_SCALE = 3f
    private val idPattern = Regex("[a-z0-9_]{1,80}")

    fun validate(scene: SceneSpec): SceneValidationResult {
        val violations = mutableListOf<SceneViolation>()

        if (scene.schemaVersion != CURRENT_SCHEMA_VERSION) {
            violations += SceneViolation(
                path = "schemaVersion",
                code = SceneViolationCode.UNSUPPORTED_SCHEMA_VERSION,
                message = "Only scene schema version $CURRENT_SCHEMA_VERSION is supported.",
            )
        }
        validateId("id", scene.id, violations)
        validateRequiredText("title", scene.title, MAX_TITLE_LENGTH, violations)
        validateRequiredText("subject", scene.subject, MAX_SUBJECT_LENGTH, violations)
        validateCount("entities", scene.entities.size, 1, MAX_ENTITIES, violations)
        validateCount("objectives", scene.objectives.size, 1, MAX_OBJECTIVES, violations)
        validateCount("steps", scene.steps.size, 1, MAX_STEPS, violations)
        validateCount("relationships", scene.relationships.size, 0, MAX_RELATIONSHIPS, violations)

        validateUniqueIds("entities", scene.entities.map { it.id }, violations)
        validateUniqueIds("steps", scene.steps.map { it.id }, violations)
        validateUniqueIds("relationships", scene.relationships.map { it.id }, violations)

        scene.entities.forEachIndexed { index, entity ->
            val path = "entities[$index]"
            validateId("$path.id", entity.id, violations)
            if (SceneEntityKind.fromWireValue(entity.kind) == null) {
                violations += SceneViolation(
                    path = "$path.kind",
                    code = SceneViolationCode.UNSUPPORTED_ENTITY_KIND,
                    message = "Entity kind is not in the app-owned allowlist.",
                )
            }
            validatePosition("$path.positionMeters", entity.positionMeters, violations)
            validateScale("$path.scale", entity.scale, violations)
            entity.label?.let { validateOptionalText("$path.label", it, MAX_LABEL_LENGTH, violations) }
            entity.description?.let {
                validateOptionalText("$path.description", it, MAX_DESCRIPTION_LENGTH, violations)
            }
        }

        scene.objectives.forEachIndexed { index, objective ->
            validateRequiredText("objectives[$index]", objective, MAX_OBJECTIVE_LENGTH, violations)
        }

        val knownEntityIds = scene.entities.mapTo(mutableSetOf()) { it.id }
        scene.relationships.forEachIndexed { index, relationship ->
            val path = "relationships[$index]"
            validateId("$path.id", relationship.id, violations)
            if (SceneRelationshipKind.fromWireValue(relationship.kind) == null) {
                violations += SceneViolation(
                    path = "$path.kind",
                    code = SceneViolationCode.UNSUPPORTED_RELATIONSHIP_KIND,
                    message = "Relationship kind is not in the app-owned allowlist.",
                )
            }
            if (relationship.fromEntityId !in knownEntityIds) {
                violations += SceneViolation(
                    path = "$path.fromEntityId",
                    code = SceneViolationCode.UNKNOWN_ENTITY_REFERENCE,
                    message = "Relationship source is not in this scene.",
                )
            }
            if (relationship.toEntityId !in knownEntityIds) {
                violations += SceneViolation(
                    path = "$path.toEntityId",
                    code = SceneViolationCode.UNKNOWN_ENTITY_REFERENCE,
                    message = "Relationship target is not in this scene.",
                )
            }
            if (relationship.fromEntityId == relationship.toEntityId) {
                violations += SceneViolation(
                    path = path,
                    code = SceneViolationCode.INVALID_RELATIONSHIP,
                    message = "A relationship must connect two different entities.",
                )
            }
            relationship.strength?.let { strength ->
                validateNumber("$path.strength", strength, 0f, 1f, violations)
            }
        }

        scene.steps.forEachIndexed { index, step ->
            val path = "steps[$index]"
            validateId("$path.id", step.id, violations)
            validateRequiredText("$path.explanation", step.explanation, MAX_EXPLANATION_LENGTH, violations)
            validateUniqueIds("$path.entityIds", step.entityIds, violations)
            step.entityIds.forEachIndexed { referenceIndex, entityId ->
                if (entityId !in knownEntityIds) {
                    violations += SceneViolation(
                        path = "$path.entityIds[$referenceIndex]",
                        code = SceneViolationCode.UNKNOWN_ENTITY_REFERENCE,
                        message = "Lesson step references an entity that is not in this scene.",
                    )
                }
            }
        }

        return if (violations.isEmpty()) {
            // Detach accepted data from caller-owned collection instances so later mutation of
            // the original input cannot silently change the value handed to a renderer.
            val acceptedSnapshot = scene.copy(
                entities = scene.entities.toList(),
                objectives = scene.objectives.toList(),
                steps = scene.steps.map { it.copy(entityIds = it.entityIds.toList()) },
                relationships = scene.relationships.toList(),
            )
            SceneValidationResult.Valid(ValidatedScene(acceptedSnapshot))
        } else {
            SceneValidationResult.Invalid(violations.toList())
        }
    }

    private fun validateId(path: String, value: String, violations: MutableList<SceneViolation>) {
        if (!idPattern.matches(value)) {
            violations += SceneViolation(
                path,
                SceneViolationCode.INVALID_ID,
                "ID must be 1–80 lowercase ASCII letters, digits, or underscores.",
            )
        }
    }

    private fun validateRequiredText(
        path: String,
        value: String,
        maxLength: Int,
        violations: MutableList<SceneViolation>,
    ) {
        if (value.isBlank()) {
            violations += SceneViolation(path, SceneViolationCode.REQUIRED_TEXT, "Text must not be blank.")
        } else if (value.length > maxLength) {
            violations += SceneViolation(
                path,
                SceneViolationCode.TEXT_TOO_LONG,
                "Text must be at most $maxLength characters.",
            )
        }
    }

    private fun validateOptionalText(
        path: String,
        value: String,
        maxLength: Int,
        violations: MutableList<SceneViolation>,
    ) {
        if (value.length > maxLength) {
            violations += SceneViolation(
                path,
                SceneViolationCode.TEXT_TOO_LONG,
                "Text must be at most $maxLength characters.",
            )
        }
    }

    private fun validateCount(
        path: String,
        count: Int,
        min: Int,
        max: Int,
        violations: MutableList<SceneViolation>,
    ) {
        if (count !in min..max) {
            violations += SceneViolation(
                path,
                SceneViolationCode.INVALID_COUNT,
                "Count must be between $min and $max.",
            )
        }
    }

    private fun validateUniqueIds(path: String, ids: List<String>, violations: MutableList<SceneViolation>) {
        ids.groupingBy { it }.eachCount().filterValues { it > 1 }.keys.forEach { duplicate ->
            violations += SceneViolation(
                path,
                SceneViolationCode.DUPLICATE_ID,
                "Duplicate ID '$duplicate' is not allowed in this collection.",
            )
        }
    }

    private fun validatePosition(path: String, position: Position3, violations: MutableList<SceneViolation>) {
        validateNumber("$path.x", position.x, MIN_POSITION_METERS, MAX_POSITION_METERS, violations)
        validateNumber("$path.y", position.y, MIN_POSITION_METERS, MAX_POSITION_METERS, violations)
        validateNumber("$path.z", position.z, MIN_POSITION_METERS, MAX_POSITION_METERS, violations)
    }

    private fun validateScale(path: String, scale: Scale3, violations: MutableList<SceneViolation>) {
        validateNumber("$path.x", scale.x, MIN_SCALE, MAX_SCALE, violations)
        validateNumber("$path.y", scale.y, MIN_SCALE, MAX_SCALE, violations)
        validateNumber("$path.z", scale.z, MIN_SCALE, MAX_SCALE, violations)
    }

    private fun validateNumber(
        path: String,
        value: Float,
        min: Float,
        max: Float,
        violations: MutableList<SceneViolation>,
    ) {
        when {
            !value.isFinite() -> violations += SceneViolation(
                path,
                SceneViolationCode.NON_FINITE_NUMBER,
                "Number must be finite.",
            )
            value !in min..max -> violations += SceneViolation(
                path,
                SceneViolationCode.NUMBER_OUT_OF_RANGE,
                "Number must be between $min and $max.",
            )
        }
    }
}
