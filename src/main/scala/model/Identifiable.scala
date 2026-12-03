package model

/** Common contract for any entity that can be stored in a generic
  * Repository[T]. Extracted into its own trait so Repository doesn't
  * need to know about Borrower / Loan / Repayment specifically —
  * that's what keeps Repository[T] genuinely reusable (see S1-9, S1-13
  * in the rubric).
  */
trait Identifiable:
  def id: String
