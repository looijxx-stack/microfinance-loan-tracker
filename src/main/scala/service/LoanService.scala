package service

import model.*
import persistence.Repository
import java.time.LocalDate
import java.util.UUID

/** Coordinates the three repositories and enforces business rules that
  * don't belong on any single immutable model class. Every public
  * method returns Either[String, T]: Left is a friendly message the
  * UI can show directly, Right is the created/updated record. Nothing
  * here ever throws — that's what keeps S1-18 (graceful invalid input)
  * true across all three screens with one shared pattern.
  */
class LoanService(
    borrowers: Repository[Borrower],
    loans: Repository[Loan],
    repayments: Repository[Repayment]
):

  def registerBorrower(
      name: String,
      incomeText: String,
      dependentsText: String
  ): Either[String, Borrower] =
    for
      _ <- Either.cond(name.trim.nonEmpty, (), "Borrower name cannot be empty.")
      income <- incomeText.toDoubleOption.toRight("Monthly income must be a number.")
      _ <- Either.cond(income >= 0, (), "Income cannot be negative.")
      dependents <- dependentsText.toIntOption.toRight("Dependents must be a whole number.")
      _ <- Either.cond(dependents >= 0, (), "Dependents cannot be negative.")
    yield
      val b = Borrower(shortId(), name.trim, income, dependents)
      borrowers.add(b)
      b

  def disburseLoan(
      borrowerId: String,
      kind: String,
      principalText: String
  ): Either[String, Loan] =
    for
      _ <- Either.cond(borrowers.findById(borrowerId).isDefined, (), "Select a valid borrower first.")
      principal <- principalText.toDoubleOption.toRight("Principal must be a number.")
      _ <- Either.cond(principal > 0, (), "Principal must be greater than zero.")
    yield
      val id = shortId()
      // ai-assisted: #4
      // why: wasn't sure of the cleanest Scala 3 idiom to build a
      // concrete subclass from a String selector without a big if/else.
      val loan: Loan = kind match
        case "Group Loan"     => GroupLoan(id, borrowerId, principal, LocalDate.now())
        case "Emergency Loan" => EmergencyLoan(id, borrowerId, principal, LocalDate.now())
        case _                => MicroLoan(id, borrowerId, principal, LocalDate.now())
      loans.add(loan)
      loan

  def recordRepayment(loanId: String, amountText: String): Either[String, Repayment] =
    for
      loan <- loans.findById(loanId).toRight("Select a valid loan first.")
      amount <- amountText.toDoubleOption.toRight("Amount must be a number.")
      _ <- Either.cond(amount > 0, (), "Amount must be greater than zero.")
    yield
      val r = Repayment(shortId(), loanId, amount, LocalDate.now())
      repayments.add(r)
      val paidSoFar = repayments.all.filter(_.loanId == loanId).map(_.amountRM).sum
      if paidSoFar >= loan.totalRepayableRM then
        loans.update(loan.withStatus(LoanStatus.PaidOff))
      r

  private def shortId(): String = UUID.randomUUID().toString.take(8)
