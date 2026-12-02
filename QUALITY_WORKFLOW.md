# Quality Engineering Workflow

This repository uses GitHub Issues, pull requests, automated tests, coverage, static analysis,
and mutation testing to make software quality work visible and repeatable.

## Work organization

Use GitHub Issues for substantive bugs, features, quality improvements, and investigation work.
The repository provides issue templates for:

- Bug reports
- Feature requests
- Quality improvements

Use these labels consistently:

| Label | Purpose |
|---|---|
| `bug` | Incorrect behavior, including reports in `BUGS.md` |
| `feature` | Product or rules change |
| `quality` | Tests, coverage, static analysis, mutation, maintainability |
| `needs-triage` | Reported problem not yet reproduced or scoped |
| `in-progress` | Work currently active |
| `verified` | Changes passed targeted and regression verification |
| `blocked` | Work is waiting on an external decision or dependency |

Before relying on the templates, ensure these labels exist under the repository's **Settings → Labels**;
GitHub issue templates can only apply labels configured in the repository.

Keep acceptance criteria observable. Attach seed values, commands, files, screenshots, and
test/quality report evidence when relevant.

## Initial prioritized quality backlog

The following open beta reports are the first work priorities. The order weighs impact on a run,
data loss, recurrence risk, and the available test evidence. Priorities are provisional and should
be revisited as reports are reproduced and fixes reveal more about the system.

The tracking issue for this plan is [#7 — Prioritize core correctness and regression work](https://github.com/Lecol-q/442-Final-Project/issues/7).

### P1 — Protect run state and core combat/economy rules

1. [#4 — Continue puts me somewhere else](https://github.com/Lecol-q/442-Final-Project/issues/4). A
   save/continue mismatch can lose player progress and contradicts deterministic replay, so it has
   the highest user impact. Persistence is only 23% instruction-covered in the baseline, and there
   is no `SaveStore` test. `ReplayRunnerTest` compares turn, position, and render output, but not
   health, inventory, effects, monsters, or other run state. Reproduce the reported seed and add
   isolated save/continue regression coverage that compares the relevant full state before
   changing persistence or replay behavior.
2. [#2 — Lost my gold buying from Conover](https://github.com/Lecol-q/442-Final-Project/issues/2).
   This is a confirmed transaction-order defect in `Shop.buy`: gold is spent and stock removed
   before `Inventory.add` can reject a full pack. Add tests proving a rejected purchase changes
   neither gold nor stock, and that successful purchases (including items stackable into a full
   pack) transfer exactly once.
3. [#1 — Shield doesn't stop poison](https://github.com/Lecol-q/442-Final-Project/issues/1). This
   violated the observable combat rule and could cause unexpected damage or death. Task 5 added
   regression coverage for fully and partially absorbed hits and changed `CombatResolver.resolve`
   to apply on-hit effects only when damage remains after shield absorption. Keep the issue open
   until the fix and tests have been reviewed.

### P2 — Preserve progression rules

4. [#5 — Fell past a guardian](https://github.com/Lecol-q/442-Final-Project/issues/5). Bypassing a
   guardian undermines the floor progression and its main encounter. Reproduce the reported seed
   and add a trapdoor/floor-transition test that proves an active guardian blocks descent while
   ordinary trapdoor behavior on unguarded floors remains unchanged.
5. [#3 — Archivist only counts one requirements page](https://github.com/Lecol-q/442-Final-Project/issues/3).
   `QuestLog.countQuestItems` counts matching inventory stacks, not the quantity in each stack,
   so stacked pages can undercount quest progress. Test a multi-page stack and separate stacks,
   then verify the quest log and Archivist use the same total.

These are already tracked as open GitHub Issues; fix and close each only after its reproduction,
acceptance criteria, regression tests, and CI verification are complete. The [coverage baseline](BASELINE.md)
also shows broad gaps in `engine` (30% instruction coverage), `quest` (21%), `persist` (23%), and
`combat` (35%). Use the issue-specific regression tests to improve protection in those core
packages rather than adding tests solely to raise percentages. The `app`, `ui`, and `ui.audio`
packages currently have 0% coverage; revisit their test strategy after the higher-impact
gameplay and persistence defects are addressed.

## Implementation workflow

1. Reproduce and scope the issue.
2. Create or update a branch and a focused implementation plan.
3. Add a failing regression test before fixing a defect where practical.
4. Make the smallest implementation and test changes that satisfy the acceptance criteria.
5. Link the Issue in commit messages or the pull-request description.
6. Update relevant documentation, including `BASELINE.md`, when quality evidence changes.
7. Do not close an Issue until CI and manual verification are complete.

## Local verification

Run the relevant focused test first:

```bash
./mvnw test -Dtest=ClassName#method
```

Before substantial completion:

```bash
./mvnw test
./mvnw verify
```

`verify` enforces the initial JaCoCo floor from `BASELINE.md`: at least 30% instruction and
20% branch coverage. Raise these limits deliberately as meaningful tests improve the baseline;
do not lower them just to get a passing build.

Coverage reports are written to `target/site/jacoco/index.html`. Surefire reports are in
`target/surefire-reports/`.

Run static analysis after testing:

```bash
./mvnw compile spotbugs:spotbugs
```

PIT mutation testing was selected because it checks whether tests detect small behavioral changes,
complementing JaCoCo's statement/branch coverage. PIT 1.30.1 and its JUnit 5 plugin were already
configured in `pom.xml`, so this adds no dependency. CI runs a focused analysis of the core
`CombatResolver` rule and archives its report; it is informational rather than a merge gate until
there is a broader, stable mutation baseline.

```bash
./mvnw -B org.pitest:pitest-maven:mutationCoverage \
  -DtargetClasses=edu.towson.cosc442.halls7800.combat.CombatResolver \
  -DtargetTests=edu.towson.cosc442.halls7800.combat.CombatResolverTest
```

The first focused run is recorded in [BASELINE.md](BASELINE.md); its 35 generated mutants had 14
killed, 12 survived, and 9 with no test coverage. The surviving and uncovered mutants show where
the current combat test's assertions and exercised paths are weak. Review individual findings in
`target/pit-reports/` and add behavior-focused tests for important cases; do not treat a mutation
score alone as a quality verdict. Mutation evidence should be compared with the relevant issue
when planning or reviewing changes.

Task 5 expanded `CombatResolverTest` from one case to 15 behavior-focused cases, informed by the
survivors and uncovered paths. A repeat PIT run killed all 35 generated mutations, with no
survivors or mutations without test coverage; mutated-line coverage was 28/30 and test strength
was 100%. The report and updated JaCoCo totals are recorded in [BASELINE.md](BASELINE.md). This is
evidence about the current mutation set, not a reason to impose a 100% score gate.

## Continuous integration

The Quality workflow runs on every push and pull request. It:

- Uses Java 17 on Ubuntu
- Builds the project, runs JUnit tests, and enforces the initial coverage floor
- Generates the JaCoCo report
- Runs SpotBugs
- Runs PIT against `CombatResolver`
- Publishes Surefire, JaCoCo, SpotBugs, and PIT reports as a 30-day artifact
- Adds test and finding totals to the GitHub Actions summary

A pull request should pass CI before it is merged. Failing tests or newly relevant static-analysis
findings require investigation; they must not be hidden by deleting tests or suppressing output.

## Pull-request and review checklist

- [ ] The pull request names or links a GitHub Issue.
- [ ] Existing behavior is preserved unless the Issue requires a change.
- [ ] Normal, invalid, and boundary behavior has appropriate test coverage.
- [ ] `./mvnw test` passes locally.
- [ ] `./mvnw verify` passes for substantial changes.
- [ ] Quality reports were reviewed for meaningful regressions.
- [ ] Any remaining risk or manual verification is documented.

## Recording the baseline

`BASELINE.md` is the reference point for test totals and JaCoCo coverage. Update it only after
running the tests and reviewing the generated report. Baseline updates should include:

- Test count and pass/fail/skip totals
- JaCoCo instruction, branch, line, method, and class totals
- The date and command used
- Meaningful package coverage observations
