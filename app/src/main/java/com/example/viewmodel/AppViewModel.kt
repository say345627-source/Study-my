package com.example.viewmodel

import android.app.Application
import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

private val Context.dataStore by preferencesDataStore(name = "user_prefs")

class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getDatabase(application).appDao()

    private val CURRENT_USER_ID_KEY = longPreferencesKey("current_user_id")

    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    private val _currentGrade = MutableStateFlow("9th") // "9th" or "baccalaureate"
    val currentGrade: StateFlow<String> = _currentGrade.asStateFlow()

    val subjects: Flow<List<SubjectEntity>> = _currentGrade.flatMapLatest { grade ->
        dao.getSubjectsByGrade(grade)
    }

    private val _userProgress = MutableStateFlow<List<ProgressEntity>>(emptyList())
    val userProgress: StateFlow<List<ProgressEntity>> = _userProgress.asStateFlow()

    val badges: Flow<List<BadgeEntity>> = dao.getAllBadges()

    init {
        viewModelScope.launch {
            getApplication<Application>().applicationContext.dataStore.data.collect { prefs ->
                val userId = prefs[CURRENT_USER_ID_KEY]
                if (userId != null) {
                    val user = dao.getUserById(userId)
                    if (user != null) {
                        _currentUser.value = user
                        _currentGrade.value = user.grade
                        loadProgress(user.id)
                    }
                }
            }
        }
    }

    private fun loadProgress(userId: Long) {
        viewModelScope.launch {
            dao.getProgressForUser(userId).collect { progressList ->
                _userProgress.value = progressList
            }
        }
    }

    suspend fun register(name: String, email: String, pass: String, grade: String): Result<UserEntity> {
        if (name.isBlank() || email.isBlank() || pass.isBlank()) {
            return Result.failure(Exception("الرجاء تعبئة جميع الحقول المطلوبة"))
        }
        val existing = dao.getUserByEmail(email)
        if (existing != null) {
            return Result.failure(Exception("البريد الإلكتروني مستخدم مسبقاً"))
        }
        val newUser = UserEntity(
            name = name,
            email = email,
            password = pass,
            grade = grade,
            role = if (email.contains("admin")) "teacher" else "student"
        )
        val id = dao.insertUser(newUser)
        val created = dao.getUserById(id)
        if (created != null) {
            _currentUser.value = created
            _currentGrade.value = grade
            saveSession(created.id)
            loadProgress(created.id)
            return Result.success(created)
        }
        return Result.failure(Exception("فشل إنشاء الحساب"))
    }

    suspend fun googleLogin(email: String, name: String, grade: String): Result<UserEntity> {
        val existing = dao.getUserByEmail(email)
        val isOwner = (email == "abdallhtaktok@gmail.com")
        val role = if (isOwner) "teacher" else "student"

        try {
            val dbId = getApplication<Application>().applicationContext.getString(com.example.R.string.firestore_database_id)
            val db = com.google.firebase.firestore.FirebaseFirestore.getInstance(dbId)
            val userMap = mapOf(
                "email" to email,
                "name" to name,
                "grade" to grade,
                "role" to role
            )
            db.collection("users").document(email).set(userMap).await()
        } catch (_: Exception) {}

        if (existing != null) {
            val updated = existing.copy(grade = grade, role = role)
            dao.updateUser(updated)
            _currentUser.value = updated
            _currentGrade.value = grade
            saveSession(updated.id)
            loadProgress(updated.id)
            return Result.success(updated)
        } else {
            val newUser = UserEntity(
                name = name,
                email = email,
                password = "google_auth_secure",
                grade = grade,
                role = role
            )
            val id = dao.insertUser(newUser)
            val created = dao.getUserById(id)
            if (created != null) {
                _currentUser.value = created
                _currentGrade.value = grade
                saveSession(created.id)
                loadProgress(created.id)
                return Result.success(created)
            }
        }
        return Result.failure(Exception("فشل تسجيل الدخول بواسطة جوجل"))
    }

    suspend fun login(email: String, pass: String): Result<UserEntity> {
        if (email.isBlank() || pass.isBlank()) {
            return Result.failure(Exception("الرجاء إدخال البريد وكلمة المرور"))
        }
        val user = dao.getUserByEmail(email)
        if (user == null || user.password != pass) {
            return Result.failure(Exception("البريد الإلكتروني أو كلمة المرور غير صحيحة"))
        }
        _currentUser.value = user
        _currentGrade.value = user.grade
        saveSession(user.id)
        loadProgress(user.id)
        return Result.success(user)
    }

    fun logout() {
        viewModelScope.launch {
            getApplication<Application>().applicationContext.dataStore.edit { prefs ->
                prefs.remove(CURRENT_USER_ID_KEY)
            }
            _currentUser.value = null
            _userProgress.value = emptyList()
        }
    }

    fun setGrade(grade: String) {
        _currentGrade.value = grade
        val user = _currentUser.value
        if (user != null) {
            viewModelScope.launch {
                val updated = user.copy(grade = grade)
                dao.updateUser(updated)
                _currentUser.value = updated
            }
        }
    }

    private suspend fun saveSession(userId: Long) {
        getApplication<Application>().applicationContext.dataStore.edit { prefs ->
            prefs[CURRENT_USER_ID_KEY] = userId
        }
    }

    fun toggleVideoCompletion(videoId: String, completed: Boolean) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val existing = dao.getProgressForVideo(user.id, videoId)
            if (existing != null) {
                dao.insertProgress(existing.copy(completed = completed, lastWatchedAt = System.currentTimeMillis()))
            } else {
                dao.insertProgress(ProgressEntity(userId = user.id, videoId = videoId, completed = completed, lastWatchedAt = System.currentTimeMillis()))
            }
            loadProgress(user.id)
        }
    }

    fun getVideosForSubject(subjectId: String): Flow<List<VideoEntity>> {
        return dao.getVideosBySubject(subjectId)
    }

    suspend fun addVideo(title: String, url: String, subjectId: String, grade: String): Result<Unit> {
        if (title.isBlank() || url.isBlank()) {
            return Result.failure(Exception("الرجاء إدخال عنوان الرابط واسم الفيديو"))
        }
        val youtubeId = extractYouTubeId(url) ?: "dQw4w9WgXcQ"
        val videoId = "vid_" + System.currentTimeMillis()
        val video = VideoEntity(
            id = videoId,
            title = title,
            youtubeUrl = url,
            youtubeId = youtubeId,
            subjectId = subjectId,
            grade = grade,
            duration = "",
            orderIndex = 99
        )
        dao.insertVideo(video)
        return Result.success(Unit)
    }

    suspend fun deleteVideo(video: VideoEntity) {
        dao.deleteVideo(video)
    }

    private fun extractYouTubeId(url: String): String? {
        val patterns = listOf(
            "(?<=watch\\?v=|/videos/|embed\\/|shorts\\/|youtu\\.be\\/|\\/v\\/|\\/e\\/)[^#\\&\\?\\n]*",
            "v=([a-zA-Z0-9_-]{11})",
            "youtu\\.be/([a-zA-Z0-9_-]{11})"
        )
        for (p in patterns) {
            val matcher = java.util.regex.Pattern.compile(p).matcher(url)
            if (matcher.find()) {
                val group = try {
                    if (matcher.groupCount() >= 1) matcher.group(1) else matcher.group()
                } catch (_: Exception) {
                    matcher.group()
                }
                if (!group.isNullOrBlank() && group.length >= 10) return group.take(11)
            }
        }
        return if (url.length >= 11) url.takeLast(11) else null
    }
}
