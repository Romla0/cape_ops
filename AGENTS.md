# Project rules

* **Scope:** One stage (or sub-stage `5.a`–`5.i`) per subagent. Read ONLY the stage's `Files:` list. Run `git status --short`, `git diff --stat`, `rg -c`, `wc -l` before opening files. Never scan the whole repo.

* **Model & Cost Discipline:** Default to the cheapest/fastest model tier for routine work (tests, parity, content, builds). Use mid/high-tier ONLY for architecture stages (Stages 3–4) or on `retry` after a light-model fail.

* **Skills Discipline:** User downloads and installs skills manually. Agents NEVER download, clone, or install skills. Subagents must load ONLY the specific locally installed skill(s) mapped to their current stage to avoid context bloat.

* **Safety:** Never remove existing functionality without explicit user approval.

* **No Installations:** Never install APKs, SDKs, packages, skills, or tools (`adb install`, `brew`, `pip`, etc.). Build artifacts only; user installs manually.

* **Plan Ownership:** Subagents may only append to `## Commands` or `## Stage 6 Build` in `MIGRATION_PLAN.md` (append-only). Subagents NEVER touch checkboxes. Only the Orchestrator flips `[ ]` → `[x]`.

* **Resume Rule (all stages):** If `git status --short` shows existing uncommitted changes inside the stage's `Files:` list, inspect and continue — do NOT rewrite from scratch.

* **Output:** English only. Max 5 bullets. No code in chat unless `show`. Verify output: exit code + last 10 lines only.

* **Pass Report:**

  ```
  stage: N | status: pass | files: a,b,c
  - bullet 1
  - bullet 2
  - bullet 3
  ```

* **Fail Protocol:** STOP immediately. Do NOT auto-fix, edit files, or retry. Return:

  ```
  stage: N | status: fail | files: a,b,c
  - bullet 1
  - bullet 2
  - bullet 3
  ```

  ```
  <last 10 lines of stderr>
  ```

- Delegate implementation and verification to a fresh isolated subagent for each stage; main thread handles orchestration and stage tracking only.
- Subagents always read saved AGENTS.md and MIGRATION_PLAN.md.
- On failure stop immediately; wait for user retry. One fresh retry allowed, then retry-exhausted.

- When outputting host Unity verification commands, always include `-quit`, `-logFile -`, and pipe stdout through `| grep -E "PASS|FAIL|Exception|error CS|Tundra build"`.

- Do not trigger the fail protocol when a guessed filename lookup (`rg`) returns exit code 2; list `unity/Assets/Scripts` once to get the real path.
