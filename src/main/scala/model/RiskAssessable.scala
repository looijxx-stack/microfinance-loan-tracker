package model

/** Mixed into every Loan subtype so DashboardScreen (and RiskCalculator)
  * can rank risk polymorphically without ever checking "is this a
  * MicroLoan or a GroupLoan?" — each subclass decides its own score.
  * riskScore is in the range 0.0 (safest) .. 1.0 (highest risk).
  */
trait RiskAssessable:
  def riskScore: Double
