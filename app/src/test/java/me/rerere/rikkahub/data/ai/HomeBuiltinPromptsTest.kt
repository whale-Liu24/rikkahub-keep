package me.rerere.rikkahub.data.ai

import kotlinx.serialization.json.Json
import me.rerere.rikkahub.data.ai.prompts.BuiltinPromptOverrides
import me.rerere.rikkahub.data.ai.prompts.BuiltinPromptSlot
import me.rerere.rikkahub.data.ai.prompts.DEFAULT_COMPRESS_PROMPT
import me.rerere.rikkahub.data.ai.prompts.DEFAULT_MEMORY_FORMAT_RULES
import me.rerere.rikkahub.data.ai.prompts.DEFAULT_MEMORY_FULL_REVIEW_ADDENDUM
import me.rerere.rikkahub.data.ai.prompts.DEFAULT_MEMORY_ORGANIZER_PROMPT
import me.rerere.rikkahub.data.ai.prompts.DEFAULT_MEMORY_SYSTEM_RULES
import me.rerere.rikkahub.data.ai.prompts.MemoryConsolidationConversation
import me.rerere.rikkahub.data.ai.prompts.buildCompressPrompt
import me.rerere.rikkahub.data.ai.prompts.buildMemoryConsolidationInput
import me.rerere.rikkahub.data.ai.prompts.buildMemoryConsolidationPrompt
import me.rerere.rikkahub.data.ai.prompts.buildMemoryPrompt
import me.rerere.rikkahub.data.model.MemoryFile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeBuiltinPromptsTest {
    @Test
    fun emptyAndWhitespaceOverridesResolveToEveryDefault() {
        val blank = "  \t\n"
        val whitespace = BuiltinPromptOverrides(blank, blank, blank, blank, blank)
        val defaults = mapOf(
            BuiltinPromptSlot.MEMORY_SYSTEM_RULES to DEFAULT_MEMORY_SYSTEM_RULES,
            BuiltinPromptSlot.MEMORY_FORMAT_RULES to DEFAULT_MEMORY_FORMAT_RULES,
            BuiltinPromptSlot.MEMORY_ORGANIZER_PROMPT to DEFAULT_MEMORY_ORGANIZER_PROMPT,
            BuiltinPromptSlot.MEMORY_FULL_REVIEW_ADDENDUM to DEFAULT_MEMORY_FULL_REVIEW_ADDENDUM,
            BuiltinPromptSlot.COMPRESS_PROMPT to DEFAULT_COMPRESS_PROMPT,
        )

        for ((slot, expected) in defaults) {
            assertEquals(expected, slot.resolve(BuiltinPromptOverrides()))
            assertEquals(expected, slot.resolve(whitespace))
        }
        assertEquals(buildMemoryPrompt(emptyList()), buildMemoryPrompt(emptyList(), whitespace))
        assertEquals(buildMemoryConsolidationPrompt(false), buildMemoryConsolidationPrompt(false, whitespace))
        assertEquals(buildMemoryConsolidationPrompt(true), buildMemoryConsolidationPrompt(true, whitespace))
        assertEquals(buildCompressPrompt("", "English"), buildCompressPrompt("", "English", overrides = whitespace))
    }

    @Test
    fun savingDefaultOrBlankClearsOnlyTheEditedSlot() {
        val overrides = BuiltinPromptOverrides("System", "Format", "Organizer", "Full review", "Compress")
        for (slot in BuiltinPromptSlot.entries) {
            for (text in listOf("", "  \t\n", slot.defaultText)) {
                val saved = slot.save(overrides, text)
                assertEquals("", slot.get(saved))
                assertEquals(slot.defaultText, slot.resolve(saved))
                for (other in BuiltinPromptSlot.entries - slot) {
                    assertEquals(other.get(overrides), other.get(saved))
                }
            }
            val text = "  First line\nSecond line  "
            assertEquals(text, slot.get(slot.save(overrides, text)))
        }
    }

    @Test
    fun mainChatOverridesKeepCodeOwnedTagsAndMemoryData() {
        val profile = MemoryFile(MemoryFile.PROFILE_PATH, "Synthetic profile", 0)
        val preferences = MemoryFile(MemoryFile.PREFERENCES_PATH, "Synthetic preferences", 0)
        val topic = MemoryFile("/topics/example.md", "---\ndescription: Synthetic topic\n---", 0)
        val overrides = BuiltinPromptOverrides(
            memorySystemRules = "Synthetic chat rules",
            memoryFormatRules = "Synthetic format rules",
        )
        val prompt = buildMemoryPrompt(listOf(profile, preferences, topic), overrides)

        assertTrue(prompt.startsWith("<memory_system>\n"))
        assertTrue(prompt.contains("<profile version=\"${profile.version}\">\nSynthetic profile\n</profile>"))
        assertTrue(prompt.contains("<preferences version=\"${preferences.version}\">\nSynthetic preferences\n</preferences>"))
        assertTrue(prompt.contains("<memory_listing>\n/topics/example.md | Synthetic topic"))
        assertTrue(prompt.endsWith(
            "</memory_listing>\n\nSynthetic chat rules\n</memory_system>\n\n" +
                "<memory_format>\nSynthetic format rules\n</memory_format>\n",
        ))
        assertFalse(DEFAULT_MEMORY_SYSTEM_RULES in prompt)
        assertFalse(DEFAULT_MEMORY_FORMAT_RULES in prompt)
    }

    @Test
    fun organizerAndFullReviewUseTheRightOverrides() {
        val overrides = BuiltinPromptOverrides(
            memoryFormatRules = "Synthetic shared format",
            memoryOrganizerPrompt = "Synthetic workflow",
            memoryFullReviewAddendum = "Synthetic review",
        )
        val automatic = "Synthetic workflow\n\n<memory_format>\nSynthetic shared format\n</memory_format>"
        assertEquals(automatic, buildMemoryConsolidationPrompt(fullReview = false, overrides = overrides))
        assertEquals("$automatic\n\nSynthetic review", buildMemoryConsolidationPrompt(fullReview = true, overrides = overrides))

        val formatOnly = overrides.copy(memoryOrganizerPrompt = "")
        val prompt = buildMemoryConsolidationPrompt(false, formatOnly)
        assertTrue(prompt.startsWith("You are the memory organizer."))
        assertTrue("<memory_format>\nSynthetic shared format\n</memory_format>\n\n## Workflow" in prompt)
    }

    @Test
    fun organizerInputKeepsCodeOwnedConversationTags() {
        val input = buildMemoryConsolidationInput(
            files = emptyList(),
            conversations = listOf(MemoryConsolidationConversation("sample", "Synthetic title", "Context", "New turn")),
        )
        assertTrue(input.endsWith(
            "<conversation id=\"sample\" title=\"Synthetic title\">\n" +
                "<recent_context>\nContext\n</recent_context>\n<new_turns>\nNew turn\n</new_turns>\n</conversation>",
        ))
    }

    @Test
    fun compressionKeepsLanguageContinuationAndOneOffInstructions() {
        val overrides = BuiltinPromptOverrides(compressPrompt = "Synthetic summary template")
        val full = buildCompressPrompt("Synthetic extra instruction", "English", midTurn = true, overrides = overrides)
        val base = buildCompressPrompt("   ", "English", overrides = overrides)

        assertEquals(
            "Synthetic summary template\n\nSummary language: write the content in the same language as the conversation; if unclear, use English",
            base,
        )
        assertTrue(full.startsWith("$base\n\nThis summary is being written in the middle"))
        assertTrue(full.endsWith("\n\nAdditional instructions from user: Synthetic extra instruction"))
        assertFalse(DEFAULT_COMPRESS_PROMPT in full)
    }

    @Test
    fun jsonRoundTripsAndDefaultsMissingFields() {
        val overrides = BuiltinPromptOverrides(
            memorySystemRules = "Line one\nLine two",
            memoryFormatRules = "Synthetic format",
            memoryOrganizerPrompt = "Synthetic organizer",
            memoryFullReviewAddendum = "Synthetic review",
            compressPrompt = "Synthetic compression",
        )
        val encoded = Json.encodeToString(overrides)
        assertEquals(overrides, Json.decodeFromString<BuiltinPromptOverrides>(encoded))
        assertEquals(BuiltinPromptOverrides(), Json.decodeFromString<BuiltinPromptOverrides>("{}"))
        assertEquals(
            BuiltinPromptOverrides(memoryFormatRules = "Synthetic format"),
            Json.decodeFromString<BuiltinPromptOverrides>("""{"memoryFormatRules":"Synthetic format"}"""),
        )
    }
}
