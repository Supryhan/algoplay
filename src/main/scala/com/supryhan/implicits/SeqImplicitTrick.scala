package com.supryhan.implicits

object SeqImplicitTrick extends App {

  implicit val seq = Seq("a", "b", "c")

  def log(str: String): Unit = println(str)

  log(10) // Exception in thread "main" java.lang.IndexOutOfBoundsException: 10

}
