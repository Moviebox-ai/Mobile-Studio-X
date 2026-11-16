package com.aaryo.mobilestudio.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aaryo.mobilestudio.superpowers.GitHubImportState
import com.aaryo.mobilestudio.superpowers.ReviewFinding
import com.aaryo.mobilestudio.superpowers.ReviewSeverity
import com.aaryo.mobilestudio.superpowers.SkillCategory
import com.aaryo.mobilestudio.superpowers.SuperpowerPlanTask
import com.aaryo.mobilestudio.superpowers.SuperpowerSkill
import com.aaryo.mobilestudio.superpowers.SuperpowersAiState
import com.aaryo.mobilestudio.superpowers.SuperpowersStage
import com.aaryo.mobilestudio.superpowers.TddPhase
import com.aaryo.mobilestudio.toolchain.BuildDiagnostic
import java.io.File

@Composable
fun SuperpowersScreen(
    project: File?,
    skills: List<SuperpowerSkill>,
    stage: SuperpowersStage,
    aiState: SuperpowersAiState,
    planTitle: String,
    planTasks: List<SuperpowerPlanTask>,
    reviewFindings: List<ReviewFinding>,
    gitHubImportState: GitHubImportState,
    syncedCount: Int,
    activeDiagnostic: BuildDiagnostic?,
    onBack: () -> Unit,
    onBell: () -> Unit,
    onSelectStage: (SuperpowersStage) -> Unit,
    onRunSkill: (SuperpowerSkill, String) -> Unit,
    onCancelAi: () -> Unit,
    onGeneratePlan: (String) -> Unit,
    onToggleTask: (String) -> Unit,
    onAdvanceTddPhase: (String) -> Unit,
    onSaveDoc: (subdir: String, slug: String, content: String) -> File?,
    onRunCodeReview: (String) -> Unit,
    onDebugBuildFailure: () -> Unit,
    onSyncFromGitHub: () -> Unit,
    onCreateCustomSkill: (String, String, String, String) -> Unit,
    onImportGitHubRepo: (String, String?) -> Unit,
    onResetGitHubImport: () -> Unit,
    onOpenProjectInEditor: (File) -> Unit,
    onRunBuildTask: (String) -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) }
    var promptText by remember(stage) { mutableStateOf("") }
    var inspectedSkill by remember { mutableStateOf<SuperpowerSkill?>(null) }
    var showCreateSkill by remember { mutableStateOf(false) }

    val activeSkill = remember(skills, stage) {
        skills.firstOrNull { it.id == stage.skillId } ?: skills.first()
    }

    Column(Modifier.fillMaxSize()) {
        DsTopBar(
            title = "Superpowers",
            subtitle = "obra/superpowers · ${project?.name ?: "No project"}",
            leadingIcon = Icons.AutoMirrored.Filled.ArrowBack,
            onLeading = onBack,
            onBell = onBell
        )

        Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            DsTabs(
                items = listOf("Workflow", "Skills", "Review", "GitHub"),
                selected = selectedTab,
                onSelect = { selectedTab = it },
                modifier = Modifier.testTag("superpowers_tabs")
            )
        }

        Spacer(Modifier.height(10.dp))

        Box(Modifier.weight(1f).fillMaxWidth()) {
            when (selectedTab) {
                0 -> WorkflowTab(
                    project = project,
                    stage = stage,
                    activeSkill = activeSkill,
                    promptText = promptText,
                    onPromptChange = { promptText = it },
                    aiState = aiState,
                    planTitle = planTitle,
                    planTasks = planTasks,
                    onSelectStage = onSelectStage,
                    onInspectSkill = { inspectedSkill = activeSkill },
                    onRunSkill = { onRunSkill(activeSkill, promptText) },
                    onCancelAi = onCancelAi,
                    onGeneratePlan = {
                        val source = when {
                            promptText.isNotBlank() -> promptText
                            aiState is SuperpowersAiState.Success -> aiState.text
                            else -> ""
                        }
                        onGeneratePlan(source)
                    },
                    onSaveOutputAsSpec = { text ->
                        onSaveDoc("docs/specs", "${project?.name ?: "feature"}-spec", text)
                    },
                    onToggleTask = onToggleTask,
                    onAdvanceTddPhase = onAdvanceTddPhase
                )
                1 -> SkillsTab(
                    skills = skills,
                    syncedCount = syncedCount,
                    busy = aiState is SuperpowersAiState.Loading || aiState is SuperpowersAiState.Streaming,
                    onSelectSkill = { inspectedSkill = it },
                    onSyncFromGitHub = onSyncFromGitHub,
                    onCreateSkillClick = { showCreateSkill = true }
                )
                2 -> ReviewAndDebugTab(
                    project = project,
                    aiState = aiState,
                    activeDiagnostic = activeDiagnostic,
                    reviewFindings = reviewFindings,
                    onDebugBuild = {
                        selectedTab = 0
                        onDebugBuildFailure()
                    },
                    onRunSystematicDebug = { err ->
                        val skill = skills.firstOrNull { it.id == "systematic-debugging" } ?: activeSkill
                        selectedTab = 0
                        onSelectStage(SuperpowersStage.VERIFICATION)
                        onRunSkill(skill, err)
                    },
                    onRunCodeReview = onRunCodeReview,
                    onRunVerification = onRunBuildTask
                )
                else -> GitHubRepoTab(
                    importState = gitHubImportState,
                    syncedCount = syncedCount,
                    onImportRepo = onImportGitHubRepo,
                    onSyncSkills = onSyncFromGitHub,
                    onOpenProject = onOpenProjectInEditor,
                    onReset = onResetGitHubImport
                )
            }
        }
    }

    inspectedSkill?.let { skill ->
        SkillDetailDialog(
            skill = skill,
            onDismiss = { inspectedSkill = null },
            onRunSkill = { chosen ->
                inspectedSkill = null
                val mappedStage = SuperpowersStage.values().firstOrNull { it.skillId == chosen.id }
                if (mappedStage != null) onSelectStage(mappedStage)
                selectedTab = 0
                if (promptText.isNotBlank()) {
                    onRunSkill(chosen, promptText)
                } else {
                    promptText = "Apply ${chosen.name} to ${project?.name ?: "this project"}."
                }
            }
        )
    }

    if (showCreateSkill) {
        CreateSkillDialog(
            onDismiss = { showCreateSkill = false },
            onCreate = onCreateCustomSkill
        )
    }
}

@Composable
private fun WorkflowTab(
    project: File?,
    stage: SuperpowersStage,
    activeSkill: SuperpowerSkill,
    promptText: String,
    onPromptChange: (String) -> Unit,
    aiState: SuperpowersAiState,
    planTitle: String,
    planTasks: List<SuperpowerPlanTask>,
    onSelectStage: (SuperpowersStage) -> Unit,
    onInspectSkill: () -> Unit,
    onRunSkill: () -> Unit,
    onCancelAi: () -> Unit,
    onGeneratePlan: () -> Unit,
    onSaveOutputAsSpec: (String) -> File?,
    onToggleTask: (String) -> Unit,
    onAdvanceTddPhase: (String) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    val busy = aiState is SuperpowersAiState.Loading || aiState is SuperpowersAiState.Streaming
    var savedNotice by remember { mutableStateOf<String?>(null) }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SuperpowersStage.values().forEach { s ->
                val selected = s == stage
                Surface(
                    onClick = { onSelectStage(s) },
                    color = if (selected) Ds.Purple else Ds.Card,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, if (selected) Ds.PurpleSoft else Ds.Line),
                    modifier = Modifier.heightIn(min = 48.dp).testTag("stage_chip_${s.shortLabel.lowercase()}")
                ) {
                    Row(
                        Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "${s.index + 1}",
                            color = if (selected) Color.White else Ds.PurpleSoft,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            s.shortLabel,
                            color = if (selected) Color.White else Ds.OnBg,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }

        DsCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(36.dp).clip(RoundedCornerShape(10.dp))
                        .background(Brush.linearGradient(listOf(Ds.Purple, Ds.Cyan))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Bolt, null, tint = Color.White, modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(stage.label, color = Ds.OnBg, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("Skill: ${activeSkill.name}", color = Ds.PurpleSoft, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                }
                TextButton(onClick = onInspectSkill, modifier = Modifier.testTag("inspect_active_skill_button")) {
                    Text("SKILL.md", color = Ds.Cyan, fontSize = 12.sp)
                }
            }
            Surface(
                color = Ds.Orange.copy(alpha = 0.10f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, Ds.Orange.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "IRON LAW: ${activeSkill.ironLaw}",
                    color = Ds.Orange,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(8.dp)
                )
            }
            Text(stage.description, color = Ds.Muted, fontSize = 12.sp)
            OutlinedTextField(
                value = promptText,
                onValueChange = onPromptChange,
                label = { Text("Task / Feature Input (${project?.name ?: "No project"})") },
                placeholder = { Text(stage.defaultPromptHint) },
                minLines = 2,
                maxLines = 5,
                colors = dsFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("superpowers_workflow_prompt")
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DsButton(
                    text = if (busy) "Running..." else "Run ${stage.shortLabel}",
                    icon = Icons.Default.AutoAwesome,
                    onClick = onRunSkill,
                    enabled = !busy && promptText.isNotBlank(),
                    modifier = Modifier.weight(1f).testTag("run_stage_skill_button")
                )
                if (stage == SuperpowersStage.BRAINSTORMING || stage == SuperpowersStage.WRITING_PLANS) {
                    DsButton(
                        text = "TDD Plan",
                        icon = Icons.Default.Checklist,
                        onClick = onGeneratePlan,
                        primary = false,
                        enabled = !busy && (promptText.isNotBlank() || aiState is SuperpowersAiState.Success),
                        modifier = Modifier.weight(1f).testTag("generate_tdd_plan_button")
                    )
                }
            }
            if (busy) {
                OutlinedButton(
                    onClick = onCancelAi,
                    border = BorderStroke(1.dp, Ds.Red),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Cancel AI Run", color = Ds.Red, fontSize = 12.sp)
                }
            }
        }

        when (aiState) {
            is SuperpowersAiState.Loading -> {
                DsCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(color = Ds.PurpleSoft, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(10.dp))
                        Text(aiState.label, color = Ds.OnBg, fontSize = 13.sp)
                    }
                }
            }
            is SuperpowersAiState.Streaming -> {
                AiOutputCard(
                    title = "Streaming · ${aiState.skillName}",
                    text = aiState.text,
                    isStreaming = true,
                    savedNotice = null,
                    onCopy = { clipboard.setText(AnnotatedString(aiState.text)) },
                    onSaveSpec = null,
                    onConvertToPlan = null
                )
            }
            is SuperpowersAiState.Success -> {
                AiOutputCard(
                    title = "Output · ${aiState.skillName}",
                    text = aiState.text,
                    isStreaming = false,
                    savedNotice = aiState.savedArtifact?.name?.let { "Saved: $it" } ?: savedNotice,
                    onCopy = { clipboard.setText(AnnotatedString(aiState.text)) },
                    onSaveSpec = if (project != null) {
                        {
                            val file = onSaveOutputAsSpec(aiState.text)
                            if (file != null) savedNotice = "Saved: docs/specs/${file.name}"
                        }
                    } else null,
                    onConvertToPlan = if (stage == SuperpowersStage.BRAINSTORMING) {
                        { onGeneratePlan() }
                    } else null
                )
            }
            is SuperpowersAiState.Error -> {
                Surface(
                    color = Ds.Red.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, Ds.Red),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.ErrorOutline, null, tint = Ds.Red)
                        Spacer(Modifier.width(10.dp))
                        Text(aiState.message, color = Ds.OnBg, fontSize = 12.sp, modifier = Modifier.weight(1f))
                    }
                }
            }
            SuperpowersAiState.Idle -> Unit
        }

        if (planTasks.isNotEmpty()) {
            DsCard {
                val doneCount = planTasks.count { it.completed }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.PlaylistAddCheck, null, tint = Ds.Green)
                    Spacer(Modifier.width(8.dp))
                    Text(planTitle, color = Ds.OnBg, fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.weight(1f))
                    Text("$doneCount/${planTasks.size}", color = Ds.Green, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                planTasks.forEach { task ->
                    PlanTaskRow(
                        task = task,
                        onToggle = { onToggleTask(task.id) },
                        onAdvancePhase = { onAdvanceTddPhase(task.id) }
                    )
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun AiOutputCard(
    title: String,
    text: String,
    isStreaming: Boolean,
    savedNotice: String?,
    onCopy: () -> Unit,
    onSaveSpec: (() -> Unit)?,
    onConvertToPlan: (() -> Unit)?
) {
    DsCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.AutoAwesome, null, tint = Ds.PurpleSoft, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(title, color = Ds.OnBg, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.weight(1f))
            if (isStreaming) {
                CircularProgressIndicator(color = Ds.Cyan, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
            } else {
                TextButton(onClick = onCopy) { Text("Copy", color = Ds.PurpleSoft, fontSize = 12.sp) }
            }
        }
        Surface(
            color = Ds.TerminalBg,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, Ds.Line),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text,
                color = Color(0xFFE0E5F5),
                fontSize = 12.sp,
                lineHeight = 18.sp,
                modifier = Modifier.padding(12.dp)
            )
        }
        if (savedNotice != null) {
            Text(savedNotice, color = Ds.Green, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        }
        if (!isStreaming && (onSaveSpec != null || onConvertToPlan != null)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (onSaveSpec != null) {
                    DsButton("Save Spec (.md)", Icons.Default.Save, onSaveSpec, Modifier.weight(1f), primary = false)
                }
                if (onConvertToPlan != null) {
                    DsButton("Generate Plan", Icons.Default.Checklist, onConvertToPlan, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun PlanTaskRow(
    task: SuperpowerPlanTask,
    onToggle: () -> Unit,
    onAdvancePhase: () -> Unit
) {
    val phaseColor = when (task.tddPhase) {
        TddPhase.RED -> Ds.Red
        TddPhase.GREEN -> Ds.Green
        TddPhase.REFACTOR -> Ds.Cyan
        TddPhase.VERIFIED -> Ds.PurpleSoft
    }
    Surface(
        color = Ds.Field,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, if (task.completed) Ds.Green.copy(alpha = 0.5f) else Ds.Line),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = task.completed,
                    onCheckedChange = { onToggle() },
                    colors = CheckboxDefaults.colors(checkedColor = Ds.Green)
                )
                Text(task.title, color = Ds.OnBg, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, modifier = Modifier.weight(1f))
                Surface(
                    onClick = onAdvancePhase,
                    color = phaseColor.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, phaseColor)
                ) {
                    Text(
                        task.tddPhase.badge,
                        color = phaseColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            Text(task.description, color = Ds.Muted, fontSize = 11.sp)
            if (task.targetFiles.isNotEmpty()) {
                Text(
                    "Files: ${task.targetFiles.joinToString()}",
                    color = Ds.Cyan,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp
                )
            }
            Text(
                "Verify: ${task.verificationCommand}",
                color = Ds.PurpleSoft,
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
private fun SkillsTab(
    skills: List<SuperpowerSkill>,
    syncedCount: Int,
    busy: Boolean,
    onSelectSkill: (SuperpowerSkill) -> Unit,
    onSyncFromGitHub: () -> Unit,
    onCreateSkillClick: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<SkillCategory?>(null) }

    val filtered = remember(skills, query, selectedCategory) {
        skills.filter { s ->
            (selectedCategory == null || s.category == selectedCategory) &&
                (query.isBlank() || s.title.contains(query, true) || s.name.contains(query, true) || s.summary.contains(query, true))
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DsButton(
                text = if (syncedCount > 0) "Synced ($syncedCount)" else "Sync GitHub",
                icon = Icons.Default.Sync,
                onClick = onSyncFromGitHub,
                enabled = !busy,
                modifier = Modifier.weight(1f).testTag("sync_superpowers_github_button")
            )
            DsButton(
                text = "Write Skill",
                icon = Icons.Default.Add,
                onClick = onCreateSkillClick,
                primary = false,
                modifier = Modifier.weight(1f).testTag("write_custom_skill_button")
            )
        }

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search ${skills.size} superpowers skills...") },
            leadingIcon = { Icon(Icons.Default.Search, null, tint = Ds.Muted) },
            singleLine = true,
            colors = dsFieldColors(),
            modifier = Modifier.fillMaxWidth().testTag("skills_search_input")
        )

        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedCategory == null,
                onClick = { selectedCategory = null },
                label = { Text("All (${skills.size})", fontSize = 11.sp) }
            )
            SkillCategory.values().forEach { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                    label = { Text(cat.label, fontSize = 11.sp) }
                )
            }
        }

        filtered.forEach { skill ->
            Surface(
                onClick = { onSelectSkill(skill) },
                color = Ds.Card,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, Ds.Line),
                modifier = Modifier.fillMaxWidth().testTag("skill_card_${skill.id}")
            ) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)).background(Ds.PurpleDeep),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            if (skill.isCustom) Icons.Default.EditNote else Icons.Default.AutoAwesome,
                            null,
                            tint = Ds.PurpleSoft,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(skill.title, color = Ds.OnBg, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.weight(1f, fill = false))
                            Spacer(Modifier.width(6.dp))
                            Text(skill.category.label, color = Ds.Cyan, fontSize = 10.sp)
                        }
                        Text(skill.ironLaw, color = Ds.Orange, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(skill.summary, color = Ds.Muted, fontSize = 11.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                    Icon(Icons.Default.ChevronRight, null, tint = Ds.Muted)
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun ReviewAndDebugTab(
    project: File?,
    aiState: SuperpowersAiState,
    activeDiagnostic: BuildDiagnostic?,
    reviewFindings: List<ReviewFinding>,
    onDebugBuild: () -> Unit,
    onRunSystematicDebug: (String) -> Unit,
    onRunCodeReview: (String) -> Unit,
    onRunVerification: (String) -> Unit
) {
    var bugInput by remember { mutableStateOf("") }
    var reviewGoal by remember { mutableStateOf("") }
    val busy = aiState is SuperpowersAiState.Loading || aiState is SuperpowersAiState.Streaming

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        DsCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.BugReport, null, tint = Ds.Orange)
                Spacer(Modifier.width(8.dp))
                Text("Systematic Debugging (4-Phase)", color = Ds.OnBg, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
            Text("Iron Law: NO FIXES WITHOUT ROOT CAUSE INVESTIGATION FIRST.", color = Ds.Orange, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            if (activeDiagnostic != null) {
                Text("Latest build error: ${activeDiagnostic.summary}", color = Ds.Red, fontSize = 12.sp)
                DsButton("Debug Latest Build Error", Icons.Default.Troubleshoot, onDebugBuild, enabled = !busy)
            }
            OutlinedTextField(
                value = bugInput,
                onValueChange = { bugInput = it },
                label = { Text("Stack trace, compiler error, or unexpected behavior") },
                minLines = 2,
                colors = dsFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("systematic_debug_input")
            )
            DsButton(
                text = "Investigate Root Cause",
                icon = Icons.Default.Search,
                onClick = { onRunSystematicDebug(bugInput) },
                enabled = !busy && bugInput.isNotBlank(),
                primary = false
            )
        }

        DsCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.RateReview, null, tint = Ds.PurpleSoft)
                Spacer(Modifier.width(8.dp))
                Text("Code Review (requesting-code-review)", color = Ds.OnBg, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
            Text("Audits ${project?.name ?: "the active project"} against requirements & classifies Critical / Important / Minor findings.", color = Ds.Muted, fontSize = 12.sp)
            OutlinedTextField(
                value = reviewGoal,
                onValueChange = { reviewGoal = it },
                label = { Text("Spec / Acceptance criteria (optional)") },
                colors = dsFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("code_review_goal_input")
            )
            DsButton(
                text = if (busy) "Auditing..." else "Run Code Review",
                icon = Icons.Default.Verified,
                onClick = { onRunCodeReview(reviewGoal) },
                enabled = !busy && project != null,
                modifier = Modifier.testTag("run_code_review_button")
            )
            reviewFindings.forEach { f ->
                val color = when (f.severity) {
                    ReviewSeverity.CRITICAL -> Ds.Red
                    ReviewSeverity.IMPORTANT -> Ds.Orange
                    ReviewSeverity.MINOR -> Ds.Cyan
                }
                Surface(
                    color = Ds.Field,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, color.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(color = color.copy(alpha = 0.16f), shape = RoundedCornerShape(6.dp)) {
                                Text(f.severity.label.uppercase(), color = color, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(f.fileOrArea, color = Ds.OnBg, fontFamily = FontFamily.Monospace, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Text(f.issue, color = Ds.OnBg, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text("Fix: ${f.recommendation}", color = Ds.Muted, fontSize = 11.sp)
                    }
                }
            }
        }

        DsCard {
            Text("Verification Gate (verification-before-completion)", color = Ds.OnBg, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text("Run fresh checks before claiming completion:", color = Ds.Muted, fontSize = 12.sp)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DsButton("Unit Tests", Icons.Default.Science, { onRunVerification("testDebugUnitTest") }, Modifier.weight(1f), primary = false)
                DsButton("Debug APK", Icons.Default.PlayArrow, { onRunVerification("assembleDebug") }, Modifier.weight(1f), primary = false)
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun GitHubRepoTab(
    importState: GitHubImportState,
    syncedCount: Int,
    onImportRepo: (String, String?) -> Unit,
    onSyncSkills: () -> Unit,
    onOpenProject: (File) -> Unit,
    onReset: () -> Unit
) {
    var repoInput by remember { mutableStateOf("obra/superpowers") }
    var branchInput by remember { mutableStateOf("") }
    val busy = importState is GitHubImportState.Downloading

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            color = Color(0xFF1A1533),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Brush.horizontalGradient(listOf(Ds.Purple, Ds.Cyan))),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Hub, null, tint = Ds.PurpleSoft, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("github.com/obra/superpowers", color = Ds.OnBg, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
                Text(
                    "Agentic skills framework & SDLC methodology. Sync its live SKILL.md definitions or clone the full repository directly into your Mobile Studio X workspace.",
                    color = Ds.Muted,
                    fontSize = 12.sp
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DsButton(
                        text = if (syncedCount > 0) "Re-Sync ($syncedCount)" else "Sync Skills",
                        icon = Icons.Default.Sync,
                        onClick = onSyncSkills,
                        enabled = !busy,
                        modifier = Modifier.weight(1f)
                    )
                    DsButton(
                        text = "Clone Repo",
                        icon = Icons.Default.Download,
                        onClick = { onImportRepo("obra/superpowers", null) },
                        enabled = !busy,
                        primary = false,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        DsCard {
            Text("Import Any GitHub Repository", color = Ds.OnBg, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text("Works without a local git binary by downloading the repository zipball directly.", color = Ds.Muted, fontSize = 12.sp)
            OutlinedTextField(
                value = repoInput,
                onValueChange = { repoInput = it },
                label = { Text("Repository (owner/repo or URL)") },
                singleLine = true,
                enabled = !busy,
                colors = dsFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("github_tab_repo_input")
            )
            OutlinedTextField(
                value = branchInput,
                onValueChange = { branchInput = it },
                label = { Text("Branch (optional)") },
                singleLine = true,
                enabled = !busy,
                colors = dsFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            DsButton(
                text = if (busy) "Downloading..." else "Import to Workspace",
                icon = Icons.Default.CloudDownload,
                onClick = { onImportRepo(repoInput, branchInput.takeIf { it.isNotBlank() }) },
                enabled = !busy && repoInput.isNotBlank(),
                modifier = Modifier.testTag("github_tab_import_button")
            )

            when (importState) {
                is GitHubImportState.Downloading -> {
                    Text(importState.message, color = Ds.Cyan, fontSize = 12.sp)
                    if (importState.fraction != null) {
                        LinearProgressIndicator(
                            progress = { importState.fraction },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                            color = Ds.Purple,
                            trackColor = Ds.Line
                        )
                    } else {
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                            color = Ds.Purple,
                            trackColor = Ds.Line
                        )
                    }
                }
                is GitHubImportState.Success -> {
                    Text(
                        "Imported '${importState.projectDir.name}' (${importState.fileCount} files).",
                        color = Ds.Green,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    DsButton(
                        text = "Open in Code Editor",
                        icon = Icons.Default.Code,
                        onClick = {
                            val dir = importState.projectDir
                            onReset()
                            onOpenProject(dir)
                        }
                    )
                }
                is GitHubImportState.Error -> {
                    Text(importState.message, color = Ds.Red, fontSize = 12.sp)
                }
                GitHubImportState.Idle -> Unit
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}
