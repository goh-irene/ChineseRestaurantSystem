package mysystem.model

import scalafx.beans.property.{StringProperty, DoubleProperty, IntegerProperty}
import scalikejdbc.*
import scala.util.{Try}
import mysystem.util.Database

class MenuItem(val foodIdS: String, val nameS: String)
  extends BaseEntity with Nutritional with Priced with Database {

  def this() = this("", "")

  var foodId   = new StringProperty(Option(foodIdS).getOrElse(""))
  var name     = new StringProperty(Option(nameS).getOrElse(""))
  var category = new StringProperty("Vegetables")
  var sPrice   = new DoubleProperty()
  var mPrice   = new DoubleProperty()
  var lPrice   = new DoubleProperty()
  var caloriesProp = new IntegerProperty()
  var carbsProp    = new IntegerProperty()
  var proteinProp  = new IntegerProperty()
  var fatProp      = new IntegerProperty()
  var fiberProp    = new IntegerProperty()

  // ---- helpers ----
  private def normId: String =
    Option(foodId.value).map(_.trim.toUpperCase).getOrElse("")

  // Nutritional trait
  override def calories: Int = caloriesProp.value
  override def carbs: Int = carbsProp.value
  override def protein: Int = proteinProp.value
  override def fat: Int = fatProp.value
  override def fiber: Int = fiberProp.value

  // Priced trait
  override def getPrice(size: String): Double = size match {
    case "S" => sPrice.value
    case "M" => mPrice.value
    case "L" => lPrice.value
    case _   => 0.0
  }

  override def priceSummary: String =
    f"S: RM${sPrice.value}%.2f, M: RM${mPrice.value}%.2f, L: RM${lPrice.value}%.2f"

  // BaseEntity
  override def save(): Try[Int] = {
    if (!isExist) then
      Try(DB autoCommit { implicit session: DBSession =>
        sql"""
          insert into MENU_ITEM
            (FOOD_ID, NAME, CATEGORY, S_PRICE, M_PRICE, L_PRICE,
             CALORIES, CARBS, PROTEIN, FAT, FIBER)
          values
            (${normId}, ${name.value}, ${category.value},
             ${sPrice.value}, ${mPrice.value}, ${lPrice.value},
             ${caloriesProp.value}, ${carbsProp.value}, ${proteinProp.value},
             ${fatProp.value}, ${fiberProp.value})
        """.update.apply()
      })
    else
      Try(DB autoCommit { implicit session: DBSession =>
        sql"""
          update MENU_ITEM set
            NAME      = ${name.value},
            CATEGORY  = ${category.value},
            S_PRICE   = ${sPrice.value},
            M_PRICE   = ${mPrice.value},
            L_PRICE   = ${lPrice.value},
            CALORIES  = ${caloriesProp.value},
            CARBS     = ${carbsProp.value},
            PROTEIN   = ${proteinProp.value},
            FAT       = ${fatProp.value},
            FIBER     = ${fiberProp.value}
          where FOOD_ID = ${normId}
        """.update.apply()
      })
  }

  override def delete(): Try[Int] = {
    Try(DB autoCommit { implicit session: DBSession =>
      sql""" delete from MENU_ITEM where FOOD_ID = ${normId} """.update.apply()
    })
  }

  override def isExist: Boolean =
    DB readOnly { implicit session: DBSession =>
      sql"""
        select FOOD_ID from MENU_ITEM
        where FOOD_ID = ${normId}
      """.map(_.string("FOOD_ID")).single.apply().isDefined
    }
}

object MenuItem extends Database {
  def apply(
             foodIdS  : String,
             nameS    : String,
             categoryS: String,
             s        : Double,
             m        : Double,
             l        : Double,
             kcal     : Int,
             carbsI   : Int,
             proteinI : Int,
             fatI     : Int,
             fiberI   : Int
           ) : MenuItem = {
    val item = new MenuItem(foodIdS, nameS)
    item.category.value = categoryS
    item.sPrice.value = s
    item.mPrice.value = m
    item.lPrice.value = l
    item.caloriesProp.value = kcal
    item.carbsProp.value = carbsI
    item.proteinProp.value = proteinI
    item.fatProp.value = fatI
    item.fiberProp.value = fiberI
    item
  }

  def initializeTable(): Unit =
    DB autoCommit { implicit session: DBSession =>
      sql"""
        create table MENU_ITEM (
          FOOD_ID   varchar(16) primary key,
          NAME      varchar(128),
          CATEGORY  varchar(64),
          S_PRICE   double,
          M_PRICE   double,
          L_PRICE   double,
          CALORIES  int,
          CARBS     int,
          PROTEIN   int,
          FAT       int,
          FIBER     int
        )
      """.execute.apply()
    }

  def getAllItemsDetails: List[MenuItem] =
    DB readOnly { implicit session: DBSession =>
      sql"select * from MENU_ITEM order by CATEGORY, FOOD_ID"
        .map { rs =>
          MenuItem(
            rs.string("FOOD_ID"),
            rs.string("NAME"),
            rs.string("CATEGORY"),
            rs.double("S_PRICE"),
            rs.double("M_PRICE"),
            rs.double("L_PRICE"),
            rs.int("CALORIES"),
            rs.int("CARBS"),
            rs.int("PROTEIN"),
            rs.int("FAT"),
            rs.int("FIBER")
          )
        }.list.apply()
    }
}
