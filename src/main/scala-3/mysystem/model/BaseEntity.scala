package mysystem.model

import scala.util.Try

// Abstract base class
abstract class BaseEntity {
  def save(): Try[Int]
  def delete(): Try[Int]
  def isExist: Boolean
}

// Trait for nutritional info
trait Nutritional {
  def calories: Int
  def carbs: Int
  def protein: Int
  def fat: Int
  def fiber: Int
}

// Trait for priced items
trait Priced {
  def getPrice(size: String): Double
  def priceSummary: String
}
