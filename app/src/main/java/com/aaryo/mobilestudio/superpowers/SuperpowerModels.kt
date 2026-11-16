package com.aaryo.mobilestudio.superpowers

import java.io.File

enum class SkillCategory(val label: String) {
    WORKFLOW("Workflow"),
    PLANNING("Planning"),
    EXECUTION("Execution"),
    QUALITY("Quality & Debug"),
    GIT("Git & Branching"),
    META("Meta")
}

data class SuperpowerSkill(
    val id: String,
    val name: String,
    val title: String,
    val category: SkillCategory,
    val ironLaw: String,
    val triggerCondition: String,
    val summary: String,
    val workflowSteps: List<String>,
    val markdownContent: String,
    val isSyncedFromGitHub: Boolean = false,
    val isCustom: Boolean = false
)

enum class SuperpowersStage(
    val index: Int,
    val label: String,
    val shortLabel: String,
    val skillId: String,
    val description: String,
    val defaultPromptHint: String
) {
    BRAINSTORMING(
        index = 0,
        label = "1. Brainstorming",
        shortLabel = "Brainstorm",
        skillId = "brainstorming",
        description = "Socratic design exploration. Clarify requirements, trade-offs, and architecture before writing code.",
        defaultPromptHint = "Describe the feature or change you want to build in this project..."
    ),
    WORKTREE(
        index = 1,
        label = "2. Git Worktrees",
        shortLabel = "Worktree",
        skillId = "using-git-worktrees",
        description = "Isolate feature work in a dedicated branch/worktree and verify a clean baseline.",
        defaultPromptHint = "Enter branch/feature slug (e.g. feat/offline-cache)..."
    ),
    WRITING_PLANS(
        index = 2,
        label = "3. Writing Plans",
        shortLabel = "Plan",
        skillId = "writing-plans",
        description = "Break the approved spec into bite-sized 2-5 minute tasks with exact file paths and test commands.",
        defaultPromptHint = "Paste or refine the spec/requirements to turn into an implementation plan..."
    ),
    EXECUTING_PLANS(
        index = 3,
        label = "4. Executing Plans",
        shortLabel = "Execute",
        skillId = "subagent-driven-development",
        description = "Execute tasks step-by-step with isolated context, two-stage review, and ledger progress tracking.",
        defaultPromptHint = "Specify which plan task or module to implement next..."
    ),
    TDD_RED_GREEN(
        index = 4,
        label = "5. Test-Driven Dev",
        shortLabel = "TDD",
        skillId = "test-driven-development",
        description = "Enforce RED -> GREEN -> REFACTOR. Write a failing test first, verify failure, then write minimal code.",
        defaultPromptHint = "Describe the behavior or class to cover with a failing unit test first..."
    ),
    VERIFICATION(
        index = 5,
        label = "6. Verify & Debug",
        shortLabel = "Verify",
        skillId = "verification-before-completion",
        description = "Gather fresh verification evidence (compile, lint, test outputs) before claiming completion.",
        defaultPromptHint = "Paste test/build output or describe what needs fresh verification..."
    ),
    REVIEW_AND_FINISH(
        index = 6,
        label = "7. Review & Finish",
        shortLabel = "Finish",
        skillId = "finishing-a-development-branch",
        description = "Audit against spec via code review, verify full test suite, and choose merge/PR/cleanup path.",
        defaultPromptHint = "Summarize completed changes to prepare final review & branch wrap-up..."
    )
}

enum class TddPhase(val badge: String) {
    RED("RED"),
    GREEN("GREEN"),
    REFACTOR("REFACTOR"),
    VERIFIED("VERIFIED")
}

data class SuperpowerPlanTask(
    val id: String,
    val title: String,
    val description: String,
    val targetFiles: List<String>,
    val verificationCommand: String,
    val tddPhase: TddPhase = TddPhase.RED,
    val completed: Boolean = false
)

enum class ReviewSeverity(val label: String) {
    CRITICAL("Critical"),
    IMPORTANT("Important"),
    MINOR("Minor")
}

data class ReviewFinding(
    val severity: ReviewSeverity,
    val fileOrArea: String,
    val issue: String,
    val recommendation: String
)

sealed interface SuperpowersAiState {
    data object Idle : SuperpowersAiState
    data class Loading(val label: String) : SuperpowersAiState
    data class Streaming(val skillName: String, val text: String) : SuperpowersAiState
    data class Success(val skillName: String, val text: String, val savedArtifact: File? = null) : SuperpowersAiState
    data class Error(val message: String) : SuperpowersAiState
}

data class GitHubRepoRef(
    val owner: String,
    val repo: String,
    val branch: String? = null
) {
    val slug: String get() = "$owner/$repo"
    val htmlUrl: String get() = "https://github.com/$owner/$repo"
}

data class GitHubRepoMetadata(
    val owner: String,
    val repo: String,
    val defaultBranch: String,
    val description: String,
    val stars: Int,
    val language: String
)

sealed interface GitHubImportState {
    data object Idle : GitHubImportState
    data class Downloading(val repoSlug: String, val message: String, val fraction: Float? = null) : GitHubImportState
    data class Success(val repoSlug: String, val projectDir: File, val fileCount: Int) : GitHubImportState
    data class Error(val message: String) : GitHubImportState
}
