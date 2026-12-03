package model

import java.time.LocalDate

/** Abstract base for every loan product the lender offers. Concrete
  * subclasses (MicroLoan, GroupLoan, EmergencyLoan) each supply their
  * own interest rate, risk score and description — this is where
  * inheritance (S1-7) and subtype polymorphism (S1-8) live.
  *
  * Status changes are modelled functionally: `withStatus` returns a
  * *new* Loan of the same concrete subtype rather than mutating a
  * field in place. That keeps the whole domain model free of mutable
  * state (S1-11)
  * while still letting LoanService update a loan's lifecycle.
  */
abstract class Loan(
    val id: String,
    val borrowerId: String,
    val principalRM: Double,
    val issuedOn: LocalDate,
    val status: LoanStatus
) extends Identifiable
    with RiskAssessable:

  /** Annual interest rate as a fraction, e.g. 0.08 = 8%. */
  def interestRate: Double

  /** One-line human description, used in the Loans table. */
  def describe: String

  /** Returns a copy of this loan with a different status. Each subclass
    * implements this so it can rebuild itself with the right type.
    */
  def withStatus(newStatus: LoanStatus): Loan

  def totalRepayableRM: Double = principalRM * (1 + interestRate)

  // Same shortcut as Borrower.toString — lets ComboBox[Loan] render a
  // readable label with zero extra UI code. See Borrower.scala for the
  // tradeoff this makes (toString stops being useful for raw debugging).
  override def toString: String = s"$describe [${status}]"
