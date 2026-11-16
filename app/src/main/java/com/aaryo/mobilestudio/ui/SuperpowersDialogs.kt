package com.aaryo.mobilestudio.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aaryo.mobilestudio.superpowers.GitHubImportState
import com.aaryo.mobilestudio.superpowers.SuperpowerSkill
import java.io.File

@Composable
fun SkillDetailDialog(
    skill: SuperpowerSkill,
    onDismiss: () -> Unit,
    onRunSkill: (SuperpowerSkill) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var showRaw by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Ds.Card,
        shape = RoundedCornerShape(20.dp),
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = Ds.PurpleDeep,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            skill.category.label.uppercase(),
                            color = Ds.PurpleSoft,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    if (skill.isSyncedFromGitHub) {
                        Surface(color = Color(0xFF1B3A2A), shape = RoundedCornerShape(8.dp)) {
                            Text(
                                "GITHUB SYNCED",
                                color = Ds.Green,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    } else if (skill.isCustom) {
                        Surface(color = Color(0xFF16323A), shape = RoundedCornerShape(8.dp)) {
                            Text(
                                "CUSTOM SKILL",
                                color = Ds.Cyan,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
                Text(skill.title, color = Ds.OnBg, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("skills/${skill.name}/SKILL.md", color = Ds.Muted, fontFamily = FontFamily.Monospace, fontSize = 11.sp)
            }
        },
        text = {
            Column(
                Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = Ds.Orange.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, Ds.Orange.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("IRON LAW", color = Ds.Orange, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        Text(skill.ironLaw, color = Ds.OnBg, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

                Text("When to use: ${skill.triggerCondition}", color = Ds.Cyan, fontSize = 12.sp)
                Text(skill.summary, color = Ds.Muted, fontSize = 12.sp)

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(if (showRaw) "SKILL.md" else "Workflow Checklist", color = Ds.OnBg, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Row {
                        TextButton(onClick = { clipboard.setText(AnnotatedString(skill.markdownContent)) }) {
                            Text("Copy MD", color = Ds.PurpleSoft, fontSize = 12.sp)
                        }
                        TextButton(onClick = { showRaw = !showRaw }) {
                            Text(if (showRaw) "Steps" else "Raw MD", color = Ds.Cyan, fontSize = 12.sp)
                        }
                    }
                }

                if (showRaw) {
                    Surface(
                        color = Ds.TerminalBg,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Ds.Line),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            skill.markdownContent,
                            color = Color(0xFFD6DBEA),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                } else {
                    skill.workflowSteps.forEachIndexed { idx, step ->
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                            Box(
                                Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(Ds.PurpleDeep),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("${idx + 1}", color = Ds.PurpleSoft, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(step, color = Ds.OnBg, fontSize = 12.sp, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onRunSkill(skill) },
                colors = ButtonDefaults.buttonColors(containerColor = Ds.Purple),
                modifier = Modifier.testTag("run_skill_dialog_button")
            ) {
                Icon(Icons.Default.AutoAwesome, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Use Skill")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = Ds.Muted)
            }
        }
    )
}

@Composable
fun CreateSkillDialog(
    onDismiss: () -> Unit,
    onCreate: (name: String, description: String, ironLaw: String, steps: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("Use when ") }
    var ironLaw by remember { mutableStateOf("") }
    var steps by remember { mutableStateOf("Inspect context\nWrite failing test\nVerify fresh output") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Ds.Card,
        shape = RoundedCornerShape(20.dp),
        title = { Text("Create Custom Skill (writing-skills)", color = Ds.OnBg, fontWeight = FontWeight.Bold, fontSize = 17.sp) },
        text = {
            Column(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Saves skills/<name>/SKILL.md inside the active project.", color = Ds.Muted, fontSize = 12.sp)
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Skill slug (e.g. compose-accessibility)") },
                    singleLine = true,
                    colors = dsFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("create_skill_name_input")
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Trigger description") },
                    colors = dsFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("create_skill_desc_input")
                )
                OutlinedTextField(
                    value = ironLaw,
                    onValueChange = { ironLaw = it },
                    label = { Text("Iron Law (non-negotiable rule)") },
                    colors = dsFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("create_skill_law_input")
                )
                OutlinedTextField(
                    value = steps,
                    onValueChange = { steps = it },
                    label = { Text("Workflow steps (one per line)") },
                    minLines = 3,
                    colors = dsFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("create_skill_steps_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onCreate(name, description, ironLaw, steps)
                    onDismiss()
                },
                enabled = name.isNotBlank() && description.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = Ds.Purple),
                modifier = Modifier.testTag("save_custom_skill_button")
            ) {
                Text("Save SKILL.md")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = Ds.Muted) }
        }
    )
}

@Composable
fun GitHubImportDialog(
    initialRepo: String = "obra/superpowers",
    importState: GitHubImportState,
    onImport: (String, String?) -> Unit,
    onOpenProject: (File) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit
) {
    var repoInput by remember { mutableStateOf(initialRepo) }
    var branchInput by remember { mutableStateOf("") }
    val busy = importState is GitHubImportState.Downloading

    AlertDialog(
        onDismissRequest = { if (!busy) { onReset(); onDismiss() } },
        containerColor = Ds.Card,
        shape = RoundedCornerShape(20.dp),
        title = { Text("Import GitHub Repository", color = Ds.OnBg, fontWeight = FontWeight.Bold, fontSize = 18.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Downloads the repository archive directly via GitHub API into your Mobile Studio X workspace (no local git binary required).",
                    color = Ds.Muted,
                    fontSize = 12.sp
                )
                OutlinedTextField(
                    value = repoInput,
                    onValueChange = { repoInput = it },
                    label = { Text("owner/repo or GitHub URL") },
                    placeholder = { Text("obra/superpowers") },
                    singleLine = true,
                    enabled = !busy,
                    colors = dsFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("github_dialog_repo_input")
                )
                OutlinedTextField(
                    value = branchInput,
                    onValueChange = { branchInput = it },
                    label = { Text("Branch (optional, defaults to repo default)") },
                    singleLine = true,
                    enabled = !busy,
                    colors = dsFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("github_dialog_branch_input")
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
                            "Imported ${importState.projectDir.name} (${importState.fileCount} files).",
                            color = Ds.Green,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    is GitHubImportState.Error -> {
                        Text(importState.message, color = Ds.Red, fontSize = 12.sp)
                    }
                    GitHubImportState.Idle -> Unit
                }
            }
        },
        confirmButton = {
            if (importState is GitHubImportState.Success) {
                Button(
                    onClick = {
                        val dir = importState.projectDir
                        onReset()
                        onDismiss()
                        onOpenProject(dir)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Ds.Green),
                    modifier = Modifier.testTag("github_dialog_open_button")
                ) {
                    Text("Open in Editor")
                }
            } else {
                Button(
                    onClick = { onImport(repoInput, branchInput.takeIf { it.isNotBlank() }) },
                    enabled = !busy && repoInput.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = Ds.Purple),
                    modifier = Modifier.testTag("github_dialog_import_button")
                ) {
                    Text(if (busy) "Importing..." else "Import")
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = { onReset(); onDismiss() },
                enabled = !busy
            ) {
                Text("Close", color = Ds.Muted)
            }
        }
    )
}
