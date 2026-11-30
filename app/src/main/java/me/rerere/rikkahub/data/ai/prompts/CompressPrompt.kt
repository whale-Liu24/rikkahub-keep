package me.rerere.rikkahub.data.ai.prompts

private val COMPRESS_DEFAULT_PREFIX = """
    Stop the current task and write a structured summary of the conversation so far. The summary will replace the conversation history as the context for continuing it, so anything not in the summary will be lost.

    Do not call any tools. Respond with the summary only, using exactly the following Markdown structure. Omit a section if there is nothing to put in it.

    [Summary of previous conversation]

    ## User Goals
    What the user wants to achieve, including how their requests evolved over the conversation.

    ## Key Context
    Facts, background, constraints, and preferences the user stated or that were established, including any earlier summary at the start of the conversation.

    ## Decisions and Conclusions
    Choices that were made, answers that were reached, and the reasons behind them.

    ## Tool Results and Artifacts
    Important details from tool calls and their results that are needed to continue: file paths, commands, code, data, links, and search findings. Quote exact values instead of describing them.

    ## Errors and Resolutions
    Problems that came up and how they were resolved, or that they remain unresolved.

    ## Open Items
    Unfinished tasks, open questions, and anything the user is waiting for.

    ## Current State
    What was being worked on right before this summary, and the next step if one is clear.

    Requirements:
""".trimIndent()

private val COMPRESS_DEFAULT_SUFFIX = """
    - Be specific and concrete; prefer exact names and values over general descriptions
    - Do not add any explanation or commentary outside the summary
""".trimIndent()

internal val DEFAULT_COMPRESS_PROMPT = "$COMPRESS_DEFAULT_PREFIX\n$COMPRESS_DEFAULT_SUFFIX"

/**
 * 压缩指令，作为一条 user 消息追加在对话末尾，模型直接总结上方的对话历史。
 * 摘要会替代之前的全部历史，按固定的结构输出，避免遗漏继续对话需要的信息。
 *
 * [midTurn] 表示压缩发生在一轮回复的中途：压缩完模型只凭摘要接着干活，摘要得写清楚做到哪了。
 */
internal fun buildCompressPrompt(
    additionalPrompt: String,
    locale: String,
    midTurn: Boolean = false,
    overrides: BuiltinPromptOverrides = BuiltinPromptOverrides(),
): String = buildString {
    val template = BuiltinPromptSlot.COMPRESS_PROMPT.resolve(overrides)
    val language = "write the content in the same language as the conversation; if unclear, use $locale"
    if (template == DEFAULT_COMPRESS_PROMPT) {
        appendLine(COMPRESS_DEFAULT_PREFIX)
        appendLine("- Keep the section headings as given above, but $language")
        appendLine(COMPRESS_DEFAULT_SUFFIX)
    } else {
        appendLine(template)
        appendLine()
        appendLine("Summary language: $language")
    }
    if (midTurn) {
        appendLine()
        appendLine(
            """
            This summary is being written in the middle of your work on the user's latest request, because the context is almost full. Right after it you will continue that work with only the summary as context, and the user will not see or answer anything in between. In "Current State", state exactly which steps are already done, which remain, and the very next action to take, so the work resumes without repeating finished steps.
            """.trimIndent()
        )
    }
    if (additionalPrompt.isNotBlank()) {
        appendLine()
        appendLine("Additional instructions from user: $additionalPrompt")
    }
}.trimEnd()
