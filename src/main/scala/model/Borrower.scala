package model

/** A person who can receive loans from the community lender.
  * Plain immutable case class — no reassignable fields, no mutable state (S1-11).
  */
final case class Borrower(
    id: String,
    name: String,
    monthlyIncomeRM: Double,
    dependents: Int
) extends Identifiable:

  // ai-assisted: #6
  // why: needed a way to make ComboBox[Borrower] show names without
  // writing a custom StringConverter/cellFactory.
  // JavaFX ComboBox/ListView call .toString() on items when no custom
  // StringConverter/cellFactory is supplied — overriding it here is a
  // deliberate shortcut so the Loans screen's borrower dropdown "just
  // works" without extra UI code. Tradeoff: this means toString() is no
  // longer useful for debugging/logging a full Borrower. If that's ever
  // needed, the right fix is a StringConverter on the ComboBox instead
  // of overriding toString — worth knowing as the "what would you do
  // differently" answer for viva.
  override def toString: String = name
