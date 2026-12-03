# Microfinance Loan Tracker — SDG 1: No Poverty

A standalone ScalaFX desktop app for community lenders. Registers borrowers,
disburses three distinct loan products, tracks repayments, and visualises
default risk — helping small community lenders serve low-income borrowers
more sustainably (SDG 1: No Poverty).

## Features
1. **Register Borrower** — add/list borrowers with income + dependents.
2. **Disburse Loan** — pick a borrower + loan type (Micro / Group / Emergency),
   each with its own interest rate and risk model (polymorphism in action).
3. **Record Repayment** — log a repayment; loan auto-marks PaidOff once fully repaid.
4. **Risk Dashboard** — ranks active loans by risk score (`RiskCalculator.rankByRisk`).

## Setup & Run
Requirements: JDK 21, sbt 1.9+.

```bash
sbt clean compile   # should exit 0 with zero -Wunused warnings
sbt run              # launches the app window
```

Data is saved automatically to CSV files under `data/` (created on first
run) — registering a borrower, disbursing a loan, or logging a repayment
persists immediately, and everything reloads on the next `sbt run`.

## Project structure
See `docs/UML.png` for the class diagram. Source is organised as:
- `model/` — Borrower, Loan hierarchy (MicroLoan/GroupLoan/EmergencyLoan), Repayment
- `persistence/` — generic `Repository[T]`, `CsvStore`
- `service/` — `LoanService` (validation), `RiskCalculator`
- `ui/` — `MainApp` + four screens

## AI use summary
Built under PRG2104 Tier C (AI-Integrated) policy. AI (Claude) was used for
architecture design, ScalaFX idiom lookups, and iterative debugging.
Full log: `ai/interaction_log.md`. Signed declaration: `ai/declaration.md`.
AI-assisted code blocks are tagged `// ai-assisted: #N` in source, matching
the entry number in the interaction log.

## Third-party code / assets
None beyond the declared library dependencies (ScalaFX 21, JavaFX 21) — see
`docs/citations.md`.
