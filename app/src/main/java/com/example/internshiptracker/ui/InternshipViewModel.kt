package com.example.internshiptracker.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.internshiptracker.data.ApplicationEntity
import com.example.internshiptracker.data.ApplicationWithCompany
import com.example.internshiptracker.data.CompanyEntity
import com.example.internshiptracker.data.InternshipRepository
import com.example.internshiptracker.data.StatusHistoryEntity
import com.example.internshiptracker.data.UserEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class InternshipViewModel(private val repository: InternshipRepository) : ViewModel() {

    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser = _currentUser.asStateFlow()

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState = _authState.asStateFlow()

    private val _isDarkTheme = MutableStateFlow(false)
    val isDarkTheme = _isDarkTheme.asStateFlow()

    fun toggleTheme() {
        _isDarkTheme.value = !_isDarkTheme.value
    }

    fun signUp(username: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val existingUser = repository.signIn(username)
            if (existingUser != null) {
                _authState.value = AuthState.Error("Username already exists")
            } else {
                repository.signUp(UserEntity(username = username, password = password))
                _authState.value = AuthState.Success("Account created successfully")
            }
        }
    }

    fun signIn(username: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val user = repository.signIn(username)
            if (user != null && user.password == password) {
                _currentUser.value = user
                _authState.value = AuthState.Authenticated
            } else {
                _authState.value = AuthState.Error("Invalid username or password")
            }
        }
    }

    fun signOut() {
        _currentUser.value = null
        _authState.value = AuthState.Idle
    }

    fun clearAuthState() {
        _authState.value = AuthState.Idle
    }

    val allApplications: StateFlow<List<ApplicationWithCompany>> =
        repository.allApplications.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalApplicationsCount: StateFlow<Int> =
        repository.totalApplicationsCount.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val interviewsCount: StateFlow<Int> =
        repository.interviewsCount.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val rejectionsCount: StateFlow<Int> =
        repository.rejectionsCount.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val selectionsCount: StateFlow<Int> =
        repository.selectionsCount.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val applicationsThisMonthCount: StateFlow<Int> =
        repository.getApplicationsThisMonthCount().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    fun getApplicationById(id: Long): Flow<ApplicationWithCompany> = repository.getApplicationById(id)

    fun getStatusHistory(applicationId: Long): Flow<List<StatusHistoryEntity>> = repository.getStatusHistory(applicationId)

    fun addApplication(
        companyName: String,
        role: String,
        location: String,
        website: String,
        appliedDate: Long,
        status: String,
        followUpDate: Long?
    ) {
        viewModelScope.launch {
            val company = CompanyEntity(companyName = companyName, role = role, location = location, website = website)
            val application = ApplicationEntity(companyId = 0, appliedDate = appliedDate, status = status, followUpDate = followUpDate)
            repository.addApplication(company, application)
        }
    }

    fun updateStatus(applicationId: Long, newStatus: String) {
        viewModelScope.launch {
            repository.updateApplicationStatus(applicationId, newStatus)
        }
    }

    fun deleteApplication(application: ApplicationEntity) {
        viewModelScope.launch {
            repository.deleteApplication(application)
        }
    }
}

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Success(val message: String) : AuthState()
    data class Error(val message: String) : AuthState()
    object Authenticated : AuthState()
}

class InternshipViewModelFactory(private val repository: InternshipRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(InternshipViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return InternshipViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
