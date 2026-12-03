# AI Integration Reflection

## What was AI most useful for?

AI was most useful for turning a rubric checklist into an actual class
architecture before I had written a single line of Scala. Entry #1 is the
clearest example: I gave Claude the specific OOP requirements (inheritance,
subtype and parametric polymorphism, DRY, immutability, exception handling)
and it proposed the abstract `Loan` + three-subclass hierarchy, the generic
`Repository[T]`, and an `Either`-based validation pattern for `LoanService`.
Staring at a rubric with 20 separate criteria is overwhelming; having a
starting architecture that visibly maps onto specific line items (S1-7
through S1-13) turned the assignment from "where do I even start" into
"here's a structure, now I need to understand and build it." I didn't accept
it uncritically — for example, I later changed `DashboardScreen` to take
`borrowerRepo` as an extra parameter myself, which wasn't something AI
suggested — but the initial shape saved real time.

## Where did AI mislead you, hallucinate, or produce wrong Scala / ScalaFX?

Entry #8 is the one I'd point to. Antigravity had rewritten my `onAction`
handlers from `handle { ... }` to `_ => { ... }` to fix a compile error, and
I asked Claude whether that was safe to revert. Claude told me it was
"harmless/cosmetic" and to revert it back to `handle`. When I compiled the
reverted code, sbt printed a real deprecation warning: `handle` has been
deprecated since ScalaFX R19 in favour of exactly the `_ => {}` style
Antigravity had used. Claude was wrong twice in the same back-and-forth —
first dismissing Antigravity's fix without checking it, then only correcting
itself once I pasted the actual compiler output. That was the moment it
stopped being "the AI said so" and became "the compiler is the only source
of truth I trust." The eventual fix (`@nowarn("cat=deprecation")`, keeping
`handle` deliberately so the rubric's own grep check still passes) was a
compromise I only reached because I pushed back with evidence.

## What did YOU do that AI could NOT have done for you?

AI could propose structure, but it couldn't decide what my project actually
needed to say about poverty, lending risk, or which tradeoffs were mine to
own. Entry #12 is a useful contrast to entries #1 and #8: that time it was
Claude, not me, who spotted that the Dashboard's "Active loans" chart was
quietly including two paid-off loans — a real catch I hadn't made myself,
which I said plainly in the log rather than writing it up as if I had. The
overpayment gap, though, I found by actually using my own Repayments screen
— paying RM110 against a RM108 debt with no error — because I was the one
clicking through my own app trying to break it (see the dev log's "honest
weakness answer"). Deciding to *leave* that gap in and document it honestly
as my viva answer, rather than rushing a fix, was also my call. No AI tool
can walk into my viva and explain, under time pressure, why `Repository[T]`
is generic or why `handle` is deliberately kept despite its deprecation
warning — that understanding is something I had to build for myself across
these log entries, not copy from an answer.
