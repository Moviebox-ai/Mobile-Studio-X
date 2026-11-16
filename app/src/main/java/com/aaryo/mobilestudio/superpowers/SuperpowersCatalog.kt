package com.aaryo.mobilestudio.superpowers

import java.io.File

/**
 * Offline-bundled catalog of all 14 core skills from github.com/obra/superpowers,
 * plus support for synced GitHub SKILL.md overrides and project-local custom skills.
 */
object SuperpowersCatalog {

    val bundledSkills: List<SuperpowerSkill> = listOf(
        SuperpowerSkill(
            id = "using-superpowers",
            name = "using-superpowers",
            title = "Using Superpowers",
            category = SkillCategory.WORKFLOW,
            ironLaw = "IF A SKILL APPLIES TO YOUR TASK (EVEN 1% CHANCE), YOU MUST INVOKE IT BEFORE RESPONDING.",
            triggerCondition = "Every conversation turn before thinking about or writing any code.",
            summary = "Meta-dispatcher establishing mandatory skill checks, priority ordering (process skills before implementation skills), and red-flag anti-rationalization checks.",
            workflowSteps = listOf(
                "Check whether any skill applies before answering or editing files.",
                "Invoke process skills first (brainstorming, systematic-debugging) before coding skills.",
                "Announce which skill is active and follow its checklist strictly.",
                "Reject rationalizations like 'this is too simple for a plan or test'."
            ),
            markdownContent = """
                |---
                |name: using-superpowers
                |description: Use when starting any conversation - establishes mandatory skill discovery and process discipline.
                |---
                |
                |# Using Superpowers
                |
                |## The Rule
                |If there is even a 1% chance a skill applies to what you are doing, you MUST read and follow the skill before responding or modifying files.
                |
                |## Skill Priority
                |1. **Process skills first** (`brainstorming`, `systematic-debugging`) — determine HOW to approach the task.
                |2. **Implementation skills second** (`writing-plans`, `test-driven-development`, `executing-plans`) — guide execution.
                |
                |## Red Flags (Stop Rationalizing)
                |- "This is just a simple question" -> Check context and skills first.
                |- "I'll just write a quick fix" -> Follow `systematic-debugging` or `test-driven-development`.
                |- "Tests can wait until after" -> Violates `test-driven-development`.
            """.trimMargin()
        ),
        SuperpowerSkill(
            id = "brainstorming",
            name = "brainstorming",
            title = "Brainstorming",
            category = SkillCategory.PLANNING,
            ironLaw = "NO DESIGN OR IMPLEMENTATION BEFORE SOCRATIC INTENT EXPLORATION AND APPROVED SPEC.",
            triggerCondition = "Before any creative work: creating features, building components, or changing behavior.",
            summary = "Turns vague ideas into clear designs via one-question-at-a-time dialogue, 2-3 concrete architectural approaches, and a committed spec document.",
            workflowSteps = listOf(
                "Inspect current project files, docs, and recent commits for context.",
                "Ask clarifying questions one at a time (purpose, constraints, success criteria).",
                "Propose 2-3 architectural approaches with trade-offs and a recommendation.",
                "Present the design in digestible sections and save `docs/specs/<feature>-spec.md`.",
                "Transition directly to `writing-plans` once the spec is approved."
            ),
            markdownContent = """
                |---
                |name: brainstorming
                |description: You MUST use this before any creative work - creating features, building components, adding functionality, or modifying behavior.
                |---
                |
                |# Brainstorming Ideas Into Designs
                |
                |## Process
                |1. **Explore project context** (files, build scripts, existing architecture).
                |2. **Ask clarifying questions** — one question per message, prefer multiple-choice when possible.
                |3. **Propose 2-3 approaches** with explicit trade-offs and your recommended option.
                |4. **Present the design** covering architecture, data flow, error handling, and testing.
                |5. **Write the spec** to `docs/specs/YYYY-MM-DD-<topic>-design.md` before invoking `writing-plans`.
            """.trimMargin()
        ),
        SuperpowerSkill(
            id = "using-git-worktrees",
            name = "using-git-worktrees",
            title = "Using Git Worktrees",
            category = SkillCategory.GIT,
            ironLaw = "ISOLATE FEATURE WORK ON A DEDICATED WORKTREE & VERIFY A CLEAN TEST BASELINE FIRST.",
            triggerCondition = "Starting feature implementation after design approval or before executing plans.",
            summary = "Creates an isolated workspace branch/worktree, verifies `.gitignore` hygiene, installs dependencies, and confirms all existing tests pass before editing.",
            workflowSteps = listOf(
                "Check existing `.worktrees/` or `worktrees/` directory and verify it is gitignored.",
                "Create a dedicated branch and worktree (`git worktree add`).",
                "Run project setup / build check inside the worktree.",
                "Run baseline test suite to confirm 0 pre-existing failures before new work."
            ),
            markdownContent = """
                |---
                |name: using-git-worktrees
                |description: Use when starting feature work that needs isolation from the current workspace or before executing implementation plans.
                |---
                |
                |# Using Git Worktrees
                |
                |## Checklist
                |1. Select worktree directory (`.worktrees/` preferred) and confirm it is listed in `.gitignore`.
                |2. Create isolated branch: `git worktree add .worktrees/<branch> -b <branch>`.
                |3. Run dependency setup and project build verification.
                |4. Run baseline tests (`gradle :app:testDebugUnitTest`). Only proceed if baseline is green (or failures are explicitly documented).
            """.trimMargin()
        ),
        SuperpowerSkill(
            id = "writing-plans",
            name = "writing-plans",
            title = "Writing Plans",
            category = SkillCategory.PLANNING,
            ironLaw = "DECOMPOSE EVERY SPEC INTO BITE-SIZED 2-5 MINUTE TDD TASKS WITH EXACT FILE PATHS.",
            triggerCondition = "When you have a spec or requirements for a multi-step task, before touching code.",
            summary = "Produces hyper-granular implementation plans assuming zero prior context: exact file paths, complete code snippets, exact test commands, and frequent commit points.",
            workflowSteps = listOf(
                "Define goal, architecture summary, and tech stack header.",
                "Map exact files to Create, Modify, and Test before listing tasks.",
                "Write numbered tasks, each broken into 2-5 min steps: Write failing test -> Run & verify fail -> Minimal implementation -> Run & verify pass -> Commit.",
                "Save to `docs/plans/YYYY-MM-DD-<feature>.md`."
            ),
            markdownContent = """
                |---
                |name: writing-plans
                |description: Use when you have a spec or requirements for a multi-step task, before touching code.
                |---
                |
                |# Writing Plans
                |
                |## Bite-Sized Task Granularity
                |Each step is one atomic action (2-5 minutes):
                |- Step 1: Write the failing test
                |- Step 2: Run it to verify it fails for the expected reason
                |- Step 3: Write the minimal code to make the test pass
                |- Step 4: Run tests to verify pass
                |- Step 5: Commit
                |
                |## Required Details
                |- Exact file paths (`app/src/main/...`, `app/src/test/...`)
                |- Complete code snippets (no placeholders or `// TODO`)
                |- Exact verification commands and expected output
            """.trimMargin()
        ),
        SuperpowerSkill(
            id = "executing-plans",
            name = "executing-plans",
            title = "Executing Plans",
            category = SkillCategory.EXECUTION,
            ironLaw = "EXECUTE IN BATCHES, VERIFY EVERY STEP, AND STOP IMMEDIATELY WHEN BLOCKED.",
            triggerCondition = "When you have a written implementation plan to execute in the current session.",
            summary = "Drives disciplined step-by-step execution of a saved plan with batch checkpoints, real verification output checks, and zero unverified skipping.",
            workflowSteps = listOf(
                "Load the plan and critically review for gaps or unclear assumptions.",
                "Execute tasks in order without skipping verification steps.",
                "Run every specified build/test command and inspect real output.",
                "Report progress batch-by-batch and stop to ask if a blocker or spec mismatch arises."
            ),
            markdownContent = """
                |---
                |name: executing-plans
                |description: Use when you have a written implementation plan to execute in a separate session with review checkpoints.
                |---
                |
                |# Executing Plans
                |
                |1. **Load & Review Plan:** Read the full plan first. Flag blockers before starting.
                |2. **Execute Tasks Sequentially:** Follow each step exactly; mark tasks `in_progress` then `completed`.
                |3. **Verify Every Task:** Never mark a task complete until its verification command succeeds.
                |4. **Finish:** Transition to `finishing-a-development-branch` once all tasks pass.
            """.trimMargin()
        ),
        SuperpowerSkill(
            id = "subagent-driven-development",
            name = "subagent-driven-development",
            title = "Subagent-Driven Dev",
            category = SkillCategory.EXECUTION,
            ironLaw = "FRESH ISOLATED CONTEXT PER TASK + TWO-STAGE REVIEW (SPEC COMPLIANCE THEN CODE QUALITY).",
            triggerCondition = "When executing implementation plans with multiple independent tasks in the current session.",
            summary = "Dispatches a focused implementer per task, then runs two distinct review gates: (1) Spec Compliance review and (2) Code Quality review before advancing.",
            workflowSteps = listOf(
                "Provide full task specification and architectural context to an isolated implementer.",
                "Implementer writes tests, minimal code, self-reviews, and commits.",
                "Stage 1 Review: Verify implementation matches spec strictly (nothing missing, nothing extra).",
                "Stage 2 Review: Verify modularity, error handling, naming, and test coverage.",
                "Fix any review issues before marking task complete."
            ),
            markdownContent = """
                |---
                |name: subagent-driven-development
                |description: Use when executing implementation plans with independent tasks in the current session.
                |---
                |
                |# Subagent-Driven Development
                |
                |## Two-Stage Review Gate per Task
                |1. **Implementer** executes single task with TDD and self-review.
                |2. **Spec Compliance Reviewer** checks every requirement in the spec — no missing features, no over-building.
                |3. **Code Quality Reviewer** checks architecture, clarity, edge cases, and maintainability.
                |4. Only after BOTH reviewers approve does the task move to completed.
            """.trimMargin()
        ),
        SuperpowerSkill(
            id = "dispatching-parallel-agents",
            name = "dispatching-parallel-agents",
            title = "Dispatching Parallel Agents",
            category = SkillCategory.EXECUTION,
            ironLaw = "PARALLELIZE ONLY INDEPENDENT DOMAINS WITH ZERO SHARED STATE OR FILE CONFLICTS.",
            triggerCondition = "When facing 2+ independent tasks or unrelated test failures that can be investigated without shared state.",
            summary = "Splits unrelated problems into scoped, parallelizable work units with explicit file boundaries and integrates verified results cleanly.",
            workflowSteps = listOf(
                "Identify independent problem domains (separate modules/test suites).",
                "Verify tasks share no mutable state or overlapping file edits.",
                "Craft focused prompts with explicit scope, constraints, and expected output.",
                "Integrate all results and run the full combined verification suite."
            ),
            markdownContent = """
                |---
                |name: dispatching-parallel-agents
                |description: Use when facing 2+ independent tasks that can be worked on without shared state or sequential dependencies.
                |---
                |
                |# Dispatching Parallel Agents
                |
                |## When to Use
                |- 3+ unrelated test files failing from different root causes
                |- Independent subsystems with clean interfaces
                |
                |## Rules
                |- Never parallelize tasks that edit the same file
                |- Give each task explicit scope, context, and verification instructions
                |- Always run full-suite verification after merging parallel outputs
            """.trimMargin()
        ),
        SuperpowerSkill(
            id = "test-driven-development",
            name = "test-driven-development",
            title = "Test-Driven Development",
            category = SkillCategory.QUALITY,
            ironLaw = "NO PRODUCTION CODE WITHOUT A FAILING TEST FIRST.",
            triggerCondition = "When implementing any feature or bugfix, before writing implementation code.",
            summary = "Strict Red-Green-Refactor discipline. If production code was written before a failing test existed, delete the production code and start from the test.",
            workflowSteps = listOf(
                "RED: Write one minimal test describing the desired behavior.",
                "Verify RED: Run the test and confirm it fails for the expected missing feature (not syntax typo).",
                "GREEN: Write the simplest production code that makes the test pass.",
                "Verify GREEN: Run all tests and confirm 100% pass with pristine output.",
                "REFACTOR: Clean up duplication and naming while keeping tests green."
            ),
            markdownContent = """
                |---
                |name: test-driven-development
                |description: Use when implementing any feature or bugfix, before writing implementation code.
                |---
                |
                |# Test-Driven Development (TDD)
                |
                |## The Iron Law
                |NO PRODUCTION CODE WITHOUT A FAILING TEST FIRST.
                |Write code before the test? Delete it. Start over.
                |
                |## Red-Green-Refactor Cycle
                |1. **RED:** Write a focused unit test for one behavior.
                |2. **Verify RED:** Run `gradle :app:testDebugUnitTest` — watch it fail as expected.
                |3. **GREEN:** Write minimal code to pass the test.
                |4. **Verify GREEN:** Run tests — confirm green without warnings.
                |5. **REFACTOR:** Remove duplication, clarify names, re-run tests.
            """.trimMargin()
        ),
        SuperpowerSkill(
            id = "systematic-debugging",
            name = "systematic-debugging",
            title = "Systematic Debugging",
            category = SkillCategory.QUALITY,
            ironLaw = "NO FIXES WITHOUT ROOT CAUSE INVESTIGATION FIRST.",
            triggerCondition = "When encountering any bug, test failure, build failure, or unexpected behavior.",
            summary = "4-phase scientific debugging protocol: Root Cause Investigation -> Pattern Analysis -> Hypothesis & Testing -> Implementation. Stops shotgun debugging and symptom patching.",
            workflowSteps = listOf(
                "Phase 1 (Root Cause): Read full error logs, reproduce reliably, trace data flow backward to origin.",
                "Phase 2 (Pattern Analysis): Compare working vs broken code and inspect dependencies/assumptions.",
                "Phase 3 (Hypothesis): Form a single falsifiable theory and test minimally without altering unrelated code.",
                "Phase 4 (Implementation): Write a failing regression test first, apply single root-cause fix, verify."
            ),
            markdownContent = """
                |---
                |name: systematic-debugging
                |description: Use when encountering any bug, test failure, or unexpected behavior, before proposing fixes.
                |---
                |
                |# Systematic Debugging
                |
                |## The Iron Law
                |NO FIXES WITHOUT ROOT CAUSE INVESTIGATION FIRST.
                |
                |## Four Phases
                |1. **Root Cause Investigation:** Read exact stack traces/compiler errors; reproduce consistently; trace backward to where bad state originates.
                |2. **Pattern Analysis:** Compare against working examples in the codebase.
                |3. **Hypothesis & Testing:** Test one minimal hypothesis at a time. If 3 fixes fail, question the architecture.
                |4. **Implementation:** Create failing test case -> fix root cause -> verify full suite passes.
            """.trimMargin()
        ),
        SuperpowerSkill(
            id = "verification-before-completion",
            name = "verification-before-completion",
            title = "Verification Before Completion",
            category = SkillCategory.QUALITY,
            ironLaw = "NO COMPLETION CLAIMS WITHOUT FRESH VERIFICATION EVIDENCE.",
            triggerCondition = "Before claiming work is complete, fixed, or passing — prior to committing or creating PRs.",
            summary = "Prevents false confidence. Requires running the exact verification command in the current state, reading complete output, and confirming 0 errors before stating success.",
            workflowSteps = listOf(
                "Identify the exact command that proves the claim (build, unit tests, lint).",
                "Run the full command fresh AFTER the final edit.",
                "Read the complete exit code and failure count — never extrapolate from earlier runs.",
                "Only state completion with actual output evidence."
            ),
            markdownContent = """
                |---
                |name: verification-before-completion
                |description: Use when about to claim work is complete, fixed, or passing, before committing or creating PRs.
                |---
                |
                |# Verification Before Completion
                |
                |## The Iron Law
                |NO COMPLETION CLAIMS WITHOUT FRESH VERIFICATION EVIDENCE.
                |
                |## Gate Function
                |1. **IDENTIFY:** Which command proves this assertion?
                |2. **RUN:** Execute the full command fresh (not cached assumptions).
                |3. **READ:** Check full output, exit code, and warnings.
                |4. **VERIFY:** Confirm output matches claim before reporting success.
            """.trimMargin()
        ),
        SuperpowerSkill(
            id = "requesting-code-review",
            name = "requesting-code-review",
            title = "Requesting Code Review",
            category = SkillCategory.QUALITY,
            ironLaw = "AUDIT EVERY CHANGE AGAINST THE SPEC & CATEGORIZE ISSUES AS CRITICAL / IMPORTANT / MINOR.",
            triggerCondition = "When completing tasks, implementing major features, or before merging.",
            summary = "Performs a structured diff and architecture review checking spec compliance, security, edge cases, and test quality.",
            workflowSteps = listOf(
                "Gather git diff / changed files and the original spec or plan task.",
                "Check spec compliance: Are all requirements satisfied without unintended scope creep?",
                "Inspect error handling, edge cases, threading, and security rules.",
                "Classify findings as Critical (must fix now), Important (fix before merge), or Minor."
            ),
            markdownContent = """
                |---
                |name: requesting-code-review
                |description: Use when completing tasks, implementing major features, or before merging to verify work meets requirements.
                |---
                |
                |# Requesting Code Review
                |
                |## Review Dimensions
                |- **Spec Compliance:** Matches requirements and acceptance criteria.
                |- **Correctness & Edge Cases:** Nullability, timeouts, cancellation, error states.
                |- **Security & Policy:** No hardcoded secrets, safe permissions, clean rules.
                |- **Tests:** Real behavioral assertions, not tautological mocks.
            """.trimMargin()
        ),
        SuperpowerSkill(
            id = "receiving-code-review",
            name = "receiving-code-review",
            title = "Receiving Code Review",
            category = SkillCategory.QUALITY,
            ironLaw = "VERIFY TECHNICAL VALIDITY IN CODE BEFORE IMPLEMENTING ANY REVIEW SUGGESTION — NO BLIND AGREEMENT.",
            triggerCondition = "When receiving code review feedback, before implementing suggestions or replying.",
            summary = "Replaces performative agreement with rigorous technical evaluation: read, understand, verify against actual code, push back with evidence if wrong, or fix one item at a time.",
            workflowSteps = listOf(
                "Read the entire feedback without reacting defensively or agreeably ('You're absolutely right!').",
                "Check the actual codebase to verify whether the reviewer's premise holds.",
                "Ask clarifying questions if any item is ambiguous before coding.",
                "Fix Critical -> Important -> Minor items one by one, verifying tests after each."
            ),
            markdownContent = """
                |---
                |name: receiving-code-review
                |description: Use when receiving code review feedback, before implementing suggestions, especially if feedback seems unclear or questionable.
                |---
                |
                |# Receiving Code Review
                |
                |## Response Pattern
                |1. **Read** completely.
                |2. **Verify** against codebase reality before agreeing.
                |3. **Clarify** unclear items before touching code.
                |4. **Evaluate** — push back technically if a suggestion breaks invariants or YAGNI.
                |5. **Implement** one fix at a time and re-test.
            """.trimMargin()
        ),
        SuperpowerSkill(
            id = "finishing-a-development-branch",
            name = "finishing-a-development-branch",
            title = "Finishing a Branch",
            category = SkillCategory.GIT,
            ironLaw = "VERIFY FULL TEST SUITE FIRST, THEN PRESENT CLEAN MERGE / PR / KEEP / DISCARD OPTIONS.",
            triggerCondition = "When implementation is complete, all tests pass, and you need to integrate the work.",
            summary = "Standardized wrap-up workflow: verify tests, determine base branch, present clear integration choices, execute safely, and clean up worktrees.",
            workflowSteps = listOf(
                "Run the full test suite and build check; stop if anything fails.",
                "Identify target base branch (`main` / `master`) and inspect unpushed commits.",
                "Choose integration strategy: (1) Merge locally, (2) Push & open Pull Request, (3) Keep branch, (4) Discard.",
                "Execute integration and remove temporary worktree directories cleanly."
            ),
            markdownContent = """
                |---
                |name: finishing-a-development-branch
                |description: Use when implementation is complete, all tests pass, and you need to decide how to integrate the work.
                |---
                |
                |# Finishing a Development Branch
                |
                |## Four-Step Protocol
                |1. **Verify Tests:** Confirm full suite passes cleanly.
                |2. **Determine Base Branch:** Identify `main` or target integration branch.
                |3. **Present Options:**
                |   - Merge back to base locally
                |   - Push and create Pull Request
                |   - Keep branch as-is
                |   - Discard work (requires explicit typed confirmation)
                |4. **Cleanup:** Remove temporary worktrees cleanly.
            """.trimMargin()
        ),
        SuperpowerSkill(
            id = "writing-skills",
            name = "writing-skills",
            title = "Writing Skills",
            category = SkillCategory.META,
            ironLaw = "TREAT SKILL AUTHORING LIKE TDD: TEST WITHOUT SKILL FIRST, WRITE SKILL, VERIFY COMPLIANCE.",
            triggerCondition = "When creating new reusable skills, editing existing skills, or codifying project workflows.",
            summary = "Guidelines for authoring crisp, discoverable `SKILL.md` packs using YAML frontmatter, concrete triggers, Iron Laws, and pressure-tested anti-rationalization rules.",
            workflowSteps = listOf(
                "Baseline test: Observe where agents fail or take shortcuts without the skill.",
                "Draft `SKILL.md` with clear YAML `name` and trigger-oriented `description` ('Use when...').",
                "Keep instructions concise, actionable, and free of vague platitudes.",
                "Save under `skills/<skill-name>/SKILL.md` and pressure-test against edge cases."
            ),
            markdownContent = """
                |---
                |name: writing-skills
                |description: Use when creating new skills, editing existing skills, or verifying skills work before deployment.
                |---
                |
                |# Writing Skills
                |
                |## Anatomy of a SKILL.md
                |```markdown
                |---
                |name: my-skill-name
                |description: Use when [exact triggering symptoms or situations]
                |---
                |```
                |
                |## Authoring TDD
                |1. **RED:** Run scenario without the skill and record exact failure modes.
                |2. **GREEN:** Write minimal skill addressing those exact failures.
                |3. **REFACTOR:** Tighten triggers, add explicit Iron Law and red-flag table, re-test.
            """.trimMargin()
        )
    )

    fun loadProjectCustomSkills(projectDir: File?): List<SuperpowerSkill> {
        if (projectDir == null || !projectDir.isDirectory) return emptyList()
        val skillsRoot = File(projectDir, "skills")
        if (!skillsRoot.isDirectory) return emptyList()
        return skillsRoot.listFiles()
            ?.filter { it.isDirectory && File(it, "SKILL.md").isFile }
            ?.mapNotNull { dir ->
                val mdFile = File(dir, "SKILL.md")
                val content = runCatching { mdFile.readText() }.getOrNull() ?: return@mapNotNull null
                parseSkillMarkdown(dir.name, content, isSyncedFromGitHub = false, isCustom = true)
            }
            ?: emptyList()
    }

    fun loadCachedSyncedSkills(cacheDir: File): Map<String, String> {
        val dir = File(cacheDir, "superpowers-skills")
        if (!dir.isDirectory) return emptyMap()
        val map = mutableMapOf<String, String>()
        dir.listFiles()?.filter { it.isDirectory }?.forEach { skillDir ->
            val file = File(skillDir, "SKILL.md")
            if (file.isFile) {
                runCatching { file.readText() }.getOrNull()?.let { map[skillDir.name] = it }
            }
        }
        return map
    }

    fun mergeWithSyncedAndCustom(
        syncedOverrides: Map<String, String>,
        projectDir: File?
    ): List<SuperpowerSkill> {
        val base = bundledSkills.map { skill ->
            val syncedMd = syncedOverrides[skill.id]
            if (syncedMd != null) {
                skill.copy(markdownContent = syncedMd, isSyncedFromGitHub = true)
            } else {
                skill
            }
        }
        val knownIds = base.map { it.id }.toSet()
        val extraSynced = syncedOverrides.filterKeys { it !in knownIds }.map { (id, md) ->
            parseSkillMarkdown(id, md, isSyncedFromGitHub = true, isCustom = false)
        }
        val custom = loadProjectCustomSkills(projectDir)
            .filter { c -> c.id !in knownIds }
        return base + extraSynced + custom
    }

    fun parseSkillMarkdown(
        id: String,
        markdown: String,
        isSyncedFromGitHub: Boolean,
        isCustom: Boolean
    ): SuperpowerSkill {
        val lines = markdown.lines()
        val description = lines.firstOrNull { it.trim().startsWith("description:") }
            ?.substringAfter("description:")?.trim()?.trim('"', '\'')
            ?: "Custom skill loaded from skills/$id/SKILL.md"
        val heading = lines.firstOrNull { it.trim().startsWith("# ") }
            ?.removePrefix("# ")?.trim()
            ?: id.split('-').joinToString(" ") { w -> w.replaceFirstChar { it.uppercase() } }
        return SuperpowerSkill(
            id = id,
            name = id,
            title = heading,
            category = if (isCustom) SkillCategory.META else SkillCategory.WORKFLOW,
            ironLaw = "FOLLOW ${id.uppercase()} SPECIFICATION STRICTLY.",
            triggerCondition = description,
            summary = description,
            workflowSteps = lines.filter { it.trim().matches(Regex("""^(\d+\.|-)\s+.*""")) }
                .take(5)
                .map { it.trim().replaceFirst(Regex("""^(\d+\.|-)\s+"""), "").take(140) }
                .ifEmpty { listOf("Read SKILL.md specification and follow step-by-step.") },
            markdownContent = markdown,
            isSyncedFromGitHub = isSyncedFromGitHub,
            isCustom = isCustom
        )
    }
}
