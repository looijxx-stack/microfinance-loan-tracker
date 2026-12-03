package model

import java.time.LocalDate

/** Standard small individual loan. Baseline interest, baseline risk. */
final class MicroLoan(
    id: String,
    borrowerId: String,
    principalRM: Double,
    issuedOn: LocalDate,
    status: LoanStatus = LoanStatus.Active
) extends Loan(id, borrowerId, principalRM, issuedOn, status):

  override def interestRate: Double = 0.08

  override def describe: String =
    f"MicroLoan RM$principalRM%.2f @ ${interestRate * 100}%.0f%% p.a."

  // Risk grows with principal size relative to a RM5,000 baseline;
  // capped at 1.0 so the dashboard bar never overflows.
  override def riskScore: Double = math.min(1.0, principalRM / 5000.0 * 0.4)

  override def withStatus(newStatus: LoanStatus): Loan =
    MicroLoan(id, borrowerId, principalRM, issuedOn, newStatus)
