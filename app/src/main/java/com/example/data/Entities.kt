package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val email: String,
    val password: String,
    val grade: String, // "9th" or "baccalaureate"
    val avatarUrl: String = "",
    val role: String = "student" // "student" or "teacher"
)

@Entity(tableName = "subjects")
data class SubjectEntity(
    @PrimaryKey val id: String,
    val name: String,
    val grade: String, // "9th" or "baccalaureate"
    val iconName: String,
    val colorHex: String,
    val description: String
)

@Entity(tableName = "videos")
data class VideoEntity(
    @PrimaryKey val id: String,
    val title: String,
    val youtubeUrl: String,
    val youtubeId: String,
    val subjectId: String,
    val grade: String, // "9th" or "baccalaureate"
    val duration: String = "15 دقيقة",
    val orderIndex: Int = 0
)

@Entity(tableName = "progress")
data class ProgressEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val videoId: String,
    val completed: Boolean,
    val lastWatchedAt: Long
)

@Entity(tableName = "badges")
data class BadgeEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val conditionType: String, // "first_lesson", "lessons_count", "subject_complete", "streak"
    val conditionValue: Int,
    val iconName: String
)
