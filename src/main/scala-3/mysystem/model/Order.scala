package mysystem.model

import scalafx.beans.property.{StringProperty, IntegerProperty, DoubleProperty}
import scalikejdbc.*
import scala.util.{ Try, Failure }
import mysystem.util.Database

/** Order header row (one per customer order). */
class Order (val orderIdS: String, val orderTypeS: String) extends Database :
  def this() = this("", "")

  // ---- bindable properties ----
  var orderId   = new StringProperty(orderIdS)          // PK
  var orderType = new StringProperty(orderTypeS)        // DINEIN / TAKEAWAY
  var tableNo   = new StringProperty("-")
  var pax       = new IntegerProperty()
  var orderTime = new StringProperty("")                // store as text (yyyy-MM-dd HH:mm:ss)
  var status    = new StringProperty("NEW")             // NEW / READY / etc
  var subtotal  = new DoubleProperty()
  var tax       = new DoubleProperty()
  var total     = new DoubleProperty()
  var staffId   = new StringProperty("")                // nullable
  var paymentStatus = new StringProperty("UNPAID")   // UNPAID / PAID

  // ---- CRUD ----
  // helper to mark order as paid
  def markAsPaid(): Unit = {
    val sid = mysystem.util.Session.currentUserId.getOrElse("")

    // Always mark payment
    DB autoCommit { implicit session =>
      sql"""
        update CUSTOMER_ORDERS
        set PAYMENT_STATUS = 'PAID'
        where ORDER_ID = ${orderId.value}
      """.update.apply()
    }
    paymentStatus.value = "PAID"

    // If staff is logged in, record staffId
    if (sid.nonEmpty) {
      DB autoCommit { implicit session =>
        sql"""
          update CUSTOMER_ORDERS
          set STAFF_ID = $sid
          where ORDER_ID = ${orderId.value}
        """.update.apply()
      }
      staffId.value = sid
    }
  }

  def save(): Try[Int] =
    if (!isExist) then
      Try(DB autoCommit { implicit session =>
        sql"""
          insert into CUSTOMER_ORDERS
            (ORDER_ID, ORDER_TYPE, TABLE_NO, PAX, ORDER_TIME, STATUS,
             SUBTOTAL, TAX, TOTAL, STAFF_ID)
          values
            (${orderId.value}, ${orderType.value}, ${tableNo.value}, ${pax.value.intValue},
             ${orderTime.value}, ${status.value},
             ${subtotal.value.doubleValue}, ${tax.value.doubleValue}, ${total.value.doubleValue},
             ${Option(staffId.value).filter(_.nonEmpty).orNull})
        """.update.apply()
      })
    else
      Try(DB autoCommit { implicit session =>
        sql"""
          update CUSTOMER_ORDERS set
            ORDER_TYPE = ${orderType.value},
            TABLE_NO   = ${tableNo.value},
            PAX        = ${pax.value.intValue},
            ORDER_TIME = ${orderTime.value},
            STATUS     = ${status.value},
            SUBTOTAL   = ${subtotal.value.doubleValue},
            TAX        = ${tax.value.doubleValue},
            TOTAL      = ${total.value.doubleValue},
            STAFF_ID   = ${Option(staffId.value).filter(_.nonEmpty).orNull}
          where ORDER_ID = ${orderId.value}
        """.update.apply()
      })

  def delete(): Try[Int] =
    if (isExist) then
      Try(DB autoCommit { implicit session =>
        sql""" delete from CUSTOMER_ORDERS where ORDER_ID = ${orderId.value} """.update.apply()
      })
    else
      Failure(new Exception(s"Order ${orderId.value} not exists in Database"))

  def isExist: Boolean =
    DB readOnly { implicit session =>
      sql"""
        select ORDER_ID from CUSTOMER_ORDERS
        where ORDER_ID = ${orderId.value}
      """.map(_.string("ORDER_ID")).single.apply()
    } match
      case Some(_) => true
      case None    => false

object Order extends Database :
  // Factory
  def apply(
             id: String, typ: String, table: String, paxI: Int,
             time: String, stat: String, sub: Double, tx: Double, tot: Double, staff: String,
             pay: String
           ): Order =
    new Order(id, typ):
      tableNo.value       = table
      pax.value           = paxI
      orderTime.value     = time
      status.value        = stat
      subtotal.value      = sub
      tax.value           = tx
      total.value         = tot
      staffId.value       = staff
      paymentStatus.value = pay

  /** Insert one order header row. */
  def insertHeader(
                    id: String,
                    orderType: String, // "DINEIN" | "TAKEAWAY"
                    tableNo: String, // "-" if not applicable
                    pax: Int,
                    time: String, // "yyyy-MM-dd HH:mm:ss"
                    status: String, 
                    subtotal: Double,
                    tax: Double,
                    total: Double,
                    staffId: Option[String] // None if not assigned
                  ): Int =
    DB autoCommit { implicit session =>
      sql"""
         insert into CUSTOMER_ORDERS
           (ORDER_ID, ORDER_TYPE, TABLE_NO, PAX, ORDER_TIME, STATUS, SUBTOTAL, TAX, TOTAL, STAFF_ID)
         values
           ($id, $orderType, $tableNo, $pax, $time, $status, $subtotal, $tax, $total, $staffId)
       """.update.apply()
    }

  def initializeTable() =
    DB autoCommit { implicit session =>
      sql"""
        create table CUSTOMER_ORDERS (
          ORDER_ID       varchar(24) primary key,
          ORDER_TYPE     varchar(16),
          TABLE_NO       varchar(8),
          PAX            int,
          ORDER_TIME     varchar(32),
          STATUS         varchar(16),
          SUBTOTAL       double,
          TAX            double,
          TOTAL          double,
          STAFF_ID       varchar(16),
          PAYMENT_STATUS varchar(16) default 'UNPAID'
        )
      """.execute.apply()
    }


  def getAllOrders: List[Order] =
    DB readOnly { implicit session =>
      sql"select * from CUSTOMER_ORDERS order by ORDER_TIME desc"
        .map { rs =>
          Order(
            rs.string("ORDER_ID"),
            rs.string("ORDER_TYPE"),
            rs.string("TABLE_NO"),
            rs.int("PAX"),
            rs.string("ORDER_TIME"),
            rs.string("STATUS"),
            rs.double("SUBTOTAL"),
            rs.double("TAX"),
            rs.double("TOTAL"),
            Option(rs.string("STAFF_ID")).getOrElse(""),
            rs.string("PAYMENT_STATUS") 
          )
        }.list.apply()
    }

