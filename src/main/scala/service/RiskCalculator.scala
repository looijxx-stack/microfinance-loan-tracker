package service

import model.RiskAssessable

/** Ranks any collection of risk-assessable items. Written generically
  * against RiskAssessable rather than against Loan specifically, so
  * it would work unchanged if Borrowers ever got their own risk score
  * too — a second, independent demonstration of parametric
  * polymorphism alongside Repository[T] (S1-9).
  */
object RiskCalculator:

  def rankByRisk[T <: RiskAssessable](items: List[T]): List[T] =
    items.sortBy(_.riskScore)(Ordering[Double].reverse)

  def averageRisk[T <: RiskAssessable](items: List[T]): Double =
    if items.isEmpty then 0.0 else items.map(_.riskScore).sum / items.size
