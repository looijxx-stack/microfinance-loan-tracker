# Personal Reflection

## OOP Concepts Applied

Building the Microfinance Loan Tracker gave me a much more concrete feel
for OOP than the lecture slides did on their own. The clearest example is
the `Loan` hierarchy: an abstract `Loan` class with three subclasses
(`MicroLoan`, `GroupLoan`, `EmergencyLoan`), each overriding `interestRate`,
`describe`, and `riskScore` differently. Seeing the same `disburseLoan` call
in `LoanService` produce three genuinely different objects, and the UI
render three different descriptions and risk bars without ever checking
"which subtype is this," made subtype polymorphism click in a way that
felt real rather than theoretical. The generic `Repository[T]` was the
other big one — one class reused for `Borrower`, `Loan`, and `Repayment`,
parameterised over anything that extends `Identifiable`. Writing the CSV
persistence layer later, using a `CsvPersistable[T]` typeclass so
`Repository[T]` never needs to know how to serialise any specific type,
reinforced how far one well-designed generic abstraction can go instead of
writing three near-identical save/load methods.

## Problems Faced

The hardest part for me wasn't the OOP design itself — it was debugging
code that AI had written or modified that I didn't fully understand at
first. Early on, Antigravity changed my ScalaFX event handlers from
`handle { ... }` to `_ => { ... }` to fix a compile error, and when I asked
Claude about it, I got told to just revert it back without either of us
actually checking why Antigravity made that change. It wasn't until I ran
`sbt clean compile` myself and read the actual warning — `handle` is
deprecated since ScalaFX R19 — that the real picture came together. That
pattern repeated a few times: a `build.sbt` syntax error, an ambiguous
`BarChart.data` overload, a chart quietly including paid-off loans it
shouldn't have. None of these were things I could just accept on faith;
I had to actually read the compiler output, or in the last case actually
click through my own app, before I understood what was really happening.
It was slower than just trusting the first answer, but it's also the only
way I can now explain any of this code with confidence.

## Strengths and Weaknesses

What I'm most proud of is that all four required features — Borrowers,
Loans, Repayments, and the Dashboard — work end-to-end, not just in
isolation but wired together correctly: disbursing a loan updates the
Loans table live, logging a repayment can flip a loan to PaidOff, and the
Dashboard reflects real risk scores computed from the same domain objects
everywhere else. Getting that consistency across four screens, three
repositories, and a generic persistence layer to actually hang together
was harder than any single feature on its own.

My clearest weakness is one I found myself, by using my own app rather
than reading my own code: `LoanService.recordRepayment` doesn't check for
overpayment, so paying more than a loan's remaining balance is silently
accepted with no error and no credit. I chose to leave this in and
document it honestly rather than patch it late, because I can explain
exactly why it's wrong and exactly how I'd fix it (one more guard clause
in the existing `Either`-based validation chain), and I'd rather show that
understanding than hide the gap.
