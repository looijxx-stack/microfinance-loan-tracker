package model

import java.time.LocalDate

/** A single repayment made against a loan. Immutable — once logged,
  * a repayment is never edited, only ever added (matches how a real
  * lender's ledger works: you don't rewrite history, you append to it).
  */
final case class Repayment(
    id: String,
    loanId: String,
    amountRM: Double,
    paidOn: LocalDate
) extends Identifiable
