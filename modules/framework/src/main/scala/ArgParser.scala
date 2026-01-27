package org.polyvariant.macropad4s

import cats.effect.IO
import cats.effect.syntax._
import cats.syntax.all._
import os._

object ArgParser {
  val defaultPath = "/dev/input/event11"

  val usage: String =
    "Usage: macropad4s [DEVICE_PATH | VENDOR_ID PRODUCT_ID]\n" +
      "  DEVICE_PATH: e.g., /dev/input/event11\n" +
      "  VENDOR_ID PRODUCT_ID: hex strings like 514c 8851\n" +
      "  -h, --help: show this help"

  private def findDevicePath(vendor: String, product: String): IO[String] = {
    val dir = os.Path("/dev/input", os.pwd)
    val eventsFiles =
      os.list(dir).filter(p => p.toString.contains("event")).toList

    val device = eventsFiles
      .traverse { path =>
        readDeviceProperties(path).tupleLeft(path)
      }
      .map(_.find((_, content) => deviceMatchesIds(vendor, product)(content)))
    device.flatMap {
      case Some((path, _)) =>
        println(s"Device found $path")
        IO.pure(path.toString)
      case None =>
        IO.raiseError(
          new RuntimeException(
            s"No device found for vendor $vendor and product $product"
          )
        )
    }
  }

  private def readDeviceProperties(ev: os.Path): IO[String] =
    IO.blocking(
      os.proc("udevadm", "info", "-q", "property", "-n", ev).call().toString
    )

  private def deviceMatchesIds(
      vendorId: String,
      productId: String
  )(out: String): Boolean =
    out.contains(s"ID_VENDOR_ID=$vendorId") &&
      out.contains(s"ID_MODEL_ID=$productId")

  def parse(args: List[String]): IO[Either[String, String]] = args match {
    case Nil                       => IO.pure(Right(defaultPath))
    case "-h" :: _ | "--help" :: _ => IO.pure(Left(usage))
    case path :: Nil if path.startsWith("/dev/input") => IO.pure(Right(path))
    case vendor :: product :: Nil =>
      println(s"looking up $vendor $product")
      findDevicePath(vendor, product).map(Right(_))
    case _ =>
      IO.raiseError(
        new IllegalArgumentException(
          "Invalid arguments. Use device path or vendor and product IDs."
        )
      )
  }
}
