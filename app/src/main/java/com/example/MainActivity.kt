package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.PortfolioScreen
import com.example.ui.PortfolioViewModel
import com.example.ui.theme.PortfolioTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: PortfolioViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val isDarkTheme = uiState.isDarkTheme ?: systemDark

            PortfolioTheme(darkTheme = isDarkTheme) {
                PortfolioScreen(
                    uiState = uiState,
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = { viewModel.toggleTheme(isDarkTheme) },
                    onSelectSkillCategory = viewModel::selectSkillCategory,
                    onOpenProjectDetails = viewModel::openProjectDetails,
                    onDismissProjectDetails = viewModel::dismissProjectDetails,
                    onDownloadResume = viewModel::downloadResumePdf,
                    onUpdateContactName = viewModel::updateContactName,
                    onUpdateContactEmail = viewModel::updateContactEmail,
                    onUpdateContactSubject = viewModel::updateContactSubject,
                    onUpdateContactMessage = viewModel::updateContactMessage,
                    onSubmitContactForm = viewModel::submitContactForm,
                    onResetContactForm = viewModel::resetContactForm
                )
            }
        }
    }
}
