# Project rules

* **Execution Mode:** Single-thread execution only. NEVER spawn subagents.
* **Scope:** One stage (or sub-stage `5.a`–`5.i`) per run. Read ONLY the files needed for the current stage. Run `git status --short`, `git diff --stat`, `rg -c`, `wc -l` before opening files. Never scan the whole repo.
* **Lookup Rule:** Do not trigger the fail protocol when discovery/lookup commands (`rg`, `ls`, `find`) return exit codes 1–2 on a guessed path or missing optional directory (e.g., `.agents/skills`). Treat absent optional directories as empty and continue; for guessed script paths, list `unity/Assets/Scripts` once to get the real path.
* **Sandbox & Host Verification:** Never run Unity or Gradle inside the sandbox. After edits, run `git diff --check`, then STOP and output the exact host Unity verification command using `set -o pipefail`, `-quit`, `-logFile -`, and `| grep -E "PASS|FAIL|Exception|error CS|Tundra build"`.
* **Model & Cost Discipline:** Default to the cheapest/fastest model tier for routine work (tests, parity, content, builds). Use mid/high-tier ONLY for architecture stages (Stages 3–4) or on `retry` after a light-model fail.
* **Skills Discipline:** User downloads and installs skills manually. Agents NEVER download, clone, or install skills. Load ONLY the specific locally installed skill(s) mapped to the current stage to avoid context bloat.
* **Safety:** Never remove existing functionality without explicit user approval.
* **No Installations:** Never install APKs, SDKs, packages, skills, or tools (`adb install`, `brew`, `pip`, etc.). Build artifacts only; user installs manually.
* **Plan Ownership:** Append verified commands to `## Commands` and final APK path to `## Stage 6 Build` in `MIGRATION_PLAN.md` (append-only). Flip `[ ]` → `[x]` ONLY after the user confirms host verification passed.
* **Resume Rule (all stages):** If `git status --short` shows existing uncommitted changes inside the stage's files, inspect and continue — do NOT rewrite from scratch.
* **Output:** English only. Max 5 bullets. No code in chat unless `show`. Verify output: exit code + last 10 lines only.
* **Pass Report:**

  ~~~text
  stage: N | status: pass | files: a,b,c
  - bullet 1
  - bullet 2
  - bullet 3
  ~~~

* **Fail Protocol:** STOP immediately. Do NOT auto-fix, edit files, or retry. Wait for user `retry` (one fresh retry allowed, then retry-exhausted). Return:

  ~~~text
  stage: N | status: fail | files: a,b,c
  - bullet 1
  - bullet 2
  - bullet 3
  ~~~

  ~~~text
  <last 10 lines of stderr>
  ~~~