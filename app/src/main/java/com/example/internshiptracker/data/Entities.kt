package com.example.internshiptracker.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val userId: Long = 0,
    val username: String,
    val password: String
)

@Entity(tableName = "companies")
data class CompanyEntity(
    @PrimaryKey(autoGenerate = true) val companyId: Long = 0,
    val companyName: String,
    val role: String,
    val location: String,
    val website: String
)

@Entity(
    tableName = "applications",
    foreignKeys = [
        ForeignKey(
            entity = CompanyEntity::class,
            parentColumns = ["companyId"],
            childColumns = ["companyId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class ApplicationEntity(
    @PrimaryKey(autoGenerate = true) val applicationId: Long = 0,
    val companyId: Long,
    val appliedDate: Long, // Timestamp
    val status: String, // Applied, Interview, Rejected, Selected
    val followUpDate: Long? = null // Timestamp
)

@Entity(
    tableName = "status_history",
    foreignKeys = [
        ForeignKey(
            entity = ApplicationEntity::class,
            parentColumns = ["applicationId"],
            childColumns = ["applicationId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class StatusHistoryEntity(
    @PrimaryKey(autoGenerate = true) val historyId: Long = 0,
    val applicationId: Long,
    val status: String,
    val dateUpdated: Long // Timestamp
)
