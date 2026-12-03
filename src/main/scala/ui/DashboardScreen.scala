package ui

import scalafx.Includes.*
import scalafx.scene.layout.{BorderPane, VBox, HBox}
import scalafx.scene.control.Label
import scalafx.scene.chart.{BarChart, CategoryAxis, NumberAxis, XYChart}
import scalafx.geometry.Insets
import scalafx.collections.ObservableBuffer
import model.{Borrower, Loan, Repayment}
import persistence.Repository
import service.RiskCalculator

/** Feature 4: risk dashboard. Ranks active loans by risk score using
  * RiskCalculator.rankByRisk (S1-9 parametric polymorphism, second use
  * alongside Repository[T]) and shows portfolio-level totals.
  *
  * Snapshot-based, not live: built once when this screen is navigated
  * to, using .all at that moment. Since MainApp rebuilds this screen
  * fresh every time "Dashboard" is clicked, revisiting it always shows
  * current data anyway — full reactive chart binding wasn't worth the
  * extra complexity for a once-per-visit summary view.
  */
object DashboardScreen:

  // ai-assisted: #10
  // why: needed the ScalaFX BarChart API shape (Series/Data/axes) and
  // how to combine it with the existing RiskCalculator.
  def apply(borrowerRepo: Repository[Borrower], loanRepo: Repository[Loan], repaymentRepo: Repository[Repayment]): BorderPane =
    val loans = loanRepo.all
    val repayments = repaymentRepo.all

    val totalDisbursed = loans.map(_.principalRM).sum
    val totalRepaid = repayments.map(_.amountRM).sum
    val activeLoans = loans.filter(_.status == model.LoanStatus.Active)
    val avgRisk = RiskCalculator.averageRisk(activeLoans)
    val ranked = RiskCalculator.rankByRisk(activeLoans)

    def labelFor(loan: Loan): String =
      val borrowerName = borrowerRepo.findById(loan.borrowerId).map(_.name).getOrElse("?")
      val loanType = loan.describe.takeWhile(_ != ' ') // e.g. "MicroLoan"
      s"$borrowerName: $loanType"

    val series = new XYChart.Series[String, Number]:
      data = ObservableBuffer.from(
        ranked.map(loan => XYChart.Data[String, Number](labelFor(loan), java.lang.Double.valueOf(loan.riskScore * 100)))
      )

    val xAxis = CategoryAxis()
    val yAxis = new NumberAxis:
      label = "Risk score (%)"

    val chart = new BarChart[String, Number](xAxis, yAxis):
      title = "Active loans ranked by risk (highest first)"
      data = series
      legendVisible = false
      prefHeight = 420

    val summary = new HBox(24,
      new Label(f"Total disbursed: RM$totalDisbursed%.2f"),
      new Label(f"Total repaid: RM$totalRepaid%.2f"),
      new Label(f"Average risk: ${avgRisk * 100}%.1f%%")
    )

    new BorderPane:
      top = new VBox(8,
        new Label("Risk Dashboard") { style = "-fx-font-size: 18px; -fx-font-weight: bold;" },
        summary
      ):
        padding = Insets(0, 0, 12, 0)
      center = chart
