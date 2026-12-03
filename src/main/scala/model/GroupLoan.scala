package model

import java.time.LocalDate

/** Loan backed by a borrowing circle (shared liability), so it carries
  * a lower interest rate and lower default risk than an individual loan.
  */
final class GroupLoan(
    id: String,
    borrowerId: String,
    principalRM: Double,
    issuedOn: LocalDate,
    status: LoanStatus = LoanStatus.Active
) extends Loan(id, borrowerId, principalRM, issuedOn, status):

  override def interestRate: Double = 0.05

  override def describe: String =
    f"GroupLoan RM$principalRM%.2f @ ${interestRate * 100}%.0f%% p.a. (shared liability)"

  // Shared liability halves the effective risk versus a MicroLoan.
  override def riskScore: Double = math.min(1.0, principalRM / 5000.0 * 0.2)

  override def withStatus(newStatus: LoanStatus): Loan =
    GroupLoan(id, borrowerId, principalRM, issuedOn, newStatus)
