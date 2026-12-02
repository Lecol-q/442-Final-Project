# Test and Coverage Baseline

**Starting baseline:** 14 tests passed with 0 failures, errors, or skips; 30% instruction
coverage and 20% branch coverage (`./mvnw -B clean verify`, 2026-12-02).

Recorded: 2026-12-02

## Test results

Command:

```bash
./mvnw -B clean verify
```

- **Build:** Success
- **Tests run:** 14
- **Failures:** 0
- **Errors:** 0
- **Skipped:** 0
- **Classes analyzed by JaCoCo:** 146

All unit test classes passed with no failures or errors.

## JaCoCo coverage

Report: `target/site/jacoco/index.html`

| Metric | Covered | Missed | Total | Coverage |
|---|---:|---:|---:|---:|
| Instructions | 10,800 | 24,627 | 35,427 | 30% |
| Branches | 665 | 2,563 | 3,228 | 20% |
| Lines | 1,846 | 4,210 | 6,056 | 30% |
| Methods | 428 | 740 | 1,168 | 36% |
| Classes | 96 | 50 | 146 | 66% |

## Package observations

- Best instruction coverage:
  - `util`: 83%
  - `world`: 74%
  - `effect`: 60%
- Lowest instruction coverage:
  - `app`: 0%
  - `ui`: 0%
  - `ui.audio`: 0%
- The untested UI and application packages account for a large share of the missed coverage.
- The baseline should be treated as the starting point for future test and mutation improvements.

## PIT mutation-testing baseline

PIT 1.30.1 was run against `CombatResolver` only, using `CombatResolverTest`:

```bash
./mvnw -B org.pitest:pitest-maven:mutationCoverage \
  -DtargetClasses=edu.towson.cosc442.halls7800.combat.CombatResolver \
  -DtargetTests=edu.towson.cosc442.halls7800.combat.CombatResolverTest
```

| Scope | Lines covered | Mutations generated | Killed | Survived | No coverage | Mutation coverage | Test strength |
|---|---:|---:|---:|---:|---:|---:|---:|
| `CombatResolver` | 20/30 (67%) | 35 | 14 | 12 | 9 | 40% | 54% |

This is a focused diagnostic, not a whole-project score or quality gate. The result shows the one
existing combat test misses many meaningful variations and leaves other mutated lines unexecuted.
Review the individual PIT report before treating any survivor as a test gap; some mutations may
be equivalent. The CI workflow now preserves this report for review.

## Task 5 follow-up: combat reliability

The PIT findings informed a focused expansion of `CombatResolverTest` from 1 to 15 cases. Tests
now cover hit-chance bounds, misses, blindness and stun modifiers, critical and armor behavior,
sleeping targets, immunity, fully and partially absorbed hits, on-hit chance boundaries, resisted
effects, and lethal damage. The full suite now has 28 tests.

After the changes, `./mvnw -B clean verify` passed with 28 tests, no failures, errors, or skips.
The updated JaCoCo totals are:

| Metric | Covered | Missed | Total | Coverage |
|---|---:|---:|---:|---:|
| Instructions | 10,972 | 24,455 | 35,427 | 31% |
| Branches | 708 | 2,520 | 3,228 | 22% |
| Lines | 1,872 | 4,184 | 6,056 | 31% |
| Methods | 433 | 735 | 1,168 | 37% |
| Classes | 96 | 50 | 146 | 66% |

Combat package instruction coverage increased from 35% to 45% (296/663 instructions).

The same focused PIT command generated 35 mutations: 35 killed, 0 survived, and 0 with no
coverage. Mutated-line coverage was 28/30 (93%), and test strength was 100%. This is evidence
that the expanded tests detect PIT's current mutations, not proof that all combat behavior is
correct; the report remains scoped to `CombatResolver`, and the 2 uncovered lines did not produce
mutations in this run.

## Task 6 defect-resolution follow-up

Added regression cases for the reported full-pack purchase loss, stacked requirements pages, and
snare-consumed turns omitted from run recordings. The full suite now has 32 tests.

`./mvnw -B clean verify` passed with 32 tests, no failures, errors, or skips. The current JaCoCo
totals are:

| Metric | Covered | Missed | Total | Coverage |
|---|---:|---:|---:|---:|
| Instructions | 11,982 | 23,446 | 35,428 | 34% |
| Branches | 753 | 2,475 | 3,228 | 23% |
| Lines | 2,071 | 3,986 | 6,057 | 34% |
| Methods | 486 | 682 | 1,168 | 42% |
| Classes | 106 | 40 | 146 | 73% |

Instruction coverage is 32% in `engine` and 36% in `quest`. The focused `CombatResolver` PIT
analysis remains 35/35 mutants killed, with no survivors or mutations without test coverage.
This PIT scope does not evaluate the persistence, shop, or quest fixes.

## Task 7 feature follow-up

Added 12 focused tests for throwable potions, potion-throw replay, and the flavor-only Ada Easter
egg. The full suite now has 44 tests.

`./mvnw -B clean verify` passed with 44 tests, no failures, errors, or skips. JaCoCo analyzed 147
classes; the updated totals are:

| Metric | Covered | Missed | Total | Coverage |
|---|---:|---:|---:|---:|
| Instructions | 12,987 | 22,672 | 35,659 | 36% |
| Branches | 884 | 2,375 | 3,259 | 27% |
| Lines | 2,277 | 3,824 | 6,101 | 37% |
| Methods | 531 | 643 | 1,174 | 45% |
| Classes | 107 | 40 | 147 | 73% |

`ThrowCommand` has 80% instruction coverage (296/370) and 73% branch coverage (36/49). The
feature uses no new random calls; a same-seed command replay regression verifies identical potion
effects and inventory consumption. See [FEATURES.md](FEATURES.md) and
[issue #8](https://github.com/Lecol-q/442-Final-Project/issues/8) for the implementation decisions
and acceptance context.

## Task 8 final software-quality reassessment

The final comparison uses the inherited baseline recorded above and a fresh run of
`./mvnw -B clean verify` on 2026-12-02. The final build passed all 44 tests with no failures,
errors, or skips; JaCoCo analyzed 147 classes and the configured coverage checks passed.

| Metric | Inherited baseline | Final | Change |
|---|---:|---:|---:|
| Tests | 14 | 44 | +30 |
| Instructions | 30% (10,800/35,427) | 36% (12,987/35,659) | +6 percentage points |
| Branches | 20% (665/3,228) | 27% (884/3,259) | +7 percentage points |
| Lines | 30% (1,846/6,056) | 37% (2,277/6,101) | +7 percentage points |
| Methods | 36% (428/1,168) | 45% (531/1,174) | +9 percentage points |
| Classes | 66% (96/146) | 73% (107/147) | +7 percentage points |

The focused PIT comparison uses the same `CombatResolver` target and test class. The initial run
generated 35 mutants: 14 killed, 12 survived, and 9 had no coverage (40% mutation coverage,
54% test strength; 20/30 lines covered). The final run again generated 35 mutants: all 35 were
killed, with no survivors or mutants without coverage (100% mutation coverage and test strength;
28/30 lines covered). This demonstrates stronger tests for the current mutation set in this
single class; it is not a project-wide mutation score or proof of defect-free behavior.

### Improvements supported by evidence

- The expanded combat tests improved the focused PIT result from 14 to 35 killed mutants and
  added cases for damage boundaries, resistance, immunity, and on-hit effects.
- Regression tests now protect the reported shop purchase and stacked quest-item defects, and
  verify that turns consumed while stunned are included in run recordings.
- The final feature adds tests for throwable potion effects and replay determinism, plus a test
  that the Ada Easter egg does not consume a turn.
- Package instruction coverage improved from the inherited baseline in `combat` (35% to 44%),
  `engine` (30% to 38%), and `quest` (21% to 36%). These gains align with the focused work rather
  than indicating uniform coverage across the application.

### Remaining risks and recommended next work

- Overall coverage remains modest: 36% of instructions and 27% of branches are covered. The
  `app`, `ui`, and `ui.audio` packages remain at 0% instruction coverage; consider testable
  boundaries and focused integration tests before increasing the global coverage gate.
- Persistence remains a high-risk gap: `persist` is at 23% instruction and 14% branch coverage,
  unchanged in instruction coverage from the inherited baseline. There is still no `SaveStore`
  test, and the replay test does not compare the complete saved game state.
- The save/continue defect's matching cause was fixed and regression-tested, but the original
  seed-61 report could not be replayed end to end because its full action history is unavailable.
  Keep [issue #4](https://github.com/Lecol-q/442-Final-Project/issues/4) open until a full-state
  reproduction can verify it.
- The guardian trapdoor report remains unreproduced and unfixed. Reproduce seed 4 and test that
  an active guardian prevents descent while ordinary trapdoors still work; see
  [issue #5](https://github.com/Lecol-q/442-Final-Project/issues/5).
- The 100% focused PIT result covers only the 35 mutations generated for `CombatResolver`.
  Mutation analysis has not been broadened to persistence, quest transactions, or the full
  application.

Coverage and mutation results describe tested execution and sensitivity to a selected set of
mutations, not user-perceived quality by themselves. Continue to prioritize reproducible
correctness risks, full save/replay state verification, and meaningful tests in currently
untested areas over raising percentages alone.
