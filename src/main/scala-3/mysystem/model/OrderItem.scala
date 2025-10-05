package mysystem.model

import scalafx.beans.property.{StringProperty, IntegerProperty, DoubleProperty}
import scalikejdbc.*
import scala.util.{Try, Failure}
import mysystem.util.Database

/** One line in an order (composite PK: ORDER_ID + LINE_NO). */
class OrderItem (val orderIdS: String, val lineNoS: Int) extends Database :
  def this() = this("", 0)

  // ---- bindable properties ----
  var orderId   = new StringProperty(orderIdS)
  var lineNo    = IntegerProperty(lineNoS)
  var foodId    = new StringProperty("")
  var size      = new StringProperty("S")         // S/M/L
  var qty       = new IntegerProperty()
  var unitPrice = new DoubleProperty()
  var lineTotal = new DoubleProperty()

  // ---- CRUD ----
  def save(): Try[Int] =
    if (!isExist) then
      Try(DB autoCommit { implicit session =>
        sql"""
          insert into ORDER_ITEM
            (ORDER_ID, LINE_NO, FOOD_ID, SIZE, QTY, UNIT_PRICE, LINE_TOTAL)
          values
            (${orderId.value}, ${lineNo.value.intValue}, ${foodId.value}, ${size.value},
             ${qty.value.intValue}, ${unitPrice.value.doubleValue}, ${lineTotal.value.doubleValue})
        """.update.apply()
      })
    else
      Try(DB autoCommit { implicit session =>
        sql"""
          update ORDER_ITEM set
            FOOD_ID    = ${foodId.value},
            SIZE       = ${size.value},
            QTY        = ${qty.value.intValue},
            UNIT_PRICE = ${unitPrice.value.doubleValue},
            LINE_TOTAL = ${lineTotal.value.doubleValue}
          where ORDER_ID = ${orderId.value} and LINE_NO = ${lineNo.value.intValue}
        """.update.apply()
      })

  def delete(): Try[Int] =
    if (isExist) then
      Try(DB autoCommit { implicit session =>
        sql"""
          delete from ORDER_ITEM
          where ORDER_ID = ${orderId.value} and LINE_NO = ${lineNo.value.intValue}
        """.update.apply()
      })
    else
      Failure(new Exception(s"OrderItem ${orderId.value}-${lineNo.value} not exists in Database"))

  def isExist: Boolean =
    DB readOnly { implicit session: DBSession =>
      sql"""
        select ORDER_ID from ORDER_ITEM
        where ORDER_ID = ${orderId.value} and LINE_NO = ${lineNo.value.intValue}
      """.map(_.string("ORDER_ID")).single.apply().isDefined
    }


object OrderItem extends Database :
  // Factory
  def apply(orderId: String, lineNo: Int, foodIdS: String, sizeS: String,
            qtyI: Int, unit: Double, total: Double): OrderItem =
    new OrderItem(orderId, lineNo):
      foodId.value    = foodIdS
      size.value      = sizeS
      qty.value       = qtyI
      unitPrice.value = unit
      lineTotal.value = total

  /** Helper used by controllers to insert one line quickly. */
  def insertLine(orderId: String, lineNo: Int, foodId: String, size: String,
                 qty: Int, unitPrice: Double, lineTotal: Double): Int =
    DB autoCommit { implicit session =>
      sql"""
        insert into ORDER_ITEM
          (ORDER_ID, LINE_NO, FOOD_ID, SIZE, QTY, UNIT_PRICE, LINE_TOTAL)
        values
          ($orderId, $lineNo, $foodId, $size, $qty, $unitPrice, $lineTotal)
      """.update.apply()
    }

  def initializeTable(): Unit =
    DB autoCommit { implicit session =>
      sql"""
        create table ORDER_ITEM (
          ORDER_ID    varchar(24),
          LINE_NO     int,
          FOOD_ID     varchar(16),
          SIZE        varchar(2),
          QTY         int,
          UNIT_PRICE  double,
          LINE_TOTAL  double,
          primary key (ORDER_ID, LINE_NO)
        )
      """.execute.apply()
    }

  def getByOrder(orderId: String): List[OrderItem] =
    DB readOnly { implicit session =>
      sql"select * from ORDER_ITEM where ORDER_ID = $orderId order by LINE_NO"
        .map { rs => OrderItem(
          rs.string("ORDER_ID"),
          rs.int("LINE_NO"),
          rs.string("FOOD_ID"),
          rs.string("SIZE"),
          rs.int("QTY"),
          rs.double("UNIT_PRICE"),
          rs.double("LINE_TOTAL")
        )}.list.apply()
    }
