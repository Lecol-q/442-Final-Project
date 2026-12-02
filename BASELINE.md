# Test and Coverage Baseline

Recorded: 2026-12-02

## Test results

Command:

```bash
./mvnw test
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
| Instructions | 11,627 | 24,866 | 36,493 | 31% |
| Branches | 665 | 2,563 | 3,228 | 20% |
| Lines | 2,032 | 4,212 | 6,244 | 33% |
| Methods | 428 | 740 | 1,168 | 37% |
| Classes | 96 | 50 | 146 | 66% |

## Package observations

- Best instruction coverage:
  - `util`: 84%
  - `world`: 73%
  - `effect`: 64%
- Lowest instruction coverage:
  - `app`: 0%
  - `ui`: 0%
  - `ui.audio`: 0%
- The untested UI and application packages account for a large share of the missed coverage.
- The baseline should be treated as the starting point for future test and mutation improvements.