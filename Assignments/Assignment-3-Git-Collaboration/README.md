# Assignment 3 — Git Fundamentals and Collaboration

Repository URL: [`https://github.com/asmitha-16/HCL-Training`](https://github.com/asmitha-16/HCL-Training)

## Requirements Covered

1. **Git Repository & Student Record App (`student-record-app/`)**
   - Java student record application (`Student.java`, `StudentRecordApp.java`), `README.md`, and Java/Maven `.gitignore`.
2. **Feature Branch & Merge**
   - Implemented `feature/pass-summary` branch and merged into `main` using `git merge --no-ff`.
3. **Deliberate Merge Conflict & Resolution**
   - Triggered a content conflict between `branch-alpha` and `branch-beta` on `APP_BANNER`, resolved the conflict markers, and committed the resolution.
4. **Java/Maven `.gitignore`**
   - Configured in [`student-record-app/.gitignore`](student-record-app/.gitignore).
5. **Remote Push & Pull**
   - Demonstrated `git push -u origin main`, collaborator push, and fast-forward `git pull origin main`.

## Folder Structure

```text
Assignment-3-Git-Collaboration/
├── student-record-app/
│   ├── .gitignore
│   ├── README.md
│   └── src/com/hcl/assignment3/
│       ├── Student.java
│       └── StudentRecordApp.java
├── EXPLANATION.md
├── README.md
├── run-assignment3.ps1
├── run-assignment3.sh
├── sample-output.png
└── sample-output.txt
```

## How to Run the Automated Demo

- **PowerShell (Windows):** `.\run-assignment3.ps1`
- **Bash (Linux/macOS/Git Bash):** `./run-assignment3.sh`

## Output & Commit History

![Git Workflow Output](sample-output.png)

Full command transcript is saved in [`sample-output.txt`](sample-output.txt).
