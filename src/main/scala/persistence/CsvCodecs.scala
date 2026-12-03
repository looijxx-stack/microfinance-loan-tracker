package persistence

import model.*
import scala.util.Try
import java.time.LocalDate

/** One CsvPersistable instance per entity type. Kept in a single file
  * so the mapping between a domain type and its CSV shape is easy to
  * find in one place, rather than scattered across the codebase.
  */
object CsvCodecs:

  given CsvPersistable[Borrower] with
    def toCsvRow(b: Borrower): String =
      s"${b.id},${b.name},${b.monthlyIncomeRM},${b.dependents}"

    def fromCsvRow(row: String): Try[Borrower] = Try {
      val cols = row.split(",", -1)
      Borrower(cols(0), cols(1), cols(2).toDouble, cols(3).toInt)
    }

  // Loan is abstract with three subclasses, so its CSV row needs a
  // "kind" column to know which concrete class to rebuild on load —
  // this is the one place polymorphism and persistence meet directly.
  given CsvPersistable[Loan] with
    def toCsvRow(l: Loan): String =
      val kind = l match
        case _: MicroLoan     => "Micro"
        case _: GroupLoan     => "Group"
        case _: EmergencyLoan => "Emergency"
      s"${l.id},${l.borrowerId},$kind,${l.principalRM},${l.issuedOn},${l.status}"

    def fromCsvRow(row: String): Try[Loan] = Try {
      val cols = row.split(",", -1)
      val id = cols(0)
      val borrowerId = cols(1)
      val kind = cols(2)
      val principal = cols(3).toDouble
      val issuedOn = LocalDate.parse(cols(4))
      val status = LoanStatus.valueOf(cols(5))
      kind match
        case "Group"     => GroupLoan(id, borrowerId, principal, issuedOn, status)
        case "Emergency" => EmergencyLoan(id, borrowerId, principal, issuedOn, status)
        case _           => MicroLoan(id, borrowerId, principal, issuedOn, status)
    }

  given CsvPersistable[Repayment] with
    def toCsvRow(r: Repayment): String =
      s"${r.id},${r.loanId},${r.amountRM},${r.paidOn}"

    def fromCsvRow(row: String): Try[Repayment] = Try {
      val cols = row.split(",", -1)
      Repayment(cols(0), cols(1), cols(2).toDouble, LocalDate.parse(cols(3)))
    }
