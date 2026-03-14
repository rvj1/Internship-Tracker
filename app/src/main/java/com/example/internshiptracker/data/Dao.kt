package com.example.internshiptracker.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface InternshipDao {

    @Insert
    suspend fun insertUser(user: UserEntity): Long

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun getUserByUsername(username: String): UserEntity?

    @Insert
    suspend fun insertCompany(company: CompanyEntity): Long

    @Insert
    suspend fun insertApplication(application: ApplicationEntity): Long

    @Insert
    suspend fun insertStatusHistory(statusHistory: StatusHistoryEntity)

    @Update
    suspend fun updateApplication(application: ApplicationEntity)

    @Query("UPDATE applications SET status = :newStatus WHERE applicationId = :applicationId")
    suspend fun updateApplicationStatus(applicationId: Long, newStatus: String)

    @Delete
    suspend fun deleteApplication(application: ApplicationEntity)

    @Transaction
    @Query("SELECT * FROM companies INNER JOIN applications ON companies.companyId = applications.companyId")
    fun getAllApplicationsWithCompany(): Flow<List<ApplicationWithCompany>>

    @Transaction
    @Query("SELECT * FROM companies INNER JOIN applications ON companies.companyId = applications.companyId WHERE applications.applicationId = :applicationId")
    fun getApplicationWithCompanyById(applicationId: Long): Flow<ApplicationWithCompany>

    @Query("SELECT * FROM status_history WHERE applicationId = :applicationId ORDER BY dateUpdated DESC")
    fun getStatusHistoryForApplication(applicationId: Long): Flow<List<StatusHistoryEntity>>

    @Query("SELECT COUNT(*) FROM applications")
    fun getTotalApplicationsCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM applications WHERE status = 'Interview'")
    fun getInterviewsCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM applications WHERE status = 'Rejected'")
    fun getRejectionsCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM applications WHERE status = 'Selected'")
    fun getSelectionsCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM applications WHERE appliedDate >= :startOfMonth")
    fun getApplicationsThisMonthCount(startOfMonth: Long): Flow<Int>

    @Query("SELECT * FROM applications WHERE followUpDate IS NOT NULL AND followUpDate >= :currentTime ORDER BY followUpDate ASC")
    fun getUpcomingFollowUps(currentTime: Long): Flow<List<ApplicationEntity>>
}

data class ApplicationWithCompany(
    @Embedded val company: CompanyEntity,
    @Relation(
        parentColumn = "companyId",
        entityColumn = "companyId"
    )
    val application: ApplicationEntity
)
