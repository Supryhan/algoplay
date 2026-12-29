package com.supryhan.problemslab.leetcode

import cats.data.OptionT

import scala.annotation.tailrec

object TwentyOneListTasks extends App {

  /**
   * Task Description:
   * The objective of this Scala program is to demonstrate a simple text compression and decompression technique using
   * run-length encoding (RLE). The program contains two primary methods: 'pack' and 'unpack'.
   *
   * - The 'pack' method takes a List of elements and returns a List of tuples. Each tuple contains an element from
   * the input list and the count of its consecutive occurrences.
   * For example, the input "aabbbca" as a List would be transformed into List(('a', 2), ('b', 3), ('c', 1), ('a', 1)).
   *
   * - The 'unpack' method performs the reverse operation. It takes a List of tuples where each tuple consists of
   * an element and a count. It returns a List of the original elements reconstructed from the counts.
   * For instance, converting List(('a', 2), ('b', 3), ('c', 1), ('a', 1)) back into "aabbbca".
   *
   * This functionality is useful for applications requiring basic data compression and decompression techniques.
   */
  def packFoldLeft[A](list: List[A]): List[(A, Int)] =
    list.foldLeft(List.empty[(A, Int)]) { (list: List[(A, Int)], c: A) =>
      list match {
        case x :: list if x._1 == c => (x._1, x._2 + 1) :: list
        case _ :: _ => (c, 1) :: list
        case Nil => List((c, 1))
      }
    }.reverse

  def packFoldRight[A](list: List[A]): List[(A, Int)] = list match {
    case Nil => Nil
    case _ =>
      list.foldRight(List.empty[(A, Int)]) { (c, acc) =>
        acc match {
          case (a, count) :: tail if a == c => (a, count + 1) :: tail
          case _ => (c, 1) :: acc
        }
      }
  }

  def pack[A](list: List[A]): List[(A, Int)] =
    list match {
      case Nil => Nil
      case y :: ys =>
        pack(ys) match {
          case (c, n) :: cs if y == c => (y, n + 1) :: cs
          case cn :: cns => (y, 1) :: cn :: cns
          case Nil => (y, 1) :: Nil
        }
    }

  def unpack[A](list: List[(A, Int)]): List[A] =
    list.flatMap { case (a, count) => List.fill(count)(a) }

  println("abbbca" == unpack(pack("abbbca".toList)).mkString)
  println("" == unpack(pack("".toList)).mkString)
  println("0" == unpack(pack("0".toList)).mkString)

  /**
   * Task 1: Find the most frequent element in a list and remove all its occurrences.
   */
  def mostFrequent[A](list: List[A]): Option[A] = {
    list.groupBy(identity)
      .view
      .mapValues(_.size)
      .toMap
      .maxByOption(_._2)
      .map(_._1)
  }

  println("mostFrequent:")
  println(Some('q') == mostFrequent("abbbqqqqca".toList))
  println(Some('b') == mostFrequent("abbbca".toList))
  println(None == mostFrequent("".toList))
  println(Some('0') == mostFrequent("0".toList))

  def removeMostFrequent[A](list: List[A]): List[A] = {
    val mostFrequent = list.groupBy(identity).maxByOption(_._2.size).map(_._1)
    list filterNot mostFrequent.contains
  }

  println("removeMostFrequent:")
  println("abbbca".toList == removeMostFrequent("abbbqqqqca".toList))
  println("aca".toList == removeMostFrequent("abbbca".toList))
  println("".toList == removeMostFrequent("".toList))
  println("".toList == removeMostFrequent("0".toList))

  /**
   * Task 2: Convert strings to ASCII lists and back.
   */
  def stringsToAsciiLists(list: List[String]): List[List[Int]] = list.map(str => str.toList.map(c => c.toInt))

  def asciiListsToStrings(list: List[List[Int]]): List[String] = list.map(list => list.map(i => i.toChar).mkString)

  println(s"LOREM: ${
    stringsToAsciiLists(
      """Lorem ipsum dolor sit amet, consectetur adipiscing elit, sed do
    eiusmod tempor incididunt ut labore et dolore magna aliqua.""".split(" ").toList)
  }")
  println(s"DE:)LOREM: ${
    asciiListsToStrings(stringsToAsciiLists(
      """Lorem ipsum dolor sit amet, consectetur adipiscing elit, sed do
        eiusmod tempor incididunt ut labore et dolore magna aliqua.""".split(" ").toList)).mkString(" ")
  }")

  /**
   * Task 3: Calculate the cumulative sum of elements and compute the original list from the cumulative sum.
   */
  def cumulativeSum(list: List[Int]): List[Int] =
    list.foldLeft(List.empty[Int])((acc, e) => acc match {
      case y :: _ => e + y :: acc
      case Nil => e :: acc
    }).reverse

  def fromCumulativeSum(list: List[Int]): List[Int] = {
    list.foldLeft(
      (List.empty[Int], 0)
    )(
      (t, e) =>
        t._1 match {
          case _ :: _ => (e - t._2 :: t._1, e)
          case Nil => (e :: Nil, e)
        }
    )._1.reverse
  }

  println(s"cumulativeSum: ${cumulativeSum(List(0, 1, 2, 3, 4, 5, 6))}")
  println(s"fromCumulativeSum: ${fromCumulativeSum(cumulativeSum(List(0, 1, 2, 3, 4, 5, 6)))}")

  /**
   * Task 4: Find the difference between the maximum and minimum elements, and find elements closest to the mean.
   */
  def maxMinDiff(list: List[Int]): Option[Int] = {
    list match {
      case Nil => None
      case _ :: Nil => Some(0)
      case x :: xs =>
        val t: (Int, Int) = xs.foldLeft((x, x)) { // val acc = (min, max)
          (acc: (Int, Int), e: Int) =>
            if (e <= acc._1) (e, acc._2)
            else if (e >= acc._2) (acc._1, e)
            else acc
        }
        Some(t._2 - t._1)
    }
  }

  println(s"maxMinDiff: ${maxMinDiff(List(-100, 127, 2, -7, 42, -128)).mkString}")
  println(s"maxMinDiff: ${maxMinDiff(List(1, 2, 3)).mkString}")
  println(s"maxMinDiff: ${maxMinDiff(List(1)).mkString}")
  println(s"maxMinDiff: ${maxMinDiff(List()).mkString}")
  println(s"maxMinDiff: ${maxMinDiff(Nil).mkString}")

  def closestToMean(list: List[Int]): Option[Int] =
    if (list.isEmpty) None
    else {
      val avg = list.sum.toDouble / list.size
      Some(list.minBy(e => math.abs(e - avg)))
    }

  println(s"closestToMean: ${closestToMean(List(1, 2, 3, 4, 5, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6))}")
  println(s"closestToMean: ${closestToMean(List(1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 2, 3, 4, 5, 6))}")
  println(s"closestToMean: ${closestToMean(List())}")
  println(s"closestToMean: ${closestToMean(List(0))}")
  println(s"closestToMean: ${closestToMean(List(1))}")
  println(s"closestToMean: ${closestToMean(List(1, 14))}")

  /**
   * Task 5: Check if a list is a palindrome and generate the shortest palindrome by adding elements at the end.
   */
  def isPalindrome[A](list: List[A]): Boolean =
    list.foldLeft((list.reverse, true)) {
      (t, e) =>
        t._2 match {
          case false => t
          case true => t._1 match {
            case Nil => (Nil, false)
            case x :: xs =>
              if (e == x)
                (xs, true)
              else
                (Nil, false)
          }
        }
    }._2

  //Thanks to AI:
  def isPalindromeOptimal[A](list: List[A]): Boolean = {
    val mid = list.length / 2
    list.take(mid) == list.reverse.take(mid)
  }

  println(s"${isPalindrome(List(1, 2, 3, 4, 5, 4, 3, 2, 1))}-${isPalindromeOptimal(List(1, 2, 3, 4, 5, 4, 3, 2, 1))}")
  println(s"${isPalindrome(List(1, 2, 3, 4, 5, 4, 3, 2))}-${isPalindromeOptimal(List(1, 2, 3, 4, 5, 4, 3, 2))}")
  println(s"${isPalindrome(List())}-${isPalindromeOptimal(List())}")
  println(s"${isPalindrome(List(0))}-${isPalindromeOptimal(List(0))}")
  println(s"${isPalindrome(List("a", "b", "c", "d", "c", "b", "a"))}-${isPalindromeOptimal(List("a", "b", "c", "d", "c", "b", "a"))}")
  println(s"${isPalindrome(List("a", "b", "c", "d", "e", "c", "b", "a"))}-${isPalindromeOptimal(List("a", "b", "c", "d", "e", "c", "b", "a"))}")
  println(s"${isPalindrome(List('a', 'b', 'c', 'd', 'c', 'b', 'a'))}-${isPalindromeOptimal(List('a', 'b', 'c', 'd', 'c', 'b', 'a'))}")
  println(s"${isPalindrome(List('a', 'b', 'c', 'd', 'e', 'c', 'b', 'a'))}-${isPalindromeOptimal(List('a', 'b', 'c', 'd', 'e', 'c', 'b', 'a'))}")


  def makePalindrome[A](list: List[A]): List[A] =
    if (isPalindrome(list))
      list
    else
      list ::: list.reverse

  println(s"Make palindrome: ${makePalindrome(List(1, 2, 3, 2, 1))}")
  println(s"Make palindrome: ${makePalindrome(List(1, 2, 3, 2, 1, 1))}")
  println(s"Make palindrome: ${makePalindrome(List())}")
  println(s"Make palindrome: ${makePalindrome(List(1))}")


  /**
   * Task 6: Remove duplicates and create a list of duplicates.
   */
  def removeDuplicates[A](list: List[A]): List[A] =
    list.foldLeft((List.empty[A], Set.empty[A])) {
      case ((acc, seen), e) =>
        if (seen(e))
          (acc, seen)
        else
          (e :: acc, seen + e)
    }._1.reverse

  def removeDuplicatesV2[A](list: List[A]): List[A] = list.toSet.toList

  println(s"Remove duplicates: ${removeDuplicates(List(1, 2, 3, 4, 1, 2, 3, 4)).mkString}")
  println(s"Remove duplicates: ${removeDuplicates(List(1, 2, 3, 4)).mkString}")
  println(s"Remove duplicates: ${removeDuplicates(List()).mkString}")
  println(s"Remove duplicates: ${removeDuplicates(List(42)).mkString}")
  println(s"Remove duplicates v2: ${removeDuplicatesV2(List(1, 2, 3, 4, 1, 2, 3, 4)).mkString}")

  def listDuplicates[A](list: List[A]): List[A] =
    list.foldLeft((List.empty[A], Set.empty[A])) {
      case ((acc, seen), elem) =>
        if (seen(elem))
          (elem :: acc, seen)
        else
          (acc, seen + elem)
    }._1.reverse

  println(s"List duplicates: ${listDuplicates(List(1, 2, 3, 4, 1, 2, 3, 4)).mkString}")
  println(s"List duplicates: ${listDuplicates(List(1, 2, 3, 4)).mkString}")
  println(s"List duplicates: ${listDuplicates(List()).mkString}")
  println(s"List duplicates: ${listDuplicates(List(42)).mkString}")

  /**
   * Task 7: Reverse a list and verify if the reversed list is equal to the original.
   */
  def reverseList[A](list: List[A]): List[A] =
    list.foldLeft(List.empty[A]) {
      (l, e) =>
        e :: l
    }

  println(s"Reversed list: ${reverseList(List(1, 2, 3, 4, 1, 2, 3, 4)).mkString}")
  println(s"Reversed list: ${reverseList(List(1, 2, 3, 4)).mkString}")
  println(s"Reversed list: ${reverseList(List()).mkString}")
  println(s"Reversed lists: ${reverseList(List(42)).mkString}")

  def isReversible[A](list: List[A], reversed: List[A]): Boolean =
    reverseList(list) == reversed

  println(s"isReversible: ${isReversible(List(1, 2, 3, 4, 1, 2, 3, 4), List(4, 3, 2, 1, 4, 3, 2, 1))}")
  println(s"isReversible: ${isReversible(List(1, 2, 3, 4), List(1, 2, 3, 4))}")
  println(s"isReversible: ${isReversible(List(), List())}")
  println(s"isReversible: ${isReversible(List(42), List(42, 42))}")

  /**
   * Task 8: Count occurrences of each element and find elements with exact occurrences.
   */
  def countOccurrences[A](list: List[A]): Map[A, Int] = {
    list.foldLeft(Map.empty[A, Int]) {
      (acc, e) => acc.updated(e, acc.getOrElse(e, 0) + 1)
    }
  }

  println(s"countOccurrences0: ${countOccurrences(List(1, 2, 3, 4, 1, 2, 3, 4, 4)).mkString(", ")}")

  def elementsWithCount0[A](list: List[A], count: Int): List[A] = {
    countOccurrences(list).foldLeft(Map.empty[Int, List[A]]) {
      (acc, e) =>
        acc.get(e._2) match {
          case Some(value) => acc.updated(e._2, e._1 :: value)
          case None => acc.updated(e._2, e._1 :: Nil)
        }
    }.getOrElse(count, List.empty[A])
  }

  def elementsWithCount1[A](list: List[A], count: Int): List[A] =
    countOccurrences(list).collect { case (elem, cnt) if cnt == count => elem }.toList

  println(s"elementsWithCount0: ${elementsWithCount0(List(1, 2, 3, 4, 1, 2, 3, 4, 4), 2).mkString(", ")}")
  println(s"elementsWithCount1: ${elementsWithCount1(List(1, 2, 3, 4, 1, 2, 3, 4, 4), 2).mkString(", ")}")
  println(s"elementsWithCount0: ${elementsWithCount0(List("1", "2", "3", "4", "1", "2", "3", "4", "4"), 2).mkString(", ")}")
  println(s"elementsWithCount0: ${elementsWithCount0(List(1, 2, 3, 4), 1).mkString(", ")}")
  println(s"elementsWithCount0: ${elementsWithCount0(List(1, 2, 3, 4, 1, 2, 3, 4, 4), 3).mkString(", ")}")
  println(s"elementsWithCount0: ${elementsWithCount0(List(1, 2, 3, 4, 1, 2, 3, 4, 4), 4).mkString(", ")}")
  println(s"elementsWithCount0: ${elementsWithCount0(List.empty[Int], 1).mkString(", ")}")
  println(s"elementsWithCount0: ${elementsWithCount0(List.empty[Int], 0).mkString(", ")}")
  println(s"elementsWithCount0: ${elementsWithCount0(List.empty[Boolean], 1).mkString(", ")}")
  println(s"elementsWithCount0: ${elementsWithCount0(List.empty[String], 1).mkString(", ")}")


  /**
   * Task 9: Find the second largest element and remove it from the list.
   */

  import scala.util.chaining._

  def secondLargest(list: List[Int]): Option[Int] = {
    1
    list.distinct match {
      case first :: second :: tail => {
        val initial =
          if (first > second)
            (first, second)
          else
            (second, first)
        val (_, secondLargest) = {
          tail.foldLeft(initial) {
            case ((largest, secondLargest), current) =>
              if (largest < current)
                (current, largest)
              else if (secondLargest < current)
                (largest, current)
              else
                (largest, secondLargest)
          }
        }
        Some(secondLargest)
      }
      case _ => None
    }

  }

  def removeSecondLargest(list: List[Int]): List[Int] =
    secondLargest(list) match {
      case Some(value) => list.filterNot(_ == value)
      case None => list
    }

  val testCases = List(
    (List(10, 30, 20, 40), Some(30), List(10, 20, 40)),
    (List(5, 1), Some(1), List(5)),
    (List(10, 10, 20, 30), Some(20), List(10, 10, 30)),
    (List(-5, -10, -3, -1), Some(-3), List(-5, -10, -1)),
    (List(42), None, List(42))
  )

  testCases.foreach {
    case (numbers, expectedSecondLargest, expectedAfterRemoval) =>
      val actualSecondLargest = secondLargest(numbers)
      val actualAfterRemoval = removeSecondLargest(numbers)

      println(s"Original list: $numbers")
      println(s"Second largest: $actualSecondLargest")
      println(s"After removing second largest: $actualAfterRemoval")

      assert(
        actualSecondLargest == expectedSecondLargest,
        s"Expected $expectedSecondLargest, but got $actualSecondLargest"
      )

      assert(
        actualAfterRemoval == expectedAfterRemoval,
        s"Expected $expectedAfterRemoval, but got $actualAfterRemoval"
      )

      println("Test passed")
      println()
  }

  /**
   * Task 10: Collect elements that are powers of two and generate the next power of two.
   */
  def powersOfTwo(list: List[Int]): List[Int] = {
    list match {
      case Nil => Nil
      case _ =>
        val p = math.floor(math.log(list.max) / math.log(2)).toInt
        val m: Map[Int, Int] = (1 to p).foldLeft(Map(1 -> 0)) { (acc, power) =>
          val nextValue = 1 << power
          acc + (nextValue -> power)
        }
        list
          .filter {
            number =>
              number > 0 && m.contains(number)
          }
    }
  }

  println(powersOfTwo(List(0, 1, 2, 3, 4, 5, 6, 7, 8, 42, 100500)))
  println(powersOfTwo(Nil))

  def nextPowerOfTwo(x: Int): Int = {
    val p = math.floor(math.log(x) / math.log(2)).toInt
    math.pow(2, p + 1).toInt
  }

  println(s"Current value: 10 and next power of two is: ${nextPowerOfTwo(10)}")
  println()

  /**
   * Task 11: Multiply all elements and calculate individual contributions to the product.
   */
  def product(list: List[Int]): Int =
    list.foldLeft(1)(_ * _)

  def contributionsToProduct(list: List[Int], product: Int): List[Int] = {
    val suffixProducts: List[Int] = list.scanRight(1)(_ * _)
    val actualProduct: Int = suffixProducts.head
    require(product == actualProduct, s"Expected product $actualProduct, got $product")

    val prefixProducts = list.scanLeft(1)(_ * _)
    prefixProducts.lazyZip(suffixProducts.tail).map(_ * _)
  }

  val productTask = List(
    (Nil, 1),
    (List(0), 0),
    (List(7), 7),
    (List(2, 4, 6), 48),
    (List(1), 1),
    (List(-1), -1),
    (List(1, 0, 3), 0),
  )

  productTask.foreach {
    case (xs, expectedProduct) =>
      val actualProduct = product(xs)
      assert(
        expectedProduct == actualProduct,
        s"Expected $expectedProduct, but got $actualProduct"
      )
  }
  println(s"product: all ${productTask.size} test cases passed.")


  val contributionTask = List(
    (Nil, Nil),
    (List(0), List(1)),
    (List(7), List(1)),
    (List(2, 4, 6), List(24, 12, 8)),
    (List(1), List(1)),
    (List(-1), List(1)),
    (List(1, 0, 3), List(0, 3, 0)),
    (List(-2, 3, 4), List(12, -8, -6)),
    (List(-2, 0, 0, 4), List(0, 0, 0, 0)),
  )

  contributionTask.foreach {
    case (xs, expectedXs) =>
      val actualContribution = contributionsToProduct(xs, product(xs))
      assert(
        expectedXs == actualContribution,
        s"Expected $expectedXs, but got $actualContribution"
      )
  }
  println(s"contributionsToProduct: all ${contributionTask.size} test cases passed.")
  println()

  /**
   * Task 12: Remove all occurrences of a specified element and check whether the list contains the specified element.
   */
  def removeAll[A](list: List[A], elem: A): List[A] =
    list.filterNot(_ == elem)

  def containsElement[A](list: List[A], elem: A): Boolean =
    list.contains(elem)

  val removeAndContains = List(
    (List(), 1),
    (Nil, 1),
    (List(0, 1, 2, 3, 4), 4),
    (List(0, 0, 1, 2, 1, 0), 0),
    (List(-1, 0, 3, -10, -1, 4), -1),
  )

  removeAndContains.foreach {
    case (list, elem) =>
      val r1 = removeAll(list, elem)
      val r2 = containsElement(r1, elem)
      assert(r2 == false,
        s"The value: $elem should not be in resulting list: $r1")
  }

  println(s"containsElement: all ${removeAndContains.size} test cases passed.")
  println()

  /**
   * Task 13 — Smallest Difference
   *
   * Given a list of integers in any order, find the smallest absolute
   * difference between elements at two distinct positions.
   * Return None if the list contains fewer than two elements.
   *
   * Given the minimum difference for the same list, return all distinct
   * pairs of values with that difference. If diff is None, return an empty
   * list without traversing the input.
   *
   * Write each pair as (a, b) with a <= b, and sort the result by a, then by b.
   * A pair (a, a) is valid if a occurs at least twice in the input.
   */
  def smallestDifference(list: List[Int]): Option[Long] = {
    val sorted: List[Int] = list.sortWith(_ < _)

    @tailrec
    def inner(head: Int, tail: List[Int], minDiff: Long): Option[Long] = {
      tail match {
        case Nil => Some(minDiff)
        case x :: xs =>
          val difference = x.toLong - head.toLong
          inner(x, xs, math.min(minDiff, difference))
      }
    }

    sorted match {
      case Nil => None
      case _ :: Nil => None
      case first :: second :: rest => inner(second, rest, second.toLong - first.toLong)
    }
  }

  def pairsWithSmallestDifference(
    list: List[Int],
    diff: Option[Long]
  ): List[(Int, Int)] = {
    diff match {
      case None => Nil
      case Some(pureDiff) =>
        val sortedList = list.sortWith(_ < _)
        val shiftedList = sortedList.drop(1)
        sortedList
          .zip(shiftedList)
          .filter {
            case (z1, z2) => (z2.toLong - z1.toLong) == pureDiff
          }
          .distinct
    }
  }

  val smallestListTestSet: List[(List[Int], Option[Long], List[(Int, Int)])] = List(
    (List(1, 2), Some(1L), List(1 -> 2)),
    (List(1, 2, 3), Some(1L), List(1 -> 2, 2 -> 3)),
    (List(1), None, Nil),
    (Nil, None, Nil),
    (List(1, 3, 10), Some(2), List(1 -> 3)),
    (List(1, 10, 20), Some(9), List(1 -> 10)),
    (List(4, 0, 4), Some(0L), List(4 -> 4)),
    (List(1, 20, 10), Some(9), List(1 -> 10)),
    (List(1, 20, -10), Some(11), List(-10 -> 1)),
    (List(Int.MinValue, -1), Some(Int.MaxValue.toLong), List(Int.MinValue -> -1)),
    (List(Int.MinValue, Int.MaxValue),
      Some(4_294_967_295L),
      List(Int.MinValue -> Int.MaxValue)),
    (List(Int.MinValue, Int.MinValue + 1, Int.MaxValue),
      Some(1),
      List(Int.MinValue -> (Int.MinValue + 1))),
    (List(4, 0, 4, 0, 4), Some(0L), List((0, 0), (4, 4))),
  )

  smallestListTestSet.foreach {
    case (list, diff, _) =>
      val smallestValue = smallestDifference(list)
      assert(diff == smallestValue)
  }
  println(s"smallestDifference: all ${smallestListTestSet.size} test cases passed.")
  println()


  smallestListTestSet.foreach {
    case (list, diff, expectedPairs) =>
      val actualPairs = pairsWithSmallestDifference(list, diff)
      assert(expectedPairs == actualPairs)
  }
  assert(pairsWithSmallestDifference(List(1, 2), None) == Nil)
  assert(pairsWithSmallestDifference(Nil, Some(0L)) == Nil)
  println(s"pairsWithSmallestDifference: all ${smallestListTestSet.size + 2} test cases passed.")
  println()

  /**
   * Task 14: Zip two lists and unzip them back to original lists.
   */
  def zipLists[A, B](listA: List[A], listB: List[B]): List[(A, B)] = {
    @tailrec
    def loop(
      left: List[A],
      right: List[B],
      reversedPairs: List[(A, B)]
    ): List[(A, B)] =
      (left, right) match {
        case (headA :: tailA, headB :: tailB) =>
          loop(tailA, tailB, (headA, headB) :: reversedPairs)
        case _ =>
          reversedPairs.reverse
      }

    loop(listA, listB, Nil)
  }

  def unzipLists[A, B](zs: List[(A, B)]): (List[A], List[B]) = {
    val (resultA, resultB) = zs.foldLeft((List.empty[A], List.empty[B])) {
      case ((accA, accB), (zA, zB)) => (zA :: accA, zB :: accB)
    }
    (resultA.reverse, resultB.reverse)
  }

  val zippingLists = List(
    (List(1, 2, 3, 0), List(4, 5, 6, 9), List((1, 4), (2, 5), (3, 6), (0, 9))
      , (List(1, 2, 3, 0), List(4, 5, 6, 9))),
    (List("1", "2", "3"), List("4", "5", "6"), List(("1", "4"), ("2", "5"), ("3", "6"))
      , (List("1", "2", "3"), List("4", "5", "6"))),
    (List(1, 2, 3), List("4", "5", "6"), List((1, "4"), (2, "5"), (3, "6"))
      , (List(1, 2, 3), List("4", "5", "6"))),
    (List(1, 2, 3, 10, 12, 13), List(4, 5, 6, 9), List((1, 4), (2, 5), (3, 6), (10, 9))
      , (List(1, 2, 3, 10), List(4, 5, 6, 9))),
    (Nil, List(1, 2, 3), Nil, (Nil, Nil)),
  )

  zippingLists.foreach {
    case (list1, list2, expectedZippedList, _) =>
      val actual = zipLists(list1, list2)
      assert(expectedZippedList == actual)
  }
  println(s"zipLists: ${zippingLists.size} test cases passed.")
  println()

  zippingLists.foreach {
    case (_, _, zippedList, unzippedLists) =>
      val actualZippedList = unzipLists(zippedList)
      assert(unzippedLists == actualZippedList)
  }
  println(s"zipLunzipListsists: ${zippingLists.size} test cases passed.")
  println()

  /**
   * Task 15: Keep only the even numbers in a list. Given a list, check whether every element is even.
   */
  def filterEvens(list: List[Int]): List[Int] = list.filter(_ % 2 == 0)

  def allEvens(list: List[Int]): Boolean = list.forall(num => num % 2 == 0)

  val evenNumberLists = List(
    (List(1,2,3), List(2), false),
    (List(1,2,3,4), List(2,4), false),
    (List(), Nil, true),
    (List(2,4), List(2,4), true),
    (List(0), List(0), true),
    (List(-3, -1, 5), Nil, false),
    (List(-4, 0, 2), List(-4, 0, 2), true),
  )

  evenNumberLists.foreach {
    case (inputList, expectedList, _) =>
      val actualList = filterEvens(inputList)
      assert(expectedList == actualList)
  }
  println(s"filterEvens: ${evenNumberLists.size} cases passed.")

  evenNumberLists.foreach {
    case (inputList, _, isAllExpectedEven) =>
      val isAllActualEven = allEvens(inputList)
      assert(isAllExpectedEven == isAllActualEven)
  }
  println(s"allEvens: ${evenNumberLists.size} cases passed.")
  println()

  /**
   * Task 16 — Sort by Length and Restore Selection Order
   *
   * 1. Sort the strings by length in ascending order. Preserve the original
   *    relative order of strings with the same length.
   *
   * 2. Given a selection and the original list, return the selected strings
   *    in the order in which they occur in the original list.
   *
   *    The selection may contain fewer, more, or different strings than the
   *    original list. Ignore strings that do not occur in the original.
   *    For each string, keep at most as many occurrences as appear in the
   *    selection, taking the earliest matching occurrences from the original.
   */
  def sortByLength(strings: List[String]): List[String] =
    strings.distinct.sortBy(_.length)

  def restoreOriginalOrder(
    selected: List[String],
    original: List[String]
  ): List[String] = {
    val counts = selected.foldLeft(Map.empty[String, Int]) { (acc, word) =>
      acc.updated(word, acc.getOrElse(word, 0) + 1)
    }

    val (_, reversedResult) =
      original.foldLeft((counts, List.empty[String])) {
        case ((remaining, result), word) =>
          val count = remaining.getOrElse(word, 0)

          if (count > 0)
            (remaining.updated(word, count - 1), word :: result)
          else
            (remaining, result)
      }

    reversedResult.reverse
  }

  val listToSortByLength = List(
    (List("dddd", "a", "bb", "ccc"), List("a", "bb", "ccc", "dddd"), List("dddd", "a")),
    (List("zz", "aa", "mm"), List("zz", "aa", "mm"), Nil),
    (List("bbb", "zz", "a", "aa", "d", "mm"), List("a", "d", "zz", "aa", "mm", "bbb"), Nil),
    (List("go", "up", "go"), List("go", "up"), Nil),
    (List("bb", "z", "aa", "bb", "y", "cc", "aa"), List("z", "y", "bb", "aa", "cc"), Nil),
    (List("", "go", "", "up", "go"), List("", "go", "up"), Nil),
  )

  listToSortByLength.foreach {
    case (listStrings, expectedSortedList, originals) =>
      val actualSorted = sortByLength(listStrings)
      assert(actualSorted == expectedSortedList)
  }
  println(s"sortByLength: ${listToSortByLength.size} cases passed.")
  println()
  val restoreOrderCases = List(
    (List("go", "home"), List("home", "stay", "go"), List("home", "go")),
    (List("now", "go"), List("go", "now", "go"), List("go", "now")),
    (List("go", "go", "go", "now", "new"), List("go", "now", "go"), List("go", "now", "go")),
    (Nil, List("go"), Nil),
    (List("go"), Nil, Nil),
  )

  restoreOrderCases.foreach {
    case (selected, original, expected) =>
      val actual = restoreOriginalOrder(selected, original)
      assert(actual == expected, s"Expected $expected for $selected in $original, got $actual")
  }

  println(s"restoreOriginalOrder: ${restoreOrderCases.size} cases passed.")
  println()


  /**
   * Task 17: Convert integers to strings and parse them back to integers.
   */
  def convertToStrings(list: List[Int]): List[String] = ???

  def parseToInts(list: List[String]): List[Int] = ???

  /**
   * Task 18: Generate all permutations and count the number of unique permutations.
   */
  def permutations[A](list: List[A]): List[List[A]] = ???

  def countUniquePermutations[A](list: List[List[A]]): Int = ???

  /**
   * Task 19: Combine elements into a single string and split them back into a list.
   */
  def mkString[A](list: List[A], sep: String): String = ???

  def splitBySeparator(s: String, sep: String): List[String] = ???

  /**
   * Task 20: Group elements by type and count elements in each group.
   */
  def groupByType(list: List[Any]): Map[String, List[Any]] = ???

  def countInGroups(groups: Map[String, List[Any]]): Map[String, Int] = ???


}


