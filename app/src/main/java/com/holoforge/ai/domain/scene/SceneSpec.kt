package com.holoforge.ai.domain.scene

/**
 * Versioned, provider-independent description of a small educational scene.
 *
 * This is application data, not a PICO SDK model. A decoder must map external
 * input into these types, and a renderer must accept only a validated spec.
 */
data class SceneSpec(
    val schemaVersion: Int,
    val id: String,
    val title: String,
    val subject: String,
    val entities: List<SceneEntitySpec>,
    val objectives: List<String>,
    val steps: List<LessonStepSpec>,
    val relationships: List<SceneRelationshipSpec> = emptyList(),
)

data class SceneEntitySpec(
    val id: String,
    /** Wire identifier resolved against [SceneEntityKind], never a class or resource name. */
    val kind: String,
    val positionMeters: Position3,
    /** Dimensionless model scale applied by an app-owned renderer. */
    val scale: Scale3 = Scale3(1f, 1f, 1f),
    val label: String? = null,
    val description: String? = null,
)

data class Position3(val x: Float, val y: Float, val z: Float)

data class Scale3(val x: Float, val y: Float, val z: Float)

data class LessonStepSpec(
    val id: String,
    val explanation: String,
    /** IDs of scene entities that this step discusses. */
    val entityIds: List<String> = emptyList(),
)

data class SceneRelationshipSpec(
    val id: String,
    val kind: String,
    val fromEntityId: String,
    val toEntityId: String,
    /** Optional normalized strength; its meaning is defined by the relationship kind. */
    val strength: Float? = null,
)

/** App-owned shape allowlist. These values do not name SDK classes or assets. */
enum class SceneEntityKind(val wireValue: String) {
    SPHERE("sphere"),
    BOX("box");

    companion object {
        fun fromWireValue(value: String): SceneEntityKind? = entries.firstOrNull { it.wireValue == value }
    }
}

enum class SceneRelationshipKind(val wireValue: String) {
    CONNECTION("connection"),
    ORBIT("orbit"),
    SEQUENCE("sequence");

    companion object {
        fun fromWireValue(value: String): SceneRelationshipKind? = entries.firstOrNull { it.wireValue == value }
    }
}
