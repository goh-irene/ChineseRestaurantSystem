package mysystem.model

import scalafx.beans.property.StringProperty
import scalikejdbc.*
import scala.util.{Try, Failure}
import mysystem.util.Database
class Staff(staffId: String, username: String, password: String, role: String)
  extends BaseEntity with Database {

  def this() = this("", "", "", "STAFF")

  var staffIdProp  = new StringProperty(Option(staffId).getOrElse(""))
  var usernameProp = new StringProperty(Option(username).getOrElse(""))
  var passwordProp = new StringProperty(Option(password).getOrElse(""))
  var roleProp     = new StringProperty(Option(role).getOrElse("STAFF"))

  def getStaffId: String = staffIdProp.value
  def getUsername: String = usernameProp.value
  def getPassword: String = passwordProp.value
  def getRole: String = roleProp.value
  
  // BaseEntity methods
  override def save(): Try[Int] =
    if !isExist then
      Try(DB autoCommit { implicit session =>
        sql"""
          insert into USER_STAFF (STAFF_ID, USERNAME, PASSWORD, ROLE)
          values (${staffIdProp.value}, ${usernameProp.value}, ${passwordProp.value}, ${roleProp.value})
        """.update.apply()
      })
    else
      Try(DB autoCommit { implicit session =>
        sql"""
          update USER_STAFF set
            USERNAME = ${usernameProp.value},
            PASSWORD = ${passwordProp.value},
            ROLE     = ${roleProp.value}
          where STAFF_ID = ${staffIdProp.value}
        """.update.apply()
      })

  override def delete(): Try[Int] =
    if isExist then
      Try(DB autoCommit { implicit session =>
        sql"delete from USER_STAFF where STAFF_ID = ${staffIdProp.value}".update.apply()
      })
    else Failure(new Exception("User does not exist"))

  override def isExist: Boolean =
    DB readOnly { implicit session: DBSession =>
      sql"""
        select STAFF_ID from USER_STAFF
        where STAFF_ID = ${staffIdProp.value}
      """.map(_.string("STAFF_ID")).single.apply().isDefined
    }
}
// Companion object for User
object Staff extends Database {
  // Factory
  def apply(id: String, username: String, password: String, role: String): Staff =
    new Staff(id, username, password, role)

  /** Create table once (called from Database.setupDB) */
  def initializeTable(): Unit =
    DB.autoCommit { implicit session: DBSession =>
      sql"""
        create table USER_STAFF (
          STAFF_ID  varchar(16) primary key,
          USERNAME  varchar(64),
          PASSWORD  varchar(128),
          ROLE      varchar(16)
        )
      """.execute.apply()
    }

  /** Look up by username+password for login */
  def findByUsernameAndPass(username: String, password: String): Option[Staff] =
    DB.readOnly { implicit session: DBSession =>
      sql"""
        select * from USER_STAFF
        where USERNAME = $username and PASSWORD = $password
      """
        .map { rs =>
          Staff(
            rs.string("STAFF_ID"),
            rs.string("USERNAME"),
            rs.string("PASSWORD"),
            rs.string("ROLE")
          )
        }.single.apply()
    }

  /** Get all staff users */
  def getAllUsers(): List[Staff] =
    DB.readOnly { implicit session: DBSession =>
      sql"select * from USER_STAFF order by STAFF_ID"
        .map { rs =>
          Staff(
            rs.string("STAFF_ID"),
            rs.string("USERNAME"),
            rs.string("PASSWORD"),
            rs.string("ROLE")
          )
        }.list.apply()
    }
}
