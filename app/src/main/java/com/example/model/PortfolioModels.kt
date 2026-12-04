package com.example.model

import androidx.annotation.DrawableRes

enum class PortfolioSection(val index: Int) {
    INTRO(0),
    EDUCATION(1),
    SKILLS(2),
    PROJECTS(3),
    RESUME(4),
    CONTACT(5)
}

enum class SkillCategory(val displayName: String) {
    LANGUAGES("Languages"),
    FRAMEWORKS("Frameworks"),
    CLOUD_DEVOPS("Cloud / DevOps"),
    TOOLS("Tools")
}

data class QuickMetric(
    val value: String,
    val label: String
)

data class ProfileInfo(
    val name: String,
    val role: String,
    val bio: String,
    val location: String,
    @DrawableRes val avatarRes: Int,
    val email: String,
    val linkedInHandle: String,
    val linkedInUrl: String,
    val githubHandle: String,
    val githubUrl: String,
    val metrics: List<QuickMetric>
)

data class EducationItem(
    val degree: String,
    val university: String,
    val location: String,
    val graduationYear: String,
    val gpa: String,
    val honors: String,
    val coursework: List<String>
)

data class SkillGroup(
    val category: SkillCategory,
    val skills: List<String>
)

data class ProjectItem(
    val id: String,
    val title: String,
    val category: String,
    val year: String,
    val description: String,
    val detailedHighlights: List<String>,
    val techStack: List<String>,
    val githubUrl: String,
    val liveDemoUrl: String,
    @DrawableRes val imageRes: Int
)

data class ExperienceItem(
    val id: String,
    val role: String,
    val company: String,
    val period: String,
    val location: String,
    val summary: String,
    val achievements: List<String>,
    val isCurrent: Boolean = false
)

data class PortfolioContent(
    val profile: ProfileInfo,
    val education: EducationItem,
    val skillGroups: List<SkillGroup>,
    val projects: List<ProjectItem>,
    val experiences: List<ExperienceItem>
)
