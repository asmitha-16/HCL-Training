# Assignment 3 — Git Fundamentals and Collaboration

Repository URL: [`https://github.com/asmitha-16/HCL-Training`](https://github.com/asmitha-16/HCL-Training)

## Requirements Covered

1. **Git Repository & Student Record Application**
   - Java student record application (`Student.java` and `StudentRecordApp.java`) initialized with `README.md` and `.gitignore`.
2. **Feature Branch Workflow**
   - Created branch `feature/pass-summary`, implemented pass/fail summary statistics, committed (`2a61a55`), and merged into `main` via `--no-ff` (`4589324`).
3. **Deliberate Merge Conflict & Resolution**
   - Created `branch-alpha` and `branch-beta` modifying the same `APP_BANNER` line in `StudentRecordApp.java`.
   - Merged `branch-alpha` first, then merged `branch-beta` to trigger a real merge conflict, resolved it, and committed (`1ac14e5`). See [`CONFLICT_RESOLUTION.md`](CONFLICT_RESOLUTION.md).
4. **Java/Maven `.gitignore`**
   - Prepared [`.gitignore`](.gitignore) ignoring `*.class`, `bin/`, `target/`, `*.jar`, IDE metadata (`.idea/`, `.vscode/`, `.settings/`), and OS files.
5. **Remote Push & Pull Demonstration**
   - Connected local repository to bare remote `remote-student-app.git`, pushed `main`, simulated a collaborator commit/push from `peer-student-app`, and executed `git pull origin main` (`0d9e9b7`).

## Folder Structure

```text
Assignment-3-Git-Collaboration/
├── .gitignore
├── CONFLICT_RESOLUTION.md
├── README.md
├── git-workflow-transcript.txt
├── sample-output.png
└── src/
    └── com/
        └── hcl/
            └── assignment3/
                ├── Student.java
                └── StudentRecordApp.java
```

## Commit History & Terminal Evidence

![Git Workflow Output](sample-output.png)

Complete unedited command transcript is available in [`git-workflow-transcript.txt`](git-workflow-transcript.txt).
