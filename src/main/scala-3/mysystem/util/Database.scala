package mysystem.util

import scalikejdbc.*
import mysystem.model.*

trait Database:
  // Same style as teacher: vals, initialize once per JVM
  val derbyDriverClassname = "org.apache.derby.jdbc.EmbeddedDriver"
  val dbURL                = "jdbc:derby:myDB;create=true;"
  Class.forName(derbyDriverClassname)
  ConnectionPool.singleton(dbURL, "me", "mine")
  given AutoSession = AutoSession

object Database extends Database:
  /** Call once at app startup, before any DB access. */
  def setupDB(): Unit =
    // Create tables first
    if !hasUserStaffTable then Staff.initializeTable()
    if !hasMenuItemTable then MenuItem.initializeTable()
    if !hasCustomerOrdersTable then Order.initializeTable()
    if !hasOrderItemTable then OrderItem.initializeTable()

    // Ensure CUSTOMER_ORDERS has PAYMENT_STATUS
    ensurePaymentStatusColumn()

    // Then create default admin user
    createDefaultAdmin()

  /** Add PAYMENT_STATUS column if it doesn't exist yet */
  private def ensurePaymentStatusColumn(): Unit =
    DB.autoCommit { implicit session =>
      val rs = sql"SELECT * FROM CUSTOMER_ORDERS FETCH FIRST ROW ONLY".map(_.toMap()).single.apply()
      val hasPaymentStatus = rs.exists(_.contains("PAYMENT_STATUS"))
      if !hasPaymentStatus then
        try
          sql"ALTER TABLE CUSTOMER_ORDERS ADD COLUMN PAYMENT_STATUS VARCHAR(16) DEFAULT 'UNPAID'".execute.apply()
          println("Added PAYMENT_STATUS column to CUSTOMER_ORDERS ✅")
        catch case e: Exception =>
          println(s"Skipping PAYMENT_STATUS alter (maybe already exists): ${e.getMessage}")
    }
      // Then create default admin user
      createDefaultAdmin()

  def createDefaultAdmin(): Unit =
    DB.autoCommit { implicit session =>
      // Check if admin user exists using the correct table name
      val adminExists = sql"SELECT COUNT(*) FROM USER_STAFF WHERE STAFF_ID = 'admin'"
        .map(_.int(1)).single.apply().getOrElse(0) > 0

      if !adminExists then
        sql"""
        INSERT INTO USER_STAFF (STAFF_ID, USERNAME, PASSWORD, ROLE)
        VALUES ('admin', 'manman', 'admin123', 'ADMIN')
      """.update.apply()
        println("Default admin user created: admin/admin123")
      else
        println("Admin user already exists")
    }

  // ---- one "hasX" per table  ----
  def hasMenuItemTable: Boolean =
    DB.getTable("MENU_ITEM").isDefined

  def hasUserStaffTable: Boolean =
    DB.getTable("USER_STAFF").isDefined

  def hasCustomerOrdersTable: Boolean =
    DB.getTable("CUSTOMER_ORDERS").isDefined

  def hasOrderItemTable: Boolean =
    DB.getTable("ORDER_ITEM").isDefined