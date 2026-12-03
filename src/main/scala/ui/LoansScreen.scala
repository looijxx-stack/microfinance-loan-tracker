package ui

import scalafx.Includes.*
import scalafx.scene.layout.{BorderPane, VBox, HBox}
import scalafx.scene.control.*
import scalafx.beans.property.StringProperty
import scalafx.geometry.Insets
import scalafx.collections.ObservableBuffer
import scala.annotation.nowarn
import model.{Borrower, Loan}
import persistence.Repository
import service.LoanService

/** Feature 2: pick a borrower + loan type, disburse a loan, see all
  * loans in a live table.
  */
object LoansScreen:

  private val loanKinds = ObservableBuffer("Micro Loan", "Group Loan", "Emergency Loan")

  // See MainApp.scala for why `handle` is kept (and its deprecation
  // warning intentionally suppressed) instead of switching to `_ => {}`.
  @nowarn("cat=deprecation")
  def apply(service: LoanService, borrowerRepo: Repository[Borrower], loanRepo: Repository[Loan]): BorderPane =
    val borrowerBox = new ComboBox[Borrower](borrowerRepo.items):
      promptText = "Select borrower"

    val kindBox = new ComboBox[String](loanKinds):
      promptText = "Loan type"

    val principalField = new TextField { promptText = "Principal (RM)" }
    val errorLabel = new Label { style = "-fx-text-fill: #d90429;" }

    val table = new TableView[Loan](loanRepo.items):
      columns ++= Seq(
        new TableColumn[Loan, String]:
          text = "Borrower"
          cellValueFactory = p =>
            StringProperty(borrowerRepo.findById(p.value.borrowerId).map(_.name).getOrElse("?"))
          prefWidth = 140
        ,
        new TableColumn[Loan, String]:
          text = "Description"
          cellValueFactory = p => StringProperty(p.value.describe)
          prefWidth = 260
        ,
        new TableColumn[Loan, String]:
          text = "Status"
          cellValueFactory = p => StringProperty(p.value.status.toString)
          prefWidth = 100
      )

    val submitBtn = new Button("Disburse Loan")
    submitBtn.onAction = handle {
      val borrowerId = Option(borrowerBox.value.value).map(_.id).getOrElse("")
      val kind = Option(kindBox.value.value).getOrElse("")
      service.disburseLoan(borrowerId, kind, principalField.text.value) match
        case Left(msg) =>
          errorLabel.text = msg
        case Right(_) =>
          errorLabel.text = ""
          principalField.text = ""
    }

    val form = new HBox(8, borrowerBox, kindBox, principalField, submitBtn):
      padding = Insets(0, 0, 12, 0)

    new BorderPane:
      top = new VBox(8, new Label("Disburse Loan") { style = "-fx-font-size: 18px; -fx-font-weight: bold;" }, form, errorLabel)
      center = table
