# Pipeline Sequence Diagram (LO3-2.3)

```mermaid
sequenceDiagram
    actor Dev as Developer
    participant GH as GitHub repository
    participant CI as GitHub Actions
    participant Sonar as SonarCloud
    participant Rel as GitHub Releases
    Dev->>GH: push branch
    GH->>CI: trigger build.yml (push, pull request)
    CI->>CI: Checkstyle and svelte-check
    CI->>CI: unit tests and package JAR
    CI->>CI: start JAR and smoke test API
    CI->>Sonar: upload analysis and coverage
    CI->>CI: build frontend
    CI->>CI: build and run Docker images
    CI-->>GH: report status checks
    GH-->>Dev: notification if a job failed
    Dev->>GH: pull request, review, merge
    Dev->>Rel: publish release with tag
    Rel->>CI: trigger release.yml
    CI->>Rel: attach JAR and frontend-dist.zip
```
