package com.steadyinthestorm.app.data

import android.content.Context
import android.util.Base64
import com.steadyinthestorm.app.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.io.InputStream
import java.net.ConnectException
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URI
import java.net.URL
import java.net.URLEncoder
import java.net.UnknownHostException
import javax.net.ssl.SSLException

enum class BackupHost(
    val label: String,
    val defaultApiBase: String,
    val repoHint: String,
    val tokenHint: String
) {
    GITHUB(
        label = "GitHub",
        defaultApiBase = "https://api.github.com",
        repoHint = "owner/repo",
        tokenHint = "Fine-grained or classic PAT with repo contents read/write"
    ),
    GITLAB(
        label = "GitLab",
        defaultApiBase = "https://gitlab.com/api/v4",
        repoHint = "group/project or owner/repo",
        tokenHint = "Personal Access Token with api or read/write_repository scope"
    )
}

data class BackupRemote(
    val id: String,
    val host: BackupHost,
    val name: String,
    val repo: String,
    val branch: String = "",
    val path: String = "steady-backup/backup.json",
    val token: String = "",
    val apiBase: String = "",
    val lastBackupAt: Long = 0L
)

class BackupRemoteStore(context: Context) {
    private val prefs = context.getSharedPreferences("steady_backup", Context.MODE_PRIVATE)

    var includeApiKeys: Boolean
        get() = prefs.getBoolean("include_api_keys", false)
        set(value) = prefs.edit().putBoolean("include_api_keys", value).apply()

    fun remotes(): List<BackupRemote> {
        val raw = prefs.getString("remotes", null) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val host = runCatching {
                        BackupHost.valueOf(obj.optString("host", BackupHost.GITHUB.name))
                    }.getOrDefault(BackupHost.GITHUB)
                    val repo = obj.optString("repo").trim()
                    if (repo.isBlank()) continue
                    add(
                        BackupRemote(
                            id = obj.optString("id").ifBlank { "remote-$i" },
                            host = host,
                            name = obj.optString("name").ifBlank { repo },
                            repo = repo,
                            branch = obj.optString("branch"),
                            path = obj.optString("path").ifBlank { "steady-backup/backup.json" },
                            token = obj.optString("token"),
                            apiBase = obj.optString("apiBase"),
                            lastBackupAt = obj.optLong("lastBackupAt")
                        )
                    )
                }
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveRemote(remote: BackupRemote) {
        val current = remotes().filterNot { it.id == remote.id } + remote
        saveAll(current)
    }

    fun deleteRemote(id: String) {
        saveAll(remotes().filterNot { it.id == id })
    }

    fun touchBackup(id: String, timestamp: Long = System.currentTimeMillis()) {
        val updated = remotes().map { if (it.id == id) it.copy(lastBackupAt = timestamp) else it }
        saveAll(updated)
    }

    private fun saveAll(remotes: List<BackupRemote>) {
        val array = JSONArray()
        remotes.forEach { remote ->
            array.put(
                JSONObject()
                    .put("id", remote.id)
                    .put("host", remote.host.name)
                    .put("name", remote.name)
                    .put("repo", remote.repo)
                    .put("branch", remote.branch)
                    .put("path", remote.path)
                    .put("token", remote.token)
                    .put("apiBase", remote.apiBase)
                    .put("lastBackupAt", remote.lastBackupAt)
            )
        }
        prefs.edit().putString("remotes", array.toString()).apply()
    }
}

class BackupRemoteException(message: String) : Exception(message)

class BackupRemoteClient {

    suspend fun test(remote: BackupRemote): String = withContext(Dispatchers.IO) {
        when (remote.host) {
            BackupHost.GITHUB -> {
                val repo = normalizeRepo(remote)
                val meta = githubRepo(remote, repo)
                val branch = remote.branch.ifBlank { meta.second }
                "Connected to GitHub ${meta.first} (${branch})."
            }
            BackupHost.GITLAB -> {
                val repo = normalizeRepo(remote)
                val meta = gitlabProject(remote, repo)
                val branch = remote.branch.ifBlank { meta.second }
                "Connected to GitLab ${meta.first} (${branch})."
            }
        }
    }

    suspend fun upload(remote: BackupRemote, content: String, commitMessage: String): String =
        withContext(Dispatchers.IO) {
            validateRemote(remote)
            when (remote.host) {
                BackupHost.GITHUB -> uploadGitHub(remote, content, commitMessage)
                BackupHost.GITLAB -> uploadGitLab(remote, content, commitMessage)
            }
        }

    suspend fun download(remote: BackupRemote): String = withContext(Dispatchers.IO) {
        validateRemote(remote)
        when (remote.host) {
            BackupHost.GITHUB -> downloadGitHub(remote)
            BackupHost.GITLAB -> downloadGitLab(remote)
        }
    }

    private fun validateRemote(remote: BackupRemote) {
        if (remote.token.isBlank()) throw BackupRemoteException("Add a personal access token first.")
        if (remote.repo.isBlank()) throw BackupRemoteException("Add a repository, for example owner/repo.")
        val path = remote.path.trim().trimStart('/')
        if (path.isBlank()) throw BackupRemoteException("Add a file path, for example steady-backup/backup.json.")
        val apiBase = remote.apiBase.trim()
        if (apiBase.isNotBlank() && !apiBase.startsWith("http://") && !apiBase.startsWith("https://")) {
            throw BackupRemoteException("The API base URL must start with https:// or http://.")
        }
    }

    private fun normalizeRepo(remote: BackupRemote): String {
        var repo = remote.repo.trim().removeSuffix(".git").trimEnd('/')
        if (repo.startsWith("http://") || repo.startsWith("https://")) {
            val uri = runCatching { URI(repo) }.getOrNull()
            val path = uri?.path?.trim('/').orEmpty()
            if (path.isNotBlank()) repo = path
        }
        if (repo.startsWith("git@")) {
            val afterColon = repo.substringAfter(':', "")
            if (afterColon.isNotBlank()) repo = afterColon
        }
        return repo.trim('/')
    }

    private fun remotePath(remote: BackupRemote): String = remote.path.trim().trimStart('/').ifBlank { "steady-backup/backup.json" }

    private fun githubApiBase(remote: BackupRemote): String =
        remote.apiBase.trim().ifBlank { BackupHost.GITHUB.defaultApiBase }.trimEnd('/')

    private fun gitlabApiBase(remote: BackupRemote): String =
        remote.apiBase.trim().ifBlank { BackupHost.GITLAB.defaultApiBase }.trimEnd('/')

    private fun encodePath(path: String): String =
        path.split('/').joinToString("/") { URLEncoder.encode(it, "UTF-8").replace("+", "%20") }

    private fun encodeComponent(value: String): String =
        URLEncoder.encode(value, "UTF-8").replace("+", "%20")

    private fun githubHeaders(remote: BackupRemote, raw: Boolean = false): MutableMap<String, String> = mutableMapOf(
        "Authorization" to "Bearer ${remote.token.trim()}",
        "Accept" to if (raw) "application/vnd.github.raw" else "application/vnd.github+json",
        "X-GitHub-Api-Version" to "2022-11-28",
        "User-Agent" to "SteadyInTheStorm/${BuildConfig.VERSION_NAME} (Android)",
        "Content-Type" to "application/json"
    )

    private fun gitlabHeaders(remote: BackupRemote): MutableMap<String, String> = mutableMapOf(
        "PRIVATE-TOKEN" to remote.token.trim(),
        "Accept" to "application/json",
        "User-Agent" to "SteadyInTheStorm/${BuildConfig.VERSION_NAME} (Android)",
        "Content-Type" to "application/json"
    )

    private fun githubRepo(remote: BackupRemote, repo: String): Pair<String, String> {
        val response = request(
            url = "${githubApiBase(remote)}/repos/$repo",
            method = "GET",
            headers = githubHeaders(remote)
        )
        if (response.code == 404) {
            throw BackupRemoteException("GitHub repository \"$repo\" was not found, or this token cannot see it. Check the repository name and token permissions.")
        }
        if (response.code == 401) {
            throw BackupRemoteException("GitHub rejected the token (401). Check that the PAT is valid and not expired.")
        }
        if (response.code !in 200..299) throw BackupRemoteException(githubError(response))
        val root = parseJson(response.body)
        val fullName = root.optString("full_name", repo)
        val defaultBranch = root.optString("default_branch").ifBlank { "main" }
        return fullName to defaultBranch
    }

    private fun uploadGitHub(remote: BackupRemote, content: String, commitMessage: String): String {
        val repo = normalizeRepo(remote)
        val meta = githubRepo(remote, repo)
        val branch = remote.branch.trim().ifBlank { meta.second }
        val path = remotePath(remote)
        val encodedPath = encodePath(path)
        val base = githubApiBase(remote)
        val contentsUrl = "$base/repos/$repo/contents/$encodedPath"
        val headers = githubHeaders(remote)

        val existing = request("$contentsUrl?ref=${encodeComponent(branch)}", "GET", headers)
        var sha: String? = null
        if (existing.code == 200) {
            sha = parseJson(existing.body).optString("sha").ifBlank { null }
        } else if (existing.code != 404) {
            if (existing.code == 401) throw BackupRemoteException("GitHub rejected the token (401).")
            if (existing.code == 403) throw BackupRemoteException("This token does not have permission to read or write repository contents (403).")
            throw BackupRemoteException(githubError(existing))
        }

        val payload = JSONObject()
            .put("message", commitMessage)
            .put("content", Base64.encodeToString(content.toByteArray(Charsets.UTF_8), Base64.NO_WRAP))
            .put("branch", branch)
        if (sha != null) payload.put("sha", sha)

        var put = request(contentsUrl, "PUT", headers, payload.toString())
        // GitHub rejects the branch name when the repository has no commits yet.
        // Retry without branch/sha once so the first upload can create the default branch.
        if (put.code in listOf(404, 409) && remote.branch.isBlank() && sha == null) {
            val initialPayload = JSONObject()
                .put("message", commitMessage)
                .put("content", Base64.encodeToString(content.toByteArray(Charsets.UTF_8), Base64.NO_WRAP))
            val retry = request(contentsUrl, "PUT", headers, initialPayload.toString())
            if (retry.code in 200..299) {
                put = retry
            }
        }
        if (put.code !in 200..299) {
            if (put.code == 401) throw BackupRemoteException("GitHub rejected the token (401).")
            if (put.code == 403) throw BackupRemoteException("This token cannot write to the repository (403). It needs contents read/write permission.")
            if (put.code == 404) throw BackupRemoteException("Branch \"$branch\" or repository \"$repo\" was not found. Check the branch name.")
            if (put.code == 409) throw BackupRemoteException("The repository is empty or the branch \"$branch\" does not exist yet. Create a first commit or leave branch blank.")
            throw BackupRemoteException(githubError(put))
        }
        val response = parseJson(put.body)
        val commitUrl = response.optJSONObject("commit")?.optString("html_url").orEmpty()
        return buildString {
            append("Uploaded to github.com/").append(repo).append(" · ").append(path).append(" (").append(branch).append(")")
            if (commitUrl.isNotBlank()) append("\n").append(commitUrl)
        }
    }

    private fun downloadGitHub(remote: BackupRemote): String {
        val repo = normalizeRepo(remote)
        val meta = githubRepo(remote, repo)
        val branch = remote.branch.trim().ifBlank { meta.second }
        val path = remotePath(remote)
        val encodedPath = encodePath(path)
        val url = "${githubApiBase(remote)}/repos/$repo/contents/$encodedPath?ref=${encodeComponent(branch)}"
        val response = request(url, "GET", githubHeaders(remote, raw = true))
        if (response.code == 404) {
            throw BackupRemoteException("No backup file found at \"$path\" on branch \"$branch\" in $repo.")
        }
        if (response.code == 401) throw BackupRemoteException("GitHub rejected the token (401).")
        if (response.code == 403) throw BackupRemoteException("This token cannot read repository contents (403).")
        if (response.code !in 200..299) throw BackupRemoteException(githubError(response))
        return response.body
    }

    private fun gitlabProject(remote: BackupRemote, repo: String): Pair<String, String> {
        val project = encodeComponent(repo)
        val response = request(
            url = "${gitlabApiBase(remote)}/projects/$project",
            method = "GET",
            headers = gitlabHeaders(remote)
        )
        if (response.code == 404) {
            throw BackupRemoteException("GitLab project \"$repo\" was not found, or this token cannot access it. Check the project path and token scopes.")
        }
        if (response.code == 401) {
            throw BackupRemoteException("GitLab rejected the token (401). Check that the PAT is valid and not expired.")
        }
        if (response.code !in 200..299) throw BackupRemoteException(gitlabError(response))
        val root = parseJson(response.body)
        val name = root.optString("path_with_namespace", repo)
        val defaultBranch = root.optString("default_branch").ifBlank { "main" }
        return name to defaultBranch
    }

    private fun uploadGitLab(remote: BackupRemote, content: String, commitMessage: String): String {
        val repo = normalizeRepo(remote)
        val meta = gitlabProject(remote, repo)
        val branch = remote.branch.trim().ifBlank { meta.second }
        val path = remotePath(remote)
        val project = encodeComponent(repo)
        val encodedPath = encodeComponent(path)
        val base = gitlabApiBase(remote)
        val fileUrl = "$base/projects/$project/repository/files/$encodedPath"

        val existing = request("$fileUrl?ref=${encodeComponent(branch)}", "GET", gitlabHeaders(remote))
        val exists = existing.code == 200
        if (existing.code != 200 && existing.code != 404) {
            if (existing.code == 401) throw BackupRemoteException("GitLab rejected the token (401).")
            if (existing.code == 403) throw BackupRemoteException("This token cannot read repository files (403).")
            throw BackupRemoteException(gitlabError(existing))
        }
        val lastCommitId = if (exists) parseJson(existing.body).optString("last_commit_id").ifBlank { null } else null

        val payload = JSONObject()
            .put("branch", branch)
            .put("content", content)
            .put("commit_message", commitMessage)
        if (lastCommitId != null) payload.put("last_commit_id", lastCommitId)

        val response = request(
            url = if (exists) fileUrl else fileUrl,
            method = if (exists) "PUT" else "POST",
            headers = gitlabHeaders(remote),
            body = payload.toString()
        )
        if (response.code !in 200..299) {
            if (response.code == 401) throw BackupRemoteException("GitLab rejected the token (401).")
            if (response.code == 403) throw BackupRemoteException("This token cannot write to the project (403). It needs api scope or write_repository.")
            if (response.code == 400 && response.body.contains("branch", ignoreCase = true)) {
                throw BackupRemoteException("Branch \"$branch\" was not found in GitLab project $repo.")
            }
            throw BackupRemoteException(gitlabError(response))
        }
        return "Uploaded to gitlab.com/$repo · $path ($branch)"
    }

    private fun downloadGitLab(remote: BackupRemote): String {
        val repo = normalizeRepo(remote)
        val meta = gitlabProject(remote, repo)
        val branch = remote.branch.trim().ifBlank { meta.second }
        val path = remotePath(remote)
        val project = encodeComponent(repo)
        val encodedPath = encodeComponent(path)
        val url = "${gitlabApiBase(remote)}/projects/$project/repository/files/$encodedPath/raw?ref=${encodeComponent(branch)}"
        val response = request(url, "GET", gitlabHeaders(remote))
        if (response.code == 404) {
            throw BackupRemoteException("No backup file found at \"$path\" on branch \"$branch\" in $repo.")
        }
        if (response.code == 401) throw BackupRemoteException("GitLab rejected the token (401).")
        if (response.code == 403) throw BackupRemoteException("This token cannot read repository files (403).")
        if (response.code !in 200..299) throw BackupRemoteException(gitlabError(response))
        return response.body
    }

    private fun parseJson(body: String): JSONObject = try {
        JSONObject(body)
    } catch (e: Exception) {
        JSONObject()
    }

    private fun githubError(response: HttpResponse): String {
        val root = parseJson(response.body)
        val message = root.optString("message").ifBlank { response.body.trim().take(240) }
        val hint = when (response.code) {
            401 -> "Check the token."
            403 -> "Check token permissions or rate limit."
            404 -> "Check the repository name and branch."
            else -> ""
        }
        return buildString {
            append("GitHub HTTP ").append(response.code)
            if (message.isNotBlank()) append(": ").append(message)
            if (hint.isNotBlank()) append(" (").append(hint).append(")")
        }
    }

    private fun gitlabError(response: HttpResponse): String {
        val root = parseJson(response.body)
        val rawMessage = root.opt("message")
        val message = when (rawMessage) {
            is String -> rawMessage
            is JSONObject -> rawMessage.toString()
            else -> response.body.trim().take(240)
        }
        val hint = when (response.code) {
            401 -> "Check the token."
            403 -> "Check token scopes."
            404 -> "Check the project path and branch."
            else -> ""
        }
        return buildString {
            append("GitLab HTTP ").append(response.code)
            if (message.isNotBlank()) append(": ").append(message)
            if (hint.isNotBlank()) append(" (").append(hint).append(")")
        }
    }

    private data class HttpResponse(val code: Int, val body: String)

    private fun request(
        url: String,
        method: String,
        headers: Map<String, String>,
        body: String? = null,
        readTimeoutMs: Int = 60_000
    ): HttpResponse {
        val connection = try {
            URL(url).openConnection() as HttpURLConnection
        } catch (e: Exception) {
            throw BackupRemoteException("The URL is not valid. Check the repository and API base URL.")
        }
        try {
            connection.requestMethod = method
            connection.connectTimeout = 20_000
            connection.readTimeout = readTimeoutMs
            connection.instanceFollowRedirects = true
            headers.forEach { (key, value) -> connection.setRequestProperty(key, value) }
            if (body != null) {
                connection.doOutput = true
                connection.outputStream.use { output ->
                    output.write(body.toByteArray(Charsets.UTF_8))
                }
            }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val text = readStream(stream)
            return HttpResponse(code, text)
        } catch (e: BackupRemoteException) {
            throw e
        } catch (e: SocketTimeoutException) {
            throw BackupRemoteException("The server did not answer in time. Check your connection and try again.")
        } catch (e: UnknownHostException) {
            throw BackupRemoteException("Could not find the server. Check the API URL and your internet connection.")
        } catch (e: ConnectException) {
            throw BackupRemoteException("Could not connect to the server. Check your internet connection.")
        } catch (e: SSLException) {
            throw BackupRemoteException("The secure connection failed. Check the server URL and certificate.")
        } catch (e: IOException) {
            throw BackupRemoteException("Network error: ${e.message ?: "the connection failed"}")
        } finally {
            connection.disconnect()
        }
    }

    private fun readStream(stream: InputStream?): String {
        if (stream == null) return ""
        return stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
    }
}
