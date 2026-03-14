package com.example.internshiptracker.data

import kotlinx.coroutines.flow.Flow
import java.util.Calendar

class InternshipRepository(private val internshipDao: InternshipDao) {

    // User authentication methods
    suspend fun signUp(user: UserEntity): Long {
        return internshipDao.insertUser(user)
    }

    suspend fun signIn(username: String): UserEntity? {
        return internshipDao.getUserByUsername(username)
    }

    val allApplications: Flow<List<ApplicationWithCompany>> = internshipDao.getAllApplicationsWithCompany()
    val totalApplicationsCount: Flow<Int> = internshipDao.getTotalApplicationsCount()
    val interviewsCount: Flow<Int> = internshipDao.getInterviewsCount()
    val rejectionsCount: Flow<Int> = internshipDao.getRejectionsCount()
    val selectionsCount: Flow<Int> = internshipDao.getSelectionsCount()

    fun getApplicationById(id: Long): Flow<ApplicationWithCompany> = internshipDao.getApplicationWithCompanyById(id)

    fun getStatusHistory(applicationId: Long): Flow<List<StatusHistoryEntity>> = internshipDao.getStatusHistoryForApplication(applicationId)

    fun getApplicationsThisMonthCount(): Flow<Int> {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return internshipDao.getApplicationsThisMonthCount(calendar.timeInMillis)
    }

    fun getUpcomingFollowUps(): Flow<List<ApplicationEntity>> {
        return internshipDao.getUpcomingFollowUps(System.currentTimeMillis())
    }

    suspend fun addApplication(company: CompanyEntity, application: ApplicationEntity) {
        val companyId = internshipDao.insertCompany(company)
        val appId = internshipDao.insertApplication(application.copy(companyId = companyId))
        internshipDao.insertStatusHistory(
            StatusHistoryEntity(
                applicationId = appId,
                status = application.status,
                dateUpdated = application.appliedDate
            )
        )
    }

    suspend fun updateApplicationStatus(applicationId: Long, newStatus: String) {
        internshipDao.updateApplicationStatus(applicationId, newStatus)
        internshipDao.insertStatusHistory(
            StatusHistoryEntity(
                applicationId = applicationId,
                status = newStatus,
                dateUpdated = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteApplication(application: ApplicationEntity) {
        internshipDao.deleteApplication(application)
    }
}
