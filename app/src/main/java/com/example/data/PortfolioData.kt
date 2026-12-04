package com.example.data

import com.example.R
import com.example.model.EducationItem
import com.example.model.ExperienceItem
import com.example.model.PortfolioContent
import com.example.model.ProfileInfo
import com.example.model.ProjectItem
import com.example.model.QuickMetric
import com.example.model.SkillCategory
import com.example.model.SkillGroup

object PortfolioData {

    val content: PortfolioContent = PortfolioContent(
        profile = ProfileInfo(
            name = "Alex Rivera",
            role = "Full-Stack Software Engineer",
            bio = "I architect resilient web platforms and cloud-native applications with a focus on sub-second performance and crisp user interfaces. Passionate about turning complex distributed systems into effortless products people rely on every day.",
            location = "San Francisco, CA",
            avatarRes = R.drawable.img_profile_avatar_1796401404504,
            email = "alex.rivera@devstudio.io",
            linkedInHandle = "linkedin.com/in/alexrivera-dev",
            linkedInUrl = "https://www.linkedin.com/in/alexrivera-dev",
            githubHandle = "github.com/alexrivera-dev",
            githubUrl = "https://github.com/alexrivera-dev",
            metrics = listOf(
                QuickMetric(value = "5+", label = "Years Experience"),
                QuickMetric(value = "24+", label = "Shipped Products"),
                QuickMetric(value = "99.98%", label = "Uptime Delivered")
            )
        ),
        education = EducationItem(
            degree = "B.S. in Computer Science",
            university = "University of California, Berkeley",
            location = "Berkeley, CA",
            graduationYear = "Class of 2021",
            gpa = "3.92 / 4.00",
            honors = "High Distinction · Dean's Honors List",
            coursework = listOf(
                "Distributed Systems",
                "Algorithms & Complexity",
                "Operating Systems",
                "Database Engineering",
                "Machine Learning",
                "Human-Computer Interaction",
                "Computer Security"
            )
        ),
        skillGroups = listOf(
            SkillGroup(
                category = SkillCategory.LANGUAGES,
                skills = listOf("TypeScript", "Kotlin", "Python", "Go", "SQL", "Rust")
            ),
            SkillGroup(
                category = SkillCategory.FRAMEWORKS,
                skills = listOf("React", "Next.js", "Tailwind CSS", "Node.js", "Jetpack Compose", "GraphQL")
            ),
            SkillGroup(
                category = SkillCategory.CLOUD_DEVOPS,
                skills = listOf("AWS", "Docker", "Kubernetes", "Terraform", "GitHub Actions", "Cloudflare")
            ),
            SkillGroup(
                category = SkillCategory.TOOLS,
                skills = listOf("Git", "PostgreSQL", "Redis", "Figma", "Datadog", "Linux")
            )
        ),
        projects = listOf(
            ProjectItem(
                id = "cloudpulse",
                title = "CloudPulse Telemetry",
                category = "Observability Platform",
                year = "2025",
                description = "Real-time distributed tracing and latency monitoring suite engineered for microservice fleets with automated anomaly detection.",
                detailedHighlights = listOf(
                    "Ingests 1.2M+ spans/min via Go stream workers backed by ClickHouse columnar storage.",
                    "Interactive p95/p99 flamegraph explorer built in React, TypeScript, and Tailwind CSS.",
                    "Cut incident mean-time-to-detection by 62% across 40+ production services."
                ),
                techStack = listOf("React", "TypeScript", "Go", "ClickHouse", "Tailwind CSS"),
                githubUrl = "https://github.com/alexrivera-dev/cloudpulse-telemetry",
                liveDemoUrl = "https://cloudpulse-demo.devstudio.io",
                imageRes = R.drawable.img_project_cloudpulse_1796401404286
            ),
            ProjectItem(
                id = "synthflow",
                title = "SynthFlow Studio",
                category = "Developer Workflow",
                year = "2024",
                description = "Multiplayer visual API orchestration and serverless pipeline builder with CRDT live sync and one-click edge deployment.",
                detailedHighlights = listOf(
                    "Conflict-free collaborative canvas supporting 50+ simultaneous editors over WebSockets.",
                    "Compiles visual DAG pipelines directly into isolated TypeScript edge functions.",
                    "Adopted by 1,800+ developers with a 4.9★ community rating on Product Hunt."
                ),
                techStack = listOf("Next.js", "Node.js", "WebSockets", "PostgreSQL", "Docker"),
                githubUrl = "https://github.com/alexrivera-dev/synthflow-studio",
                liveDemoUrl = "https://synthflow-demo.devstudio.io",
                imageRes = R.drawable.img_project_synthflow_1796401400173
            ),
            ProjectItem(
                id = "finledger",
                title = "FinLedger Core",
                category = "Fintech Infrastructure",
                year = "2024",
                description = "Idempotent double-entry ledger engine and real-time merchant settlement analytics dashboard built for high-throughput commerce.",
                detailedHighlights = listOf(
                    "Guarantees atomic, zero-drift double-entry accounting across multi-currency payouts.",
                    "Real-time fraud velocity scoring powered by Redis streams and GraphQL subscriptions.",
                    "Infrastructure fully automated as reproducible Terraform modules on AWS EKS."
                ),
                techStack = listOf("Kotlin", "GraphQL", "Redis", "AWS", "Terraform"),
                githubUrl = "https://github.com/alexrivera-dev/finledger-core",
                liveDemoUrl = "https://finledger-demo.devstudio.io",
                imageRes = R.drawable.img_project_finledger_1796401402221
            )
        ),
        experiences = listOf(
            ExperienceItem(
                id = "exp_stripe_labs",
                role = "Senior Full-Stack Engineer",
                company = "NovaPay Systems",
                period = "2023 — Present",
                location = "San Francisco, CA",
                summary = "Leading architecture for the merchant checkout & analytics platform serving 18M+ monthly active sessions.",
                achievements = listOf(
                    "Reduced checkout page Time-to-Interactive by 48% through edge caching and streaming SSR.",
                    "Architected a unified TypeScript & Go API gateway handling 12k requests/second at 99.98% uptime.",
                    "Mentored 5 engineers and established automated CI/CD preview environments via GitHub Actions."
                ),
                isCurrent = true
            ),
            ExperienceItem(
                id = "exp_vercelia",
                role = "Software Engineer",
                company = "Vercelia Cloud",
                period = "2021 — 2023",
                location = "Seattle, WA",
                summary = "Built developer dashboard tooling, real-time deployment logs, and containerized build pipelines.",
                achievements = listOf(
                    "Shipped a real-time WebSocket log viewer handling 100k+ lines smoothly in the browser.",
                    "Migrated legacy build workers to Kubernetes & Terraform, lowering compute cost by 34%.",
                    "Collaborated closely with design to launch a responsive accessibility-first component library."
                )
            ),
            ExperienceItem(
                id = "exp_datastream",
                role = "Software Engineering Intern",
                company = "Datastream Analytics",
                period = "Summer 2020",
                location = "Remote",
                summary = "Engineered internal query profiling dashboards and automated PostgreSQL index recommendations.",
                achievements = listOf(
                    "Built an interactive SQL execution visualizer adopted by 120+ backend engineers.",
                    "Automated regression benchmarking in CI, catching slow queries prior to production release."
                )
            )
        )
    )
}
