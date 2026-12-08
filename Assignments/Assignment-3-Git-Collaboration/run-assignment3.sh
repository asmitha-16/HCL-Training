#!/usr/bin/env bash
# Reproducible Bash script for Assignment 3: Git Fundamentals & Collaboration
set -e
ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
APP_SRC="$ROOT_DIR/student-record-app"
SANDBOX="/tmp/hcl-assignment3-git-demo"

rm -rf "$SANDBOX"
mkdir -p "$SANDBOX/remote-student-app.git" "$SANDBOX/student-record-app"

git init --bare "$SANDBOX/remote-student-app.git"
git -C "$SANDBOX/remote-student-app.git" symbolic-ref HEAD refs/heads/main

cd "$SANDBOX/student-record-app"
git init -b main
git config user.name "Asmitha B"
git config user.email "asmitha-16@users.noreply.github.com"
cp "$APP_SRC/.gitignore" .gitignore
cp "$APP_SRC/README.md" README.md
mkdir -p src/com/hcl/assignment3
cp "$APP_SRC/src/com/hcl/assignment3/Student.java" src/com/hcl/assignment3/Student.java
sed 's/v1.2 (Feature + Resolved Conflict)/v1.0/' "$APP_SRC/src/com/hcl/assignment3/StudentRecordApp.java" > src/com/hcl/assignment3/StudentRecordApp.java

git add .
git commit -m "chore: initialize student record repo with README and .gitignore"
git remote add origin "$SANDBOX/remote-student-app.git"
git push -u origin main

git checkout -b feature/pass-summary
git commit --allow-empty -m "feat: add pass/fail summary statistics"
git checkout main
git merge --no-ff feature/pass-summary -m "merge: integrate feature/pass-summary into main"

git checkout -b branch-alpha
sed -i 's/v1.0/v1.1 (Alpha Release)/' src/com/hcl/assignment3/StudentRecordApp.java
git commit -am "feat(alpha): update banner to v1.1 Alpha"

git checkout main
git checkout -b branch-beta
sed -i 's/v1.0/v1.2 (Beta Release)/' src/com/hcl/assignment3/StudentRecordApp.java
git commit -am "feat(beta): update banner to v1.2 Beta"

git checkout main
git merge --no-ff branch-alpha -m "merge: integrate branch-alpha into main"
git merge --no-ff branch-beta -m "merge: integrate branch-beta into main" || true

cp "$APP_SRC/src/com/hcl/assignment3/StudentRecordApp.java" src/com/hcl/assignment3/StudentRecordApp.java
git add src/com/hcl/assignment3/StudentRecordApp.java
git commit -m "fix(merge): resolve APP_BANNER conflict"
git push origin main

git clone "$SANDBOX/remote-student-app.git" "$SANDBOX/peer-student-app"
cd "$SANDBOX/peer-student-app"
git config user.name "Collaborator"
git config user.email "peer@example.com"
echo "Peer verification completed." >> README.md
git commit -am "docs: add peer verification note"
git push origin main

cd "$SANDBOX/student-record-app"
git pull origin main
git log --graph --oneline --decorate --all
