# Merge Conflict Documentation & Resolution

## 1. How the Deliberate Conflict Was Created

Two branches were created from the same `main` commit (`4589324`), and both modified the same line (`APP_BANNER`) in `src/com/hcl/assignment3/StudentRecordApp.java`:

1. `branch-alpha` updated `APP_BANNER` to:
   ```java
   private static final String APP_BANNER = "Student Record Manager v1.1 (Alpha Release)";
   ```
2. `branch-beta` updated `APP_BANNER` to:
   ```java
   private static final String APP_BANNER = "Student Record Manager v1.2 (Beta Release)";
   ```
3. `branch-alpha` was merged into `main` first (`0d11f8f`).
4. Merging `branch-beta` into `main` triggered Git's content conflict:
   ```text
   Auto-merging src/com/hcl/assignment3/StudentRecordApp.java
   CONFLICT (content): Merge conflict in src/com/hcl/assignment3/StudentRecordApp.java
   Automatic merge failed; fix conflicts and then commit the result.
   ```

## 2. Conflict Markers Observed

```java
<<<<<<< HEAD
    private static final String APP_BANNER = "Student Record Manager v1.1 (Alpha Release)";
=======
    private static final String APP_BANNER = "Student Record Manager v1.2 (Beta Release)";
>>>>>>> branch-beta
```

- `<<<<<<< HEAD` to `=======` shows the current `main` branch change (from `branch-alpha`).
- `=======` to `>>>>>>> branch-beta` shows the incoming change from `branch-beta`.

## 3. Resolution Steps

1. Inspected the conflicting file and removed all Git conflict markers (`<<<<<<<`, `=======`, `>>>>>>>`).
2. Unified the banner constant cleanly:
   ```java
   private static final String APP_BANNER = "Student Record Manager v1.2 (Feature + Resolved Conflict)";
   ```
3. Recompiled and ran `StudentRecordApp` to verify the resolved code builds cleanly.
4. Staged and committed the merge resolution:
   ```bash
   git add src/com/hcl/assignment3/StudentRecordApp.java
   git commit -m "fix(merge): resolve APP_BANNER conflict"
   ```
5. Pushed the resolved `main` branch to the remote repository (`git push origin main`).
