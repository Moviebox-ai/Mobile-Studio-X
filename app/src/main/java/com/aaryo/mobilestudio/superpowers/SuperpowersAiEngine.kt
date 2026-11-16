package com.aaryo.mobilestudio.superpowers

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val TAG = "SuperpowersAiEngine"
private const val DEFAULT_MODEL = "gemini-3.8-flash"

class SuperpowersAiEngine {

    private val streamModel by lazy {
        Firebase.ai.generativeModel(modelName = DEFAULT_MODEL)
    }

    private val planModel by lazy {
        val taskSchema = Schema.obj(
            properties = mapOf(
                "title" to Schema.string(description = "Short actionable task title"),
                "description" to Schema.string(description = "Exact TDD steps: failing test, minimal implementation, verification"),
                "targetFiles" to Schema.array(
                    items = Schema.string(),
                    description = "Exact relative file paths to create, modify, or test"
                ),
                "verificationCommand" to Schema.string(description = "Exact gradle or test command to verify this task")
            )
        )
        val rootSchema = Schema.obj(
            properties = mapOf(
                "planTitle" to Schema.string(description = "Concise title for the implementation plan"),
                "tasks" to Schema.array(
                    items = taskSchema,
                    description = "Ordered list of granular 2-5 minute TDD tasks"
                )
            )
        )
        Firebase.ai.generativeModel(
            modelName = DEFAULT_MODEL,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = rootSchema
            }
        )
    }

    private val reviewModel by lazy {
        val findingSchema = Schema.obj(
            properties = mapOf(
                "severity" to Schema.enumeration(
                    values = listOf("CRITICAL", "IMPORTANT", "MINOR"),
                    description = "Severity of the code review finding"
                ),
                "fileOrArea" to Schema.string(description = "Relative file path or component area"),
                "issue" to Schema.string(description = "Specific defect, spec gap, or architectural issue"),
                "recommendation" to Schema.string(description = "Concrete fix or improvement")
            )
        )
        val rootSchema = Schema.obj(
            properties = mapOf(
                "findings" to Schema.array(
                    items = findingSchema,
                    description = "Categorized code review findings"
                )
            )
        )
        Firebase.ai.generativeModel(
            modelName = DEFAULT_MODEL,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = rootSchema
            }
        )
    }

    fun buildProjectContext(projectDir: File?, recentLogs: List<String> = emptyList()): String {
        if (projectDir == null || !projectDir.isDirectory) {
            return "Active project: None selected."
        }
        val files = projectDir.walkTopDown()
            .filter { f ->
                f.isFile &&
                    !f.absolutePath.contains("/.git/") &&
                    !f.absolutePath.contains("/build/") &&
                    !f.absolutePath.contains("/.gradle/")
            }
            .take(40)
            .map { it.relativeTo(projectDir).path }
            .toList()

        val keyFiles = listOf(
            "settings.gradle.kts",
            "build.gradle.kts",
            "app/build.gradle.kts",
            "app/src/main/AndroidManifest.xml",
            "README.md"
        )
        val snippets = keyFiles.mapNotNull { rel ->
            val file = File(projectDir, rel)
            if (file.isFile) {
                val content = runCatching { file.readText().take(1200) }.getOrNull()
                if (!content.isNullOrBlank()) "--- $rel ---\n$content" else null
            } else null
        }

        val errorSnippet = recentLogs
            .filter { it.contains("error", true) || it.contains("fail", true) || it.contains("exception", true) }
            .takeLast(12)
            .joinToString("\n")

        return buildString {
            appendLine("Active project: ${projectDir.name}")
            appendLine("Files (${files.size} shown):")
            files.forEach { appendLine("- $it") }
            if (snippets.isNotEmpty()) {
                appendLine()
                appendLine("Key file excerpts:")
                snippets.forEach { appendLine(it) }
            }
            if (errorSnippet.isNotBlank()) {
                appendLine()
                appendLine("Recent build/error logs:")
                appendLine(errorSnippet)
            }
        }
    }

    fun runSkillStream(
        skill: SuperpowerSkill,
        userGoal: String,
        projectDir: File?,
        recentLogs: List<String> = emptyList()
    ): Flow<String> = flow {
        val context = withContext(Dispatchers.IO) { buildProjectContext(projectDir, recentLogs) }
        val prompt = """
            |You are executing the '${skill.name}' skill from the obra/superpowers methodology inside Mobile Studio X.
            |
            |IRON LAW (NON-NEGOTIABLE):
            |${skill.ironLaw}
            |
            |SKILL SPECIFICATION (SKILL.md):
            |${skill.markdownContent}
            |
            |PROJECT CONTEXT:
            |$context
            |
            |USER REQUEST / INPUT:
            |$userGoal
            |
            |INSTRUCTIONS:
            |- Strictly obey the Iron Law and workflow steps of '${skill.name}'.
            |- Ground every file path, class name, and command in the active project context above.
            |- Be concrete, actionable, and concise using clear Markdown headings and checklists.
        """.trimMargin()

        val accumulated = StringBuilder()
        try {
            withTimeout(60_000L) {
                streamModel.generateContentStream(prompt).collect { chunk ->
                    val piece = chunk.text.orEmpty()
                    if (piece.isNotEmpty()) {
                        accumulated.append(piece)
                        emit(accumulated.toString())
                    }
                }
            }
            if (accumulated.isBlank()) {
                throw IllegalStateException("Model returned an empty response.")
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Skill stream timed out for ${skill.name}", e)
            throw e
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Skill stream failed for ${skill.name}", e)
            throw e
        }
    }

    suspend fun generateStructuredPlan(
        specOrGoal: String,
        projectDir: File?
    ): Pair<String, List<SuperpowerPlanTask>> = withContext(Dispatchers.IO) {
        val context = buildProjectContext(projectDir)
        val prompt = """
            |Follow the obra/superpowers 'writing-plans' skill.
            |Break the following feature spec or goal into 4 to 7 granular 2-5 minute TDD tasks.
            |Each task must start with writing a failing test, verifying it fails, writing minimal implementation, and running verification.
            |
            |PROJECT CONTEXT:
            |$context
            |
            |SPEC / GOAL:
            |$specOrGoal
        """.trimMargin()

        try {
            val response = withTimeout(60_000L) {
                planModel.generateContent(prompt)
            }
            val raw = response.text ?: throw IllegalStateException("Plan model returned empty text.")
            val json = JSONObject(raw)
            val planTitle = json.optString("planTitle", "Implementation Plan")
            val arr = json.getJSONArray("tasks")
            val tasks = (0 until arr.length()).map { i ->
                val obj = arr.getJSONObject(i)
                val filesArr = obj.optJSONArray("targetFiles")
                val files = if (filesArr != null) {
                    (0 until filesArr.length()).map { filesArr.getString(it) }
                } else emptyList()
                SuperpowerPlanTask(
                    id = "task-${i + 1}",
                    title = obj.getString("title"),
                    description = obj.getString("description"),
                    targetFiles = files,
                    verificationCommand = obj.optString("verificationCommand", "gradle :app:testDebugUnitTest"),
                    tddPhase = TddPhase.RED,
                    completed = false
                )
            }
            planTitle to tasks
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Structured plan generation timed out", e)
            throw e
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Structured plan generation failed", e)
            throw e
        }
    }

    suspend fun runStructuredCodeReview(
        goalOrSpec: String,
        projectDir: File?
    ): List<ReviewFinding> = withContext(Dispatchers.IO) {
        val context = buildProjectContext(projectDir)
        val sourceExcerpts = collectSourceExcerpts(projectDir)
        val prompt = """
            |Follow the obra/superpowers 'requesting-code-review' skill.
            |Audit the active project against the specification/goal and classify findings as CRITICAL, IMPORTANT, or MINOR.
            |Check spec compliance, error handling, coroutine cancellation, security, and test quality.
            |
            |PROJECT CONTEXT:
            |$context
            |
            |SOURCE EXCERPTS:
            |$sourceExcerpts
            |
            |GOAL / SPEC TO AUDIT AGAINST:
            |${goalOrSpec.ifBlank { "General architecture, correctness, security, and testability audit of the project." }}
        """.trimMargin()

        try {
            val response = withTimeout(60_000L) {
                reviewModel.generateContent(prompt)
            }
            val raw = response.text ?: throw IllegalStateException("Code review model returned empty text.")
            val json = JSONObject(raw)
            val arr = json.getJSONArray("findings")
            (0 until arr.length()).map { i ->
                val obj = arr.getJSONObject(i)
                val sev = when (obj.optString("severity", "IMPORTANT").uppercase()) {
                    "CRITICAL" -> ReviewSeverity.CRITICAL
                    "MINOR" -> ReviewSeverity.MINOR
                    else -> ReviewSeverity.IMPORTANT
                }
                ReviewFinding(
                    severity = sev,
                    fileOrArea = obj.optString("fileOrArea", "Project"),
                    issue = obj.getString("issue"),
                    recommendation = obj.getString("recommendation")
                )
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Code review timed out", e)
            throw e
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Code review failed", e)
            throw e
        }
    }

    fun saveMarkdownArtifact(
        projectDir: File,
        relativeSubdir: String,
        slug: String,
        content: String
    ): File {
        val datePrefix = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val safeSlug = slug.lowercase()
            .replace(Regex("[^a-z0-9-]+"), "-")
            .trim('-')
            .ifBlank { "superpowers-doc" }
            .take(48)
        val dir = File(projectDir, relativeSubdir).apply { mkdirs() }
        val file = File(dir, "$datePrefix-$safeSlug.md")
        file.writeText(content)
        return file
    }

    fun savePlanAsMarkdown(projectDir: File, planTitle: String, tasks: List<SuperpowerPlanTask>): File {
        val md = buildString {
            appendLine("# $planTitle")
            appendLine()
            appendLine("> Generated using `obra/superpowers` (`writing-plans` + TDD Red-Green-Refactor)")
            appendLine()
            tasks.forEachIndexed { idx, task ->
                val box = if (task.completed) "x" else " "
                appendLine("## Task ${idx + 1}: [${box}] ${task.title}")
                appendLine("- **TDD Phase:** ${task.tddPhase.badge}")
                if (task.targetFiles.isNotEmpty()) {
                    appendLine("- **Files:** ${task.targetFiles.joinToString(", ") { "`$it`" }}")
                }
                appendLine("- **Verify:** `${task.verificationCommand}`")
                appendLine()
                appendLine(task.description)
                appendLine()
            }
        }
        return saveMarkdownArtifact(projectDir, "docs/plans", planTitle, md)
    }

    fun saveCustomSkill(projectDir: File, skillName: String, markdownContent: String): File {
        val safeName = skillName.lowercase()
            .replace(Regex("[^a-z0-9-]+"), "-")
            .trim('-')
            .ifBlank { "custom-skill" }
        val skillDir = File(projectDir, "skills/$safeName").apply { mkdirs() }
        val file = File(skillDir, "SKILL.md")
        file.writeText(markdownContent)
        return file
    }

    private fun collectSourceExcerpts(projectDir: File?): String {
        if (projectDir == null || !projectDir.isDirectory) return "No source files."
        val sources = projectDir.walkTopDown()
            .filter { it.isFile && it.extension in setOf("kt", "java", "md") && !it.absolutePath.contains("/build/") }
            .take(6)
            .toList()
        return sources.joinToString("\n\n") { file ->
            "=== ${file.relativeTo(projectDir).path} ===\n${file.readText().take(1500)}"
        }.ifBlank { "No Kotlin/Java/Markdown files found." }
    }
}
