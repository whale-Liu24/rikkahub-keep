package me.rerere.rikkahub.data.ai.prompts

import kotlinx.serialization.Serializable

@Serializable
data class BuiltinPromptOverrides(
    val memorySystemRules: String = "",
    val memoryFormatRules: String = "",
    val memoryOrganizerPrompt: String = "",
    val memoryFullReviewAddendum: String = "",
    val compressPrompt: String = "",
)

internal enum class BuiltinPromptSlot(
    private val readDefault: () -> String,
    val get: (BuiltinPromptOverrides) -> String,
    private val set: (BuiltinPromptOverrides, String) -> BuiltinPromptOverrides,
) {
    MEMORY_SYSTEM_RULES(
        { DEFAULT_MEMORY_SYSTEM_RULES },
        BuiltinPromptOverrides::memorySystemRules,
        { overrides, text -> overrides.copy(memorySystemRules = text) },
    ),
    MEMORY_FORMAT_RULES(
        { DEFAULT_MEMORY_FORMAT_RULES },
        BuiltinPromptOverrides::memoryFormatRules,
        { overrides, text -> overrides.copy(memoryFormatRules = text) },
    ),
    MEMORY_ORGANIZER_PROMPT(
        { DEFAULT_MEMORY_ORGANIZER_PROMPT },
        BuiltinPromptOverrides::memoryOrganizerPrompt,
        { overrides, text -> overrides.copy(memoryOrganizerPrompt = text) },
    ),
    MEMORY_FULL_REVIEW_ADDENDUM(
        { DEFAULT_MEMORY_FULL_REVIEW_ADDENDUM },
        BuiltinPromptOverrides::memoryFullReviewAddendum,
        { overrides, text -> overrides.copy(memoryFullReviewAddendum = text) },
    ),
    COMPRESS_PROMPT(
        { DEFAULT_COMPRESS_PROMPT },
        BuiltinPromptOverrides::compressPrompt,
        { overrides, text -> overrides.copy(compressPrompt = text) },
    );

    val defaultText: String get() = readDefault()

    fun resolve(overrides: BuiltinPromptOverrides): String =
        get(overrides).takeIf { it.isNotBlank() } ?: defaultText

    fun save(overrides: BuiltinPromptOverrides, text: String): BuiltinPromptOverrides =
        set(overrides, text.takeIf { it.isNotBlank() && it != defaultText }.orEmpty())
}
