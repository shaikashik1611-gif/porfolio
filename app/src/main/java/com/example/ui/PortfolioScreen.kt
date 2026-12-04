package com.example.ui

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.PortfolioSection
import com.example.ui.components.StickyTopNavBar
import com.example.ui.sections.ContactSection
import com.example.ui.sections.EducationSection
import com.example.ui.sections.IntroductionSection
import com.example.ui.sections.PortfolioFooter
import com.example.ui.sections.ProjectDetailsSheet
import com.example.ui.sections.ProjectsSection
import com.example.ui.sections.ResumeSection
import com.example.ui.sections.TechnicalSkillsSection
import kotlinx.coroutines.launch

@Composable
fun PortfolioScreen(
    uiState: PortfolioUiState,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onSelectSkillCategory: (com.example.model.SkillCategory?) -> Unit,
    onOpenProjectDetails: (com.example.model.ProjectItem) -> Unit,
    onDismissProjectDetails: () -> Unit,
    onDownloadResume: () -> Unit,
    onUpdateContactName: (String) -> Unit,
    onUpdateContactEmail: (String) -> Unit,
    onUpdateContactSubject: (String) -> Unit,
    onUpdateContactMessage: (String) -> Unit,
    onSubmitContactForm: () -> Boolean,
    onResetContactForm: () -> Unit
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val activeSection by remember {
        derivedStateOf {
            val idx = listState.firstVisibleItemIndex.coerceIn(0, PortfolioSection.entries.lastIndex)
            PortfolioSection.entries[idx]
        }
    }

    // Intercept back press when Case Study modal is open
    BackHandler(enabled = uiState.selectedProjectForSheet != null) {
        onDismissProjectDetails()
    }

    // Observe resume download state to surface immediate snackbar with Open PDF action
    LaunchedEffect(uiState.resumeDownloadState) {
        when (val state = uiState.resumeDownloadState) {
            is ResumeDownloadState.Ready -> {
                val message = if (state.savedToDownloads) {
                    context.getString(R.string.resume_saved_message)
                } else {
                    "Generated ${state.fileName} ready to view"
                }
                val actionResult = snackbarHostState.showSnackbar(
                    message = message,
                    actionLabel = context.getString(R.string.resume_open_action),
                    duration = SnackbarDuration.Long
                )
                if (actionResult == SnackbarResult.ActionPerformed) {
                    openPdfUri(context, state.fileUri) { fallbackMsg ->
                        coroutineScope.launch { snackbarHostState.showSnackbar(fallbackMsg) }
                    }
                }
            }
            is ResumeDownloadState.Error -> {
                snackbarHostState.showSnackbar(
                    message = context.getString(R.string.resume_error_message)
                )
            }
            else -> Unit
        }
    }

    fun scrollToSection(section: PortfolioSection) {
        coroutineScope.launch {
            listState.animateScrollToItem(index = section.index)
        }
    }

    fun openExternalUrl(url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            coroutineScope.launch {
                snackbarHostState.showSnackbar(
                    context.getString(R.string.link_open_fallback, url)
                )
            }
        }
    }

    fun openEmailClient(subject: String?, body: String?) {
        val mailtoBuilder = StringBuilder("mailto:${uiState.content.profile.email}")
        val params = buildList {
            if (!subject.isNullOrBlank()) add("subject=${Uri.encode(subject)}")
            if (!body.isNullOrBlank()) add("body=${Uri.encode(body)}")
        }
        if (params.isNotEmpty()) {
            mailtoBuilder.append("?").append(params.joinToString("&"))
        }
        try {
            val intent = Intent(Intent.ACTION_SENDTO, Uri.parse(mailtoBuilder.toString()))
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            coroutineScope.launch {
                snackbarHostState.showSnackbar(
                    context.getString(R.string.link_open_fallback, uiState.content.profile.email)
                )
            }
        }
    }

    fun copyEmailToClipboard() {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(
            ClipData.newPlainText("Email", uiState.content.profile.email)
        )
        coroutineScope.launch {
            snackbarHostState.showSnackbar(context.getString(R.string.contact_email_copied))
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isMediumOrExpanded = maxWidth >= 680.dp
        val projectColumnCount = when {
            maxWidth >= 960.dp -> 3
            maxWidth >= 680.dp -> 2
            else -> 1
        }
        val horizontalPadding = if (isMediumOrExpanded) 28.dp else 16.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                StickyTopNavBar(
                    activeSection = activeSection,
                    isDarkTheme = isDarkTheme,
                    isWideScreen = isMediumOrExpanded,
                    onSectionSelected = ::scrollToSection,
                    onToggleTheme = onToggleTheme
                )
            },
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 1080.dp),
                    contentPadding = PaddingValues(
                        start = horizontalPadding,
                        end = horizontalPadding,
                        top = 20.dp,
                        bottom = 24.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(42.dp)
                ) {
                    // 0: Introduction
                    item(key = PortfolioSection.INTRO.name) {
                        IntroductionSection(
                            profile = uiState.content.profile,
                            isDarkTheme = isDarkTheme,
                            isWideScreen = isMediumOrExpanded,
                            onViewProjects = { scrollToSection(PortfolioSection.PROJECTS) },
                            onContactClick = { scrollToSection(PortfolioSection.CONTACT) },
                            onDownloadResume = onDownloadResume
                        )
                    }

                    // 1: Education
                    item(key = PortfolioSection.EDUCATION.name) {
                        EducationSection(education = uiState.content.education)
                    }

                    // 2: Technical Skills
                    item(key = PortfolioSection.SKILLS.name) {
                        TechnicalSkillsSection(
                            skillGroups = uiState.content.skillGroups,
                            selectedCategory = uiState.selectedSkillCategory,
                            isWideScreen = isMediumOrExpanded,
                            onSelectCategory = onSelectSkillCategory
                        )
                    }

                    // 3: Projects
                    item(key = PortfolioSection.PROJECTS.name) {
                        ProjectsSection(
                            projects = uiState.content.projects,
                            columnCount = projectColumnCount,
                            onOpenUrl = ::openExternalUrl,
                            onProjectClick = onOpenProjectDetails
                        )
                    }

                    // 4: Resume & Experience Timeline
                    item(key = PortfolioSection.RESUME.name) {
                        ResumeSection(
                            experiences = uiState.content.experiences,
                            downloadState = uiState.resumeDownloadState,
                            onDownloadResume = onDownloadResume,
                            onOpenPdf = { uri ->
                                openPdfUri(context, uri) { fallbackMsg ->
                                    coroutineScope.launch { snackbarHostState.showSnackbar(fallbackMsg) }
                                }
                            },
                            onSharePdf = { uri ->
                                sharePdfUri(context, uri)
                            }
                        )
                    }

                    // 5: Contact
                    item(key = PortfolioSection.CONTACT.name) {
                        ContactSection(
                            profile = uiState.content.profile,
                            formState = uiState.contactForm,
                            isWideScreen = isMediumOrExpanded,
                            onNameChange = onUpdateContactName,
                            onEmailChange = onUpdateContactEmail,
                            onSubjectChange = onUpdateContactSubject,
                            onMessageChange = onUpdateContactMessage,
                            onSubmitForm = { onSubmitContactForm() },
                            onResetForm = onResetContactForm,
                            onCopyEmail = ::copyEmailToClipboard,
                            onOpenEmail = ::openEmailClient,
                            onOpenUrl = ::openExternalUrl
                        )
                    }

                    // Footer + Navigation Bar Safe Inset Spacer
                    item(key = "footer") {
                        PortfolioFooter(
                            onBackToTop = { scrollToSection(PortfolioSection.INTRO) }
                        )
                        androidx.compose.foundation.layout.Spacer(
                            modifier = Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars)
                        )
                    }
                }
            }
        }
    }

    // Optional Project Case Study Modal Bottom Sheet
    uiState.selectedProjectForSheet?.let { project ->
        ProjectDetailsSheet(
            project = project,
            onDismiss = onDismissProjectDetails,
            onOpenUrl = { url ->
                try {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                } catch (_: ActivityNotFoundException) {
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar(
                            context.getString(R.string.link_open_fallback, url)
                        )
                    }
                }
            }
        )
    }
}

private fun openPdfUri(
    context: Context,
    uri: Uri,
    onNoViewer: (String) -> Unit
) {
    val intent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(uri, "application/pdf")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    try {
        context.startActivity(Intent.createChooser(intent, context.getString(R.string.resume_open_action)))
    } catch (_: ActivityNotFoundException) {
        onNoViewer(context.getString(R.string.resume_no_pdf_viewer))
    }
}

private fun sharePdfUri(context: Context, uri: Uri) {
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
        type = "application/pdf"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_SUBJECT, "Alex Rivera — Resume (PDF)")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    runCatching {
        context.startActivity(
            Intent.createChooser(shareIntent, context.getString(R.string.resume_share_action))
        )
    }
}
