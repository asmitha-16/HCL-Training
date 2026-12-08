# Reproducible PowerShell script for Assignment 3: Git Fundamentals & Collaboration
$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$appSrc = Join-Path $root "student-record-app"
$sandbox = Join-Path $env:TEMP "hcl-assignment3-git-demo"

if (Test-Path $sandbox) { Remove-Item -Recurse -Force $sandbox }
New-Item -ItemType Directory -Path "$sandbox\remote-student-app.git", "$sandbox\student-record-app" | Out-Null

function Run-Git($argsStr) {
    $pinfo = New-Object System.Diagnostics.ProcessStartInfo
    $pinfo.FileName = "git"
    $pinfo.Arguments = $argsStr
    $pinfo.WorkingDirectory = (Get-Location).Path
    $pinfo.RedirectStandardOutput = $true
    $pinfo.RedirectStandardError = $true
    $pinfo.UseShellExecute = $false
    $p = [System.Diagnostics.Process]::Start($pinfo)
    $out = $p.StandardOutput.ReadToEnd() + $p.StandardError.ReadToEnd()
    $p.WaitForExit()
    return $out.TrimEnd()
}

$log = [System.Collections.Generic.List[string]]::new()

$log.Add("=== 1. Initialize Bare Remote & Local Repository ===")
Set-Location $sandbox
$log.Add((Run-Git "init --bare remote-student-app.git"))
$log.Add((Run-Git "-C remote-student-app.git symbolic-ref HEAD refs/heads/main"))

Set-Location "$sandbox\student-record-app"
$log.Add((Run-Git "init -b main"))
Run-Git "config user.name `"Asmitha B`"" | Out-Null
Run-Git "config user.email `"asmitha-16@users.noreply.github.com`"" | Out-Null
Run-Git "config core.autocrlf false" | Out-Null
Copy-Item "$appSrc\.gitignore" .gitignore
Copy-Item "$appSrc\README.md" README.md
New-Item -ItemType Directory -Path "src\com\hcl\assignment3" -Force | Out-Null
Copy-Item "$appSrc\src\com\hcl\assignment3\Student.java" "src\com\hcl\assignment3\Student.java"
@'
package com.hcl.assignment3;

import java.util.List;

public class StudentRecordApp {
    private static final String APP_BANNER = "Student Record Manager v1.0";

    public static void main(String[] args) {
        List<Student> students = List.of(
                new Student("STU-201", "Aarav Sharma", 88),
                new Student("STU-202", "Diya Nair", 46),
                new Student("STU-203", "Karthik Rajan", 74),
                new Student("STU-204", "Meera Krishnan", 91),
                new Student("STU-205", "Vikram Menon", 55)
        );
        System.out.println("=================================================================");
        System.out.println("  " + APP_BANNER);
        System.out.println("=================================================================");
        students.forEach(s -> System.out.printf("%-8s | %-18s | Marks: %3d | %s%n",
                s.studentId(), s.name(), s.marks(), s.status()));
    }
}
'@ | Set-Content "src\com\hcl\assignment3\StudentRecordApp.java" -Encoding UTF8

Run-Git "add ." | Out-Null
$log.Add((Run-Git "commit -m `"chore: initialize student record repo with README and .gitignore`""))
Run-Git "remote add origin `"$sandbox\remote-student-app.git`"" | Out-Null
$log.Add((Run-Git "push -u origin main"))
$log.Add("")

$log.Add("=== 2. Feature Branch Workflow (feature/pass-summary -> main) ===")
$log.Add((Run-Git "checkout -b feature/pass-summary"))
(Get-Content "src\com\hcl\assignment3\StudentRecordApp.java" -Raw) -replace '    \}\r?\n\}', @'
        long passed = students.stream().filter(s -> s.marks() >= 50).count();
        System.out.println("-----------------------------------------------------------------");
        System.out.printf("Total: %d | Passed: %d | Failed: %d%n",
                students.size(), passed, students.size() - passed);
    }
}
'@ | Set-Content "src\com\hcl\assignment3\StudentRecordApp.java" -Encoding UTF8
$log.Add((Run-Git "commit -am `"feat: add pass/fail summary statistics`""))
$log.Add((Run-Git "checkout main"))
$log.Add((Run-Git "merge --no-ff feature/pass-summary -m `"merge: integrate feature/pass-summary into main`""))
$log.Add("")

$log.Add("=== 3. Deliberate Merge Conflict (branch-alpha vs branch-beta) ===")
$log.Add((Run-Git "checkout -b branch-alpha"))
(Get-Content "src\com\hcl\assignment3\StudentRecordApp.java" -Raw) -replace 'Student Record Manager v1.0', 'Student Record Manager v1.1 (Alpha Release)' | Set-Content "src\com\hcl\assignment3\StudentRecordApp.java" -Encoding UTF8
$log.Add((Run-Git "commit -am `"feat(alpha): update banner to v1.1 Alpha`""))
$log.Add((Run-Git "checkout main"))
$log.Add((Run-Git "checkout -b branch-beta"))
(Get-Content "src\com\hcl\assignment3\StudentRecordApp.java" -Raw) -replace 'Student Record Manager v1.0', 'Student Record Manager v1.2 (Beta Release)' | Set-Content "src\com\hcl\assignment3\StudentRecordApp.java" -Encoding UTF8
$log.Add((Run-Git "commit -am `"feat(beta): update banner to v1.2 Beta`""))
$log.Add((Run-Git "checkout main"))
$log.Add((Run-Git "merge --no-ff branch-alpha -m `"merge: integrate branch-alpha into main`""))
$log.Add((Run-Git "merge --no-ff branch-beta -m `"merge: integrate branch-beta into main`""))
$log.Add("")

$log.Add("=== 4. Conflict Markers & Resolution ===")
$markers = Select-String -Path "src\com\hcl\assignment3\StudentRecordApp.java" -Pattern "<<<<<<<|=======|>>>>>>>|APP_BANNER" | ForEach-Object { $_.Line }
$log.AddRange([string[]]$markers)
Copy-Item "$appSrc\src\com\hcl\assignment3\StudentRecordApp.java" "src\com\hcl\assignment3\StudentRecordApp.java" -Force
Run-Git "add src/com/hcl/assignment3/StudentRecordApp.java" | Out-Null
$log.Add((Run-Git "commit -m `"fix(merge): resolve APP_BANNER conflict`""))
$log.Add("")

$log.Add("=== 5. Remote Push & Collaborator Pull ===")
$log.Add((Run-Git "push origin main"))
Set-Location $sandbox
$log.Add((Run-Git "clone `"$sandbox\remote-student-app.git`" `"$sandbox\peer-student-app`""))
Set-Location "$sandbox\peer-student-app"
Run-Git "config user.name `"Collaborator`"" | Out-Null
Run-Git "config user.email `"peer@example.com`"" | Out-Null
"Peer verification completed." | Add-Content README.md
$log.Add((Run-Git "commit -am `"docs: add peer verification note`""))
$log.Add((Run-Git "push origin main"))
Set-Location "$sandbox\student-record-app"
$log.Add((Run-Git "pull origin main"))
$log.Add("")

$log.Add("=== 6. Commit History Graph ===")
$log.Add((Run-Git "log --graph --oneline --decorate --all"))

$outFile = Join-Path $root "sample-output.txt"
$log | Set-Content $outFile -Encoding UTF8
Get-Content $outFile
