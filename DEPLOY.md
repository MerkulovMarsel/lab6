# Lab 8 — Deployment and CI/CD (instructions)

Project: `lab6/` (the learning platform from lab 6). These instructions are
executed on **another machine with Ubuntu/Debian and sudo rights** (the lab
machine has no sudo — that is why everything is done here).

## What's included

| File | Purpose |
|---|---|
| `Dockerfile` | image build: Maven compiles the jar, the image contains only JRE + jar |
| `docker-compose.yml` | PostgreSQL 15 + the app; the app on port **8090** (8080 is used by Jenkins) |
| `Jenkinsfile` | CI/CD pipeline: build → Docker image → deploy |
| `deploy/01_install.sh` | installs Docker, Java 21, Maven, Git, Jenkins |
| `deploy/02_project.sh` | copies the project to `~/lab8`, creates a git repository |
| `deploy/03_jenkins.sh` | plugins, the `lab8` job, the first build |
| `deploy/04_verify.sh` | checks that the app is deployed and responding |

## Procedure

```bash
# 1) archive unpacked; go into the lab6 folder
cd lab6

# 2) installation (takes a few minutes)
bash deploy/01_install.sh

# 3) IMPORTANT: log out and log back in so docker works without sudo
#    (or run: newgrp docker)

# 4) repository for Jenkins
bash deploy/02_project.sh

# 5) Jenkins + job + first CI/CD run
bash deploy/03_jenkins.sh
```

After step 5 the app is already deployed. Verification:

```bash
bash deploy/04_verify.sh
# or manually:
curl http://localhost:8090/api/catalog/courses -H "X-User-Id: 1"
```

## Jenkins details

- UI: **http://localhost:8080**, login `admin`, password — printed in step 03
  (also in the file `/var/lib/jenkins/secrets/initialAdminPassword`, readable without sudo)
- The **lab8** job is already created (Pipeline). Stages:
  «CI: build and test» → «CD: build Docker image» → «CD: deploy (PostgreSQL + app)».
- Manual re-run: the **Build Now** button on the job page.
- The job polls the git repository every minute (Poll SCM).

## Video scenario (lab 8 result)

1. Open the Jenkins UI and the `lab8` job page.
2. Show that `~/lab8` contains a `Jenkinsfile` with the stages.
3. Press **Build Now** (or change any line of code → `git commit` → wait for the auto-run).
4. Show the build graph: green/blue, stages with timings, console up to «SUCCESS».
5. Show `docker ps`: containers `lp-postgres`, `lp-app`.
6. `curl http://localhost:8090/api/catalog/courses` — JSON with courses.

## What to mention at the defense

- **CI** — the build stage: Maven compiles the jar from scratch every time.
- **CD** — the image and deploy stages: the Docker image is rebuilt,
  compose starts PostgreSQL + the app.
- «Deployment in Docker» — the lab 8 item is covered: the app lives in containers.