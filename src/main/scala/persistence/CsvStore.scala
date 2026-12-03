package persistence

import scala.io.Source
import scala.util.{Try, Using}
import java.io.PrintWriter

/** Small CSV read/write helper shared by every repository loader
  * (S1-13 DRY — one place does file IO, not three). Every operation
  * is wrapped in Try/Using (S1-12) so a missing or corrupt file on
  * first run never crashes the app; callers just get a Failure they
  * can fall back on (see Repository.scala's loadFrom, which does
  * exactly that).
  */
object CsvStore:

  def readLines(path: String): Try[List[String]] =
    Using(Source.fromFile(path)) { src =>
      src.getLines().toList.filter(_.trim.nonEmpty)
    }

  def writeLines(path: String, lines: List[String]): Try[Unit] =
    Try {
      val file = new java.io.File(path)
      Option(file.getParentFile).foreach(_.mkdirs())
    }.flatMap { _ =>
      Using(new PrintWriter(path)) { pw =>
        lines.foreach(pw.println)
      }
    }
