package ui

import scalafx.Includes.*
import scalafx.scene.layout.{BorderPane, VBox, HBox}
import scalafx.scene.control.{Button, Label, TextField, TableView, TableColumn}
import scalafx.beans.property.StringProperty
import scalafx.geometry.Insets
import scala.annotation.nowarn
import model.Borrower
import persistence.Repository
import service.LoanService

/** Feature 1: register a borrower, see all borrowers in a live table.
  * "Live" because the table binds directly to repo.items
  * (ObservableBuffer) — no manual refresh call needed anywhere here.
  */
object BorrowersScreen:

  // See MainApp.scala for why `handle` is kept (and its deprecation
  // warning intentionally suppressed) instead of switching to `_ => {}`.
  @nowarn("cat=deprecation")
  def apply(service: LoanService, repo: Repository[Borrower]): BorderPane =
    val nameField       = new TextField { promptText = "Full name" }
    val incomeField      = new TextField { promptText = "Monthly income (RM)" }
    val dependentsField  = new TextField { promptText = "Dependents" }
    val errorLabel       = new Label { style = "-fx-text-fill: #d90429;" }

    val table = new TableView[Borrower](repo.items):
      columns ++= Seq(
        new TableColumn[Borrower, String]:
          text = "Name"
          cellValueFactory = p => StringProperty(p.value.name)
          prefWidth = 180
        ,
        new TableColumn[Borrower, String]:
          text = "Income (RM)"
          cellValueFactory = p => StringProperty(f"${p.value.monthlyIncomeRM}%.2f")
          prefWidth = 120
        ,
        new TableColumn[Borrower, String]:
          text = "Dependents"
          cellValueFactory = p => StringProperty(p.value.dependents.toString)
          prefWidth = 100
      )

    val submitBtn = new Button("Register Borrower")
    submitBtn.onAction = handle {
      service.registerBorrower(nameField.text.value, incomeField.text.value, dependentsField.text.value) match
        case Left(msg) =>
          errorLabel.text = msg
        case Right(_) =>
          errorLabel.text = ""
          nameField.text = ""
          incomeField.text = ""
          dependentsField.text = ""
    }

    val form = new HBox(8, nameField, incomeField, dependentsField, submitBtn):
      padding = Insets(0, 0, 12, 0)

    new BorderPane:
      top = new VBox(8, new Label("Register Borrower") { style = "-fx-font-size: 18px; -fx-font-weight: bold;" }, form, errorLabel)
      center = table
