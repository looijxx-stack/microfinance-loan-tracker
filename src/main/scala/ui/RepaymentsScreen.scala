package ui

import scalafx.Includes.*
import scalafx.scene.layout.{BorderPane, VBox, HBox}
import scalafx.scene.control.*
import scalafx.beans.property.StringProperty
import scalafx.geometry.Insets
import scala.annotation.nowarn
import model.{Loan, Repayment}
import persistence.Repository
import service.LoanService

/** Feature 3: log a repayment against a loan, see all repayments in a
  * live table. When a loan's total is fully repaid, LoanService flips
  * its status to PaidOff automatically (see LoanService.recordRepayment) —
  * this screen doesn't need to know that logic, it just re-reads
  * loanRepo.items, which updates the moment the status changes.
  */
object RepaymentsScreen:

  // See MainApp.scala for why `handle` is kept (and its deprecation
  // warning intentionally suppressed) instead of switching to `_ => {}`.
  @nowarn("cat=deprecation")
  def apply(service: LoanService, loanRepo: Repository[Loan], repaymentRepo: Repository[Repayment]): BorderPane =
    val loanBox = new ComboBox[Loan](loanRepo.items):
      promptText = "Select loan"

    val amountField = new TextField { promptText = "Amount (RM)" }
    val errorLabel = new Label { style = "-fx-text-fill: #d90429;" }

    val table = new TableView[Repayment](repaymentRepo.items):
      columns ++= Seq(
        new TableColumn[Repayment, String]:
          text = "Loan"
          cellValueFactory = p =>
            StringProperty(loanRepo.findById(p.value.loanId).map(_.describe).getOrElse("?"))
          prefWidth = 300
        ,
        new TableColumn[Repayment, String]:
          text = "Amount (RM)"
          cellValueFactory = p => StringProperty(f"${p.value.amountRM}%.2f")
          prefWidth = 120
        ,
        new TableColumn[Repayment, String]:
          text = "Paid On"
          cellValueFactory = p => StringProperty(p.value.paidOn.toString)
          prefWidth = 120
      )

    val submitBtn = new Button("Log Repayment")
    submitBtn.onAction = handle {
      val loanId = Option(loanBox.value.value).map(_.id).getOrElse("")
      service.recordRepayment(loanId, amountField.text.value) match
        case Left(msg) =>
          errorLabel.text = msg
        case Right(_) =>
          errorLabel.text = ""
          amountField.text = ""
    }

    val form = new HBox(8, loanBox, amountField, submitBtn):
      padding = Insets(0, 0, 12, 0)

    new BorderPane:
      top = new VBox(8, new Label("Log Repayment") { style = "-fx-font-size: 18px; -fx-font-weight: bold;" }, form, errorLabel)
      center = table
