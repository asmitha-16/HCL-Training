# Mock 2 — Answer Key & Explanations (Version Control with Git)

## Section A — Multiple Choice Answers

1. **B) `git init`** — Creates a new `.git` repository in the current directory (`git clone` copies an existing repository).
2. **C) Staging area (index)** — `git add` places modified/new files into the staging area before `git commit` records them.
3. **C) Fetches remote changes and integrates them into the current branch** — `git pull` combines `git fetch` + integration (`merge` or `rebase`).
4. **C) `target/` and `.env`** — Build artifacts and local secrets must be excluded; source code (`src/`), `pom.xml`, and `README.md` must be tracked.
5. **B) Rebase replays commits onto a new base and rewrites commit identities; merge combines histories** — Rebase creates new commit hashes for replayed commits.
6. **C) Inspect conflict markers, resolve to the intended result, test, then stage (`git add`) and commit** — Resolving conflicts requires verifying the intended code/text and testing before committing.
7. **B) Your public key (`id_ed25519.pub`)** — Keep the private key strictly private on your machine and register only the public key on the Git host.
8. **B) `git switch -c feature/grades`** — Creates and immediately switches to the new branch (`git checkout -b feature/grades` is the older equivalent).
9. **C) `git log --oneline --graph`** — Shows compact commit summaries alongside the branch/merge ASCII graph.
10. **B) `.env` remains in commit history and can still be exposed; secrets must be rotated and purged from history** — `.gitignore` only prevents untracked files from being staged; it does not remove already-committed history.

---

## Section B — Quick Knowledge Check Answers

1. **Working tree vs. Staging area vs. Commit:**
   - **Working tree:** The current files and edits on disk in your project directory.
   - **Staging area (index):** A preparation area holding the exact snapshot of changes selected via `git add` for the upcoming commit.
   - **Commit:** A permanent, immutable snapshot recorded in Git history with a unique hash, author, timestamp, and commit message.

2. **When to use a branch:**
   - Use a branch when developing a new feature, fixing a bug, or experimenting with changes so work proceeds independently without breaking or destabilizing `main`.

3. **Merge vs. Rebase:**
   - **`git merge`** preserves both branch histories and joins them (often with a merge commit), keeping original commit hashes intact.
   - **`git rebase`** moves/replays your branch commits sequentially on top of a new base commit, creating a linear history while rewriting commit identities (new SHA hashes).
   - **When to avoid rebasing:** Never rebase commits that have already been pushed to a shared/public branch used by teammates, as rewriting shared history causes divergence and conflicts.

4. **Why secrets must never be committed:**
   - Once committed, secrets remain accessible in Git history even if deleted in a later commit. Anyone with read access to the repository (or public clones) can extract them, leading to credential compromise, unauthorized access, or financial/data breaches.

---

## Section C — Practical & Scenario Answers

### Task 1 — Maven `.gitignore`
Essential entries include:
- Maven build output: `target/`
- Compiled bytecode & logs: `*.class`, `*.jar`, `*.war`, `*.log`
- IDE folders: `.idea/`, `*.iml`, `.vscode/`, `.settings/`, `.project`, `.classpath`
- Local secrets & OS noise: `.env`, `.env.*`, `*.pem`, `*.key`, `.DS_Store`, `Thumbs.db`

### Task 2 — Resolving a Merge Conflict
1. **Conflict markers:**
   - `<<<<<<< HEAD` to `=======`: Changes on your currently checked-out branch (`HEAD`).
   - `=======` to `>>>>>>> feature/raise-pass-mark`: Incoming changes from the `feature/raise-pass-mark` branch.
2. **Resolved `README.md`:**
   ```text
   # Student App
   Passing mark threshold: 60
   ```
   **Commands to finalize:**
   ```bash
   # After editing and testing the resolved file:
   git add README.md
   git commit -m "Resolve pass mark conflict to 60"
   ```

### Task 3 — Branch & History Workflow
```bash
git init -b main student-app
cd student-app
echo "# Student App" > README.md
git add README.md
git commit -m "Add project README"
git switch -c feature/profile
echo "Student profile feature" > profile.txt
git add profile.txt
git commit -m "Add profile feature"
git switch main
git merge feature/profile
git log --oneline --graph --all
```
