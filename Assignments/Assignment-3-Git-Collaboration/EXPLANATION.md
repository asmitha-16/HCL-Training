# Assignment 3 — Git Workflow & Merge Conflict Explanation

## 1. Repository Setup & `.gitignore`

`student-record-app/` contains a Java/Maven-compatible `.gitignore` excluding compiled artifacts (`*.class`, `bin/`, `target/`, `*.jar`), IDE files (`.idea/`, `.vscode/`, `.settings/`), and OS metadata (`Thumbs.db`, `.DS_Store`).

## 2. Feature Branch Workflow

1. Initialized the `main` branch with `README.md`, `.gitignore`, `Student.java`, and `StudentRecordApp.java`.
2. Created `feature/pass-summary` (`git checkout -b feature/pass-summary`), added pass/fail summary counts to `StudentRecordApp.java`, and committed.
3. Merged back into `main` with `--no-ff` (`git merge --no-ff feature/pass-summary`) to preserve feature branch history.

## 3. Deliberate Merge Conflict & Resolution

Two branches (`branch-alpha` and `branch-beta`) branched from the same `main` commit and edited the same `APP_BANNER` line in `StudentRecordApp.java`:

```java
<<<<<<< HEAD
    private static final String APP_BANNER = "Student Record Manager v1.1 (Alpha Release)";
=======
    private static final String APP_BANNER = "Student Record Manager v1.2 (Beta Release)";
>>>>>>> branch-beta
```

### Resolution Steps
1. Inspected conflict markers (`<<<<<<<`, `=======`, `>>>>>>>`) after `git merge --no-ff branch-beta` failed with `CONFLICT (content)`.
2. Replaced the conflicting lines with the unified banner:
   ```java
   private static final String APP_BANNER = "Student Record Manager v1.2 (Feature + Resolved Conflict)";
   ```
3. Recompiled and verified `StudentRecordApp.java`, staged with `git add`, and committed the resolution.

## 4. Remote Push & Pull Collaboration

Connected to a bare remote (`remote-student-app.git`), pushed `main` (`git push -u origin main`), simulated a collaborator push from `peer-student-app`, and synced changes back via `git pull origin main`.
