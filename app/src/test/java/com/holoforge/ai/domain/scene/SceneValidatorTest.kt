package com.holoforge.ai.domain.scene

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SceneValidatorTest {
    @Test
    fun acceptsAValidSceneAndReturnsDetachedValidatedSnapshot() {
        val sourceEntities = mutableListOf(
            SceneEntitySpec("input", "sphere", Position3(-0.2f, 0f, 0f), label = "Input"),
            SceneEntitySpec("output", "sphere", Position3(0.2f, 0f, 0f), label = "Output"),
        )
        val source = scene(entities = sourceEntities)

        val result = SceneValidator.validate(source)
        sourceEntities.clear()

        assertTrue(result is SceneValidationResult.Valid)
        result as SceneValidationResult.Valid
        assertEquals(2, result.scene.spec.entities.size)
    }

    @Test
    fun rejectsUnsupportedKindsDuplicateIdsAndInvalidReferences() {
        val invalid = scene(
            entities = listOf(
                SceneEntitySpec("same", "arbitrary_sdk_class", Position3(0f, 0f, 0f)),
                SceneEntitySpec("same", "sphere", Position3(Float.NaN, 0f, 0f)),
            ),
            relationships = listOf(
                SceneRelationshipSpec("link", "unknown", "same", "missing", Float.POSITIVE_INFINITY),
            ),
            steps = listOf(LessonStepSpec("step", "Explain the scene.", listOf("missing"))),
        )

        val result = SceneValidator.validate(invalid)

        assertTrue(result is SceneValidationResult.Invalid)
        val codes = (result as SceneValidationResult.Invalid).violations.map { it.code }
        assertTrue(SceneViolationCode.DUPLICATE_ID in codes)
        assertTrue(SceneViolationCode.UNSUPPORTED_ENTITY_KIND in codes)
        assertTrue(SceneViolationCode.UNSUPPORTED_RELATIONSHIP_KIND in codes)
        assertTrue(SceneViolationCode.NON_FINITE_NUMBER in codes)
        assertTrue(SceneViolationCode.UNKNOWN_ENTITY_REFERENCE in codes)
    }

    @Test
    fun rejectsUnsupportedSchemaAndOutOfBoundsSceneData() {
        val invalid = scene(
            schemaVersion = 2,
            entities = listOf(
                SceneEntitySpec("node", "sphere", Position3(10.1f, 0f, 0f), Scale3(0f, 1f, 1f)),
            ),
        )

        val result = SceneValidator.validate(invalid)

        assertTrue(result is SceneValidationResult.Invalid)
        val codes = (result as SceneValidationResult.Invalid).violations.map { it.code }
        assertTrue(SceneViolationCode.UNSUPPORTED_SCHEMA_VERSION in codes)
        assertTrue(SceneViolationCode.NUMBER_OUT_OF_RANGE in codes)
    }

    private fun scene(
        schemaVersion: Int = SceneValidator.CURRENT_SCHEMA_VERSION,
        entities: List<SceneEntitySpec> = listOf(
            SceneEntitySpec("input", "sphere", Position3(-0.2f, 0f, 0f)),
            SceneEntitySpec("output", "sphere", Position3(0.2f, 0f, 0f)),
        ),
        relationships: List<SceneRelationshipSpec> = listOf(
            SceneRelationshipSpec("input_to_output", "connection", "input", "output"),
        ),
        steps: List<LessonStepSpec> = listOf(LessonStepSpec("step", "Follow the signal.", listOf("input", "output"))),
    ) = SceneSpec(
        schemaVersion = schemaVersion,
        id = "test_scene",
        title = "Test scene",
        subject = "Scene validation",
        entities = entities,
        objectives = listOf("Understand the model."),
        steps = steps,
        relationships = relationships,
    )
}
