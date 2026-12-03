package persistence

import scala.util.Try

/** Contract for converting one domain entity to/from a single CSV row.
  * Implemented once per entity type (see CsvCodecs.scala) so
  * Repository[T] can gain generic save/load without knowing anything
  * about Borrower/Loan/Repayment specifically — same DRY + parametric
  * polymorphism spirit as the rest of the persistence layer (S1-9, S1-13).
  */
trait CsvPersistable[T]:
  def toCsvRow(item: T): String
  def fromCsvRow(row: String): Try[T]
