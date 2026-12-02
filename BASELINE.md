# Test and Coverage Baseline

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
