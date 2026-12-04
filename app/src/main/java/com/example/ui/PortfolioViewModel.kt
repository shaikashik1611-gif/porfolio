package com.example.ui

import android.app.Application
import android.net.Uri
import android.util.Patterns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.PortfolioData
import com.example.data.ResumePdfGenerator
import com.example.data.ThemePreferences
import com.example.model.PortfolioContent
import com.example.model.ProjectItem
import com.example.model.SkillCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface ResumeDownloadState {
    data object Idle : ResumeDownloadState
    data object Generating : ResumeDownloadState
    data class Ready(
        val fileUri: Uri,
        val savedToDownloads: Boolean,
        val fileName: String
    ) : ResumeDownloadState
    data class Error(val message: String) : ResumeDownloadState
}

data class ContactFormState(
    val name: String = "",
    val email: String = "",
    val subject: String = "",
    val message: String = "",
    val nameError: Boolean = false,
    val emailError: Boolean = false,
    val messageError: Boolean = false,
    val isSubmitted: Boolean = false,
    val submittedName: String = "",
    val submittedSubject: String = "",
    val submittedMessage: String = ""
)

data class PortfolioUiState(
    val content: PortfolioContent = PortfolioData.content,
    val isDarkTheme: Boolean? = null,
    val selectedSkillCategory: SkillCategory? = null,
    val selectedProjectForSheet: ProjectItem? = null,
    val resumeDownloadState: ResumeDownloadState = ResumeDownloadState.Idle,
    val contactForm: ContactFormState = ContactFormState()
)

class PortfolioViewModel(application: Application) : AndroidViewModel(application) {

    private val themePreferences = ThemePreferences(application.applicationContext)
    private val pdfGenerator = ResumePdfGenerator(application.applicationContext)

    private val _uiState = MutableStateFlow(PortfolioUiState())
    val uiState: StateFlow<PortfolioUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            themePreferences.isDarkModeFlow.collect { savedDarkMode ->
                _uiState.update { it.copy(isDarkTheme = savedDarkMode) }
            }
        }
    }

    fun toggleTheme(currentlyDark: Boolean) {
        val nextDark = !currentlyDark
        _uiState.update { it.copy(isDarkTheme = nextDark) }
        viewModelScope.launch {
            themePreferences.setDarkMode(nextDark)
        }
    }

    fun selectSkillCategory(category: SkillCategory?) {
        _uiState.update { it.copy(selectedSkillCategory = category) }
    }

    fun openProjectDetails(project: ProjectItem) {
        _uiState.update { it.copy(selectedProjectForSheet = project) }
    }

    fun dismissProjectDetails() {
        _uiState.update { it.copy(selectedProjectForSheet = null) }
    }

    fun downloadResumePdf() {
        if (_uiState.value.resumeDownloadState is ResumeDownloadState.Generating) return
        _uiState.update { it.copy(resumeDownloadState = ResumeDownloadState.Generating) }

        viewModelScope.launch {
            val result = pdfGenerator.generateAndDownload(_uiState.value.content)
            result.fold(
                onSuccess = { generated ->
                    _uiState.update {
                        it.copy(
                            resumeDownloadState = ResumeDownloadState.Ready(
                                fileUri = generated.shareableUri,
                                savedToDownloads = generated.savedToDownloads,
                                fileName = generated.fileName
                            )
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            resumeDownloadState = ResumeDownloadState.Error(
                                error.localizedMessage ?: "Failed to generate resume PDF"
                            )
                        )
                    }
                }
            )
        }
    }

    fun updateContactName(value: String) {
        _uiState.update {
            it.copy(
                contactForm = it.contactForm.copy(
                    name = value,
                    nameError = false
                )
            )
        }
    }

    fun updateContactEmail(value: String) {
        _uiState.update {
            it.copy(
                contactForm = it.contactForm.copy(
                    email = value,
                    emailError = false
                )
            )
        }
    }

    fun updateContactSubject(value: String) {
        _uiState.update {
            it.copy(
                contactForm = it.contactForm.copy(subject = value)
            )
        }
    }

    fun updateContactMessage(value: String) {
        _uiState.update {
            it.copy(
                contactForm = it.contactForm.copy(
                    message = value,
                    messageError = false
                )
            )
        }
    }

    fun submitContactForm(): Boolean {
        val current = _uiState.value.contactForm
        val trimmedName = current.name.trim()
        val trimmedEmail = current.email.trim()
        val trimmedMessage = current.message.trim()
        val trimmedSubject = current.subject.trim().ifEmpty { "Portfolio Inquiry from $trimmedName" }

        val invalidName = trimmedName.isEmpty()
        val invalidEmail = trimmedEmail.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()
        val invalidMessage = trimmedMessage.length < 10

        if (invalidName || invalidEmail || invalidMessage) {
            _uiState.update {
                it.copy(
                    contactForm = current.copy(
                        nameError = invalidName,
                        emailError = invalidEmail,
                        messageError = invalidMessage
                    )
                )
            }
            return false
        }

        _uiState.update {
            it.copy(
                contactForm = ContactFormState(
                    isSubmitted = true,
                    submittedName = trimmedName,
                    submittedSubject = trimmedSubject,
                    submittedMessage = trimmedMessage
                )
            )
        }
        return true
    }

    fun resetContactForm() {
        _uiState.update {
            it.copy(contactForm = ContactFormState())
        }
    }
}
