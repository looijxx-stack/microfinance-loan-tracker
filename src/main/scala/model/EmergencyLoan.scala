package model

import java.time.LocalDate

/** Fast-disbursed loan with minimal vetting (e.g. medical emergency),
  * so it carries the highest interest and the highest default risk.
  */
final class EmergencyLoan(
    id: String,
    borrowerId: String,
    principalRM: Double,
    issuedOn: LocalDate,
    status: LoanStatus = LoanStatus.Active
) extends Loan(id, borrowerId, principalRM, issuedOn, status):

  override def interestRate: Double = 0.12

  override def describe: String =
    f"EmergencyLoan RM$principalRM%.2f @ ${interestRate * 100}%.0f%% p.a. (fast-track)"

  override def riskScore: Double = math.min(1.0, 0.3 + principalRM / 5000.0 * 0.5)

  override def withStatus(newStatus: LoanStatus): Loan =
    EmergencyLoan(id, borrowerId, principalRM, issuedOn, newStatus)
