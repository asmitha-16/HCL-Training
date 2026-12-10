# Mock 2 — Module 2: Version Control with Git

**Learning Outcome:** Track source-code changes, collaborate safely, and maintain a recoverable project history.  
**Suggested Time:** 45 minutes | **Total Marks:** 30

---

## Section A — Multiple Choice Questions (10 × 1 = 10 Marks)

1. Which command initializes a brand-new local Git repository in the current directory?
   - A) `git clone`
   - B) `git init`
   - C) `git remote add`
   - D) `git switch -c main`

2. Which area holds the changes you have selected with `git add` for the next commit?
   - A) Working tree
   - B) Remote origin
   - C) Staging area (index)
   - D) Reflog

3. What does `git pull` do?
   - A) Only downloads remote metadata without modifying local branches
   - B) Sends local commits to the remote repository
   - C) Fetches remote changes and integrates them into the current branch
   - D) Deletes merged remote branches

4. Which of the following should **always** be listed in `.gitignore` for a Java Maven project?
   - A) `src/main/java/`
   - B) `pom.xml`
   - C) `target/` and `.env`
   - D) `README.md`

5. How does `git rebase` differ from `git merge`?
   - A) Rebase creates a two-parent merge commit; merge deletes branch history
   - B) Rebase replays commits onto a new base and rewrites commit identities; merge combines histories
   - C) Merge rewrites commit hashes; rebase preserves original commit hashes
   - D) Rebase can only be used on the `main` branch

6. When a merge conflict occurs, what must you do before committing the merge?
   - A) Run `git push --force` immediately
   - B) Delete `.git/` and re-initialize
   - C) Inspect conflict markers, resolve to the intended result, test, then stage (`git add`) and commit
   - D) Run `git clone` into a new folder

7. When setting up SSH authentication with a Git hosting service (e.g., GitHub), which key do you upload to the hosting service?
   - A) Your private key (`id_ed25519`)
   - B) Your public key (`id_ed25519.pub`)
   - C) Both private and public keys
   - D) Your repository's `.gitignore` file

8. Which command creates and switches to a new branch named `feature/grades` in one step?
   - A) `git branch feature/grades`
   - B) `git switch -c feature/grades`
   - C) `git merge feature/grades`
   - D) `git commit -b feature/grades`

9. Which command displays a compact commit history with ASCII branch/merge topology?
   - A) `git status --short`
   - B) `git diff --staged`
   - C) `git log --oneline --graph`
   - D) `git remote -v`

10. If a file `.env` containing an API key was committed and pushed earlier, what happens if you only add `.env` to `.gitignore` now?
    - A) Git automatically erases `.env` from all past commits
    - B) `.env` remains in commit history and can still be exposed; secrets must be rotated and purged from history
    - C) Git blocks anyone from cloning the repository
    - D) `.gitignore` encrypts `.env` in previous commits

---

## Section B — Quick Knowledge Check (4 × 2.5 = 10 Marks)

1. Explain the difference between the **working tree**, the **staging area**, and a **commit**.
2. When should a developer create a separate **branch** instead of working directly on `main`?
3. Compare `git merge` and `git rebase`. When should you avoid rebasing commits?
4. Why must secrets (passwords, API tokens, private SSH keys) **never** be committed to a Git repository?

---

## Section C — Practical & Scenario Tasks (10 Marks)

### Task 1 — Maven `.gitignore` (3 Marks)
Create a `.gitignore` file suitable for a Java Maven project that excludes build outputs, IDE config directories, compiled class files, logs, and local secret files. (See `lab/.gitignore` to compare your solution.)

### Task 2 — Resolving a Merge Conflict (4 Marks)
Look at the conflict snippet below inside `README.md`:
```text
# Student App
<<<<<<< HEAD
Passing mark threshold: 50
=======
Passing mark threshold: 60
>>>>>>> feature/raise-pass-mark
```
1. Identify what each section (`HEAD`, `=======`, `>>>>>>> feature/raise-pass-mark`) represents.
2. Suppose the team agreed on `Passing mark threshold: 60` and keeping `# Student App`. Write the resolved file content and list the exact Git commands to finalize the merge.

### Task 3 — Branch & History Workflow (3 Marks)
Write the Git command sequence to:
1. Initialize a repository `student-app`
2. Add and commit `README.md` on `main`
3. Create branch `feature/profile`, commit `profile.txt`, switch back to `main`, merge `feature/profile`, and inspect the graph history.

*(You can run and observe this full workflow using `lab/setup_git_mock_lab.ps1`.)*
