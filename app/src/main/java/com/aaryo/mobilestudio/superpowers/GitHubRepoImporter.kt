package com.aaryo.mobilestudio.superpowers

import android.content.Context
import com.aaryo.mobilestudio.data.ProjectWorkspace
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit

class GitHubRepoImporter(
    private val context: Context,
    private val workspace: ProjectWorkspace
) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    fun parseRepoInput(raw: String, explicitBranch: String? = null): GitHubRepoRef? {
        val trimmed = raw.trim().removeSuffix("/")
        if (trimmed.isEmpty()) return null

        val branchOverride = explicitBranch?.trim()?.takeIf { it.isNotEmpty() }

        val urlRegex = Regex("""^https?://github\.com/([^/]+)/([^/]+?)(?:\.git)?(?:/tree/([^/]+))?(?:/.*)?$""", RegexOption.IGNORE_CASE)
        urlRegex.find(trimmed)?.let { m ->
            val owner = m.groupValues[1].trim()
            val repo = m.groupValues[2].removeSuffix(".git").trim()
            val urlBranch = m.groupValues[3].trim().takeIf { it.isNotEmpty() }
            if (owner.isNotEmpty() && repo.isNotEmpty()) {
                return GitHubRepoRef(owner, repo, branchOverride ?: urlBranch)
            }
        }

        val slugRegex = Regex("""^([A-Za-z0-9_.-]+)/([A-Za-z0-9_.-]+?)(?:\.git)?$""")
        slugRegex.find(trimmed)?.let { m ->
            return GitHubRepoRef(m.groupValues[1], m.groupValues[2], branchOverride)
        }
        return null
    }

    suspend fun fetchRepoMetadata(ref: GitHubRepoRef): GitHubRepoMetadata = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url("https://api.github.com/repos/${ref.owner}/${ref.repo}")
            .header("Accept", "application/vnd.github+json")
            .header("User-Agent", "MobileStudioX-Android")
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IOException("GitHub API error (${response.code}) for ${ref.slug}")
            }
            val body = response.body?.string().orEmpty()
            val json = JSONObject(body)
            GitHubRepoMetadata(
                owner = ref.owner,
                repo = ref.repo,
                defaultBranch = json.optString("default_branch", "main").ifBlank { "main" },
                description = json.optString("description", "").takeIf { it != "null" }.orEmpty(),
                stars = json.optInt("stargazers_count", 0),
                language = json.optString("language", "").takeIf { it != "null" }.orEmpty()
            )
        }
    }

    suspend fun importRepository(
        rawInput: String,
        explicitBranch: String? = null,
        onProgress: (String, Float?) -> Unit
    ): Pair<File, Int> = withContext(Dispatchers.IO) {
        val ref = parseRepoInput(rawInput, explicitBranch)
            ?: throw IllegalArgumentException("Enter a GitHub repo like 'obra/superpowers' or 'https://github.com/owner/repo'.")

        onProgress("Querying GitHub metadata for ${ref.slug}...", null)
        val branch = ref.branch ?: runCatching { fetchRepoMetadata(ref).defaultBranch }.getOrDefault("main")

        val tempZip = File(context.cacheDir, "gh-${ref.owner}-${ref.repo}-${System.nanoTime()}.zip")
        try {
            val archiveUrls = listOf(
                "https://api.github.com/repos/${ref.owner}/${ref.repo}/zipball/$branch",
                "https://github.com/${ref.owner}/${ref.repo}/archive/refs/heads/$branch.zip"
            )
            var downloaded = false
            var lastError: Exception? = null

            for (url in archiveUrls) {
                try {
                    onProgress("Downloading ${ref.slug} ($branch)...", 0f)
                    downloadArchive(url, tempZip) { bytes, total ->
                        val frac = if (total > 0L) (bytes.toFloat() / total).coerceIn(0f, 1f) else null
                        val kb = bytes / 1024
                        onProgress("Downloading ${ref.slug} (${kb} KB)...", frac)
                    }
                    downloaded = true
                    break
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    lastError = e
                }
            }

            if (!downloaded) {
                throw lastError ?: IOException("Failed to download archive for ${ref.slug}")
            }

            onProgress("Extracting ${ref.repo} into workspace...", 1f)
            val projectDir = workspace.importZipFile(tempZip, ref.repo)
            val fileCount = projectDir.walkTopDown().count { it.isFile }
            projectDir to fileCount
        } finally {
            tempZip.delete()
        }
    }

    /**
     * Fetches live SKILL.md definitions from github.com/obra/superpowers/tree/main/skills
     * and caches them under filesDir/superpowers-skills/<skill>/SKILL.md.
     */
    suspend fun syncSuperpowersSkills(
        owner: String = "obra",
        repo: String = "superpowers",
        branch: String = "main"
    ): Map<String, String> = withContext(Dispatchers.IO) {
        val listReq = Request.Builder()
            .url("https://api.github.com/repos/$owner/$repo/contents/skills?ref=$branch")
            .header("Accept", "application/vnd.github+json")
            .header("User-Agent", "MobileStudioX-Android")
            .build()

        val skillDirs = client.newCall(listReq).execute().use { response ->
            if (!response.isSuccessful) {
                throw IOException("Failed to list $owner/$repo skills (${response.code})")
            }
            val arr = JSONArray(response.body?.string().orEmpty())
            (0 until arr.length()).mapNotNull { i ->
                val obj = arr.getJSONObject(i)
                if (obj.optString("type") == "dir") obj.optString("name") else null
            }
        }

        val cacheRoot = File(context.filesDir, "superpowers-skills").apply { mkdirs() }
        val result = mutableMapOf<String, String>()

        for (skillName in skillDirs) {
            val rawUrl = "https://raw.githubusercontent.com/$owner/$repo/$branch/skills/$skillName/SKILL.md"
            val req = Request.Builder()
                .url(rawUrl)
                .header("User-Agent", "MobileStudioX-Android")
                .build()
            runCatching {
                client.newCall(req).execute().use { resp ->
                    if (resp.isSuccessful) {
                        val content = resp.body?.string().orEmpty()
                        if (content.isNotBlank()) {
                            val dir = File(cacheRoot, skillName).apply { mkdirs() }
                            File(dir, "SKILL.md").writeText(content)
                            result[skillName] = content
                        }
                    }
                }
            }
        }
        result
    }

    private fun downloadArchive(
        url: String,
        dest: File,
        onBytes: (Long, Long) -> Unit
    ) {
        val request = Request.Builder()
            .url(url)
            .header("Accept", "application/vnd.github+json")
            .header("User-Agent", "MobileStudioX-Android")
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IOException("HTTP ${response.code} downloading repository archive")
            }
            val body = response.body ?: throw IOException("Empty response body")
            val total = body.contentLength()
            body.byteStream().use { input ->
                dest.outputStream().buffered().use { output ->
                    val buffer = ByteArray(32 * 1024)
                    var downloaded = 0L
                    while (true) {
                        val read = input.read(buffer)
                        if (read < 0) break
                        output.write(buffer, 0, read)
                        downloaded += read
                        onBytes(downloaded, total)
                    }
                }
            }
        }
    }
}
