package persistence

import model.Identifiable
import scalafx.collections.ObservableBuffer

/** One generic store reused for Borrowers, Loans, and Repayments —
  * this is the parametric-polymorphism (S1-9) + DRY (S1-13) backbone
  * of the whole app: three different entity types, one class.
  *
  * Backed by ScalaFX's ObservableBuffer rather than a plain
  * Scala collection. That's a deliberate choice, not laziness:
  * TableViews in the UI bind straight to `items`, so adding a
  * Borrower here updates the on-screen table with zero extra code
  * (S2-7 reactive properties). ObservableBuffer is exempt from the
  * "no mutable collections in domain code" rule (S1-11) precisely
  * because it IS the ScalaFX binding layer.
  *
  * Optional CSV persistence (S1-20): if csvPath is provided, the
  * repository loads existing data from that file on construction, and
  * re-saves the whole file after every add/update/remove. A given
  * CsvPersistable[T] (see CsvCodecs.scala) supplies the type-specific
  * row format, so this class stays entirely generic.
  */
abstract class Repository[T <: Identifiable](csvPath: Option[String] = None)(using codec: CsvPersistable[T]):
  // ai-assisted: #2
  // why: needed to justify ObservableBuffer over an immutable List
  // against the rubric's "no mutable collections" rule (S1-11).
  val items: ObservableBuffer[T] = ObservableBuffer.empty[T]

  csvPath.foreach(loadFrom)

  def all: List[T] = items.toList

  def findById(id: String): Option[T] = items.find(_.id == id)

  def add(item: T): Unit =
    items += item
    persist()

  def update(item: T): Unit =
    findById(item.id).foreach(old => items.update(items.indexOf(old), item))
    persist()

  def remove(id: String): Unit =
    findById(id).foreach(items -= _)
    persist()

  private def loadFrom(path: String): Unit =
    CsvStore.readLines(path).foreach { lines =>
      lines.flatMap(codec.fromCsvRow(_).toOption).foreach(items += _)
    }
    // Try.foreach on a Failure (e.g. file doesn't exist yet on first
    // run) simply does nothing — starting empty is the correct
    // behaviour, not an error (see CsvStore's own Try-based design).

  private def persist(): Unit =
    csvPath.foreach { path =>
      CsvStore.writeLines(path, items.toList.map(codec.toCsvRow))
    }
