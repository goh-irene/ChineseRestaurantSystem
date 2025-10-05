package mysystem.view

import javafx.fxml.FXML
import javafx.scene.control.{ComboBox, TextField}   // JavaFX for FXML controls
import scalafx.stage.Stage
import scalafx.Includes.*
import scalafx.beans.property.{StringProperty, DoubleProperty, IntegerProperty}

import mysystem.model.MenuItem

@FXML
class StaffAddEditMenuController:

  // --- FXML injected fields ---
  @FXML private var txtFoodId: TextField = null
  @FXML private var txtName: TextField = null
  @FXML private var cbCategory: ComboBox[String] = null
  @FXML private var txtSmallPrice: TextField = null
  @FXML private var txtMediumPrice: TextField = null
  @FXML private var txtLargePrice: TextField = null
  @FXML private var txtCalories: TextField = null
  @FXML private var txtCarbs: TextField = null
  @FXML private var txtProtein: TextField = null
  @FXML private var txtFat: TextField = null
  @FXML private var txtFiber: TextField = null

  // --- Non-FXML state ---
  private var dialogStage: Stage = null
  private var menuItem: MenuItem = null
  private var okClicked = false
  private var editing   = false

  // --- Properties for binding ---
  private val foodIdProp   = StringProperty("")
  private val nameProp     = StringProperty("")
  private val categoryProp = StringProperty("")
  private val sPriceProp   = StringProperty("")
  private val mPriceProp   = StringProperty("")
  private val lPriceProp   = StringProperty("")
  private val caloriesProp = StringProperty("")
  private val carbsProp    = StringProperty("")
  private val proteinProp  = StringProperty("")
  private val fatProp      = StringProperty("")
  private val fiberProp    = StringProperty("")

  @FXML def initialize(): Unit =
    // categories
    cbCategory.getItems.addAll(
      "Vegetables", "Chicken", "Fish", "Tofu", "Egg", "Rice", "Noodles", "Drinks"
    )

    // Bind UI fields to properties
    txtFoodId.text    <==> foodIdProp
    txtName.text      <==> nameProp
    cbCategory.valueProperty() <==> categoryProp
    txtSmallPrice.text  <==> sPriceProp
    txtMediumPrice.text <==> mPriceProp
    txtLargePrice.text  <==> lPriceProp
    txtCalories.text    <==> caloriesProp
    txtCarbs.text       <==> carbsProp
    txtProtein.text     <==> proteinProp
    txtFat.text         <==> fatProp
    txtFiber.text       <==> fiberProp

  def setDialogStage(stage: Stage): Unit =
    dialogStage = stage

  /** Provide the model + whether this is EDIT mode (to lock fields). */
  def setMenuItem(item: MenuItem, isEdit: Boolean): Unit =
    menuItem = item
    editing  = isEdit

    // prefill properties (auto-reflects in UI)
    foodIdProp.value   = Option(item.foodId.value).getOrElse("")
    nameProp.value     = Option(item.name.value).getOrElse("")
    categoryProp.value = Option(item.category.value).getOrElse("")
    sPriceProp.value   = strD(item.sPrice.value.doubleValue)
    mPriceProp.value   = strD(item.mPrice.value.doubleValue)
    lPriceProp.value   = strD(item.lPrice.value.doubleValue)
    caloriesProp.value = strI(item.caloriesProp.value)
    carbsProp.value    = strI(item.carbsProp.value)
    proteinProp.value  = strI(item.proteinProp.value)
    fatProp.value      = strI(item.fatProp.value)
    fiberProp.value    = strI(item.fiberProp.value)

    // disable non-editable fields
    if editing then
      txtFoodId.setDisable(true)
      txtName.setDisable(true)
      cbCategory.setDisable(true)
      txtCarbs.setDisable(true)
      txtProtein.setDisable(true)
      txtFat.setDisable(true)
      txtFiber.setDisable(true)

  def isOkClicked: Boolean = okClicked

  @FXML private def handleSave(): Unit =
    // parse numbers (empty -> 0)
    val s  = parseD(sPriceProp.value).getOrElse(return)
    val m  = parseD(mPriceProp.value).getOrElse(return)
    val l  = parseD(lPriceProp.value).getOrElse(return)
    val kc = parseI(caloriesProp.value).getOrElse(return)
    val ca = parseI(carbsProp.value).getOrElse(0)
    val pr = parseI(proteinProp.value).getOrElse(0)
    val fa = parseI(fatProp.value).getOrElse(0)
    val fi = parseI(fiberProp.value).getOrElse(0)

    // for NEW item, set identity fields
    if !editing then
      if foodIdProp.value.trim.isEmpty || nameProp.value.trim.isEmpty || categoryProp.value == null then
        return
      menuItem.foodId.value   = foodIdProp.value.trim
      menuItem.name.value     = nameProp.value.trim
      menuItem.category.value = categoryProp.value

    // editable fields
    menuItem.sPrice.value       = s
    menuItem.mPrice.value       = m
    menuItem.lPrice.value       = l
    menuItem.caloriesProp.value = kc
    menuItem.carbsProp.value    = ca
    menuItem.proteinProp.value  = pr
    menuItem.fatProp.value      = fa
    menuItem.fiberProp.value    = fi

    okClicked = true
    dialogStage.close()

  @FXML private def handleCancel(): Unit =
    dialogStage.close()

  // --- Helpers ---
  private def strD(d: Double) = if d == 0.0 then "" else f"$d%.2f"
  private def strI(i: Int)    = if i == 0 then "" else i.toString
  private def parseD(s: String) =
    Option(s).map(_.trim).filter(_.nonEmpty).flatMap(_.toDoubleOption).orElse(Some(0.0))
  private def parseI(s: String) =
    Option(s).map(_.trim).filter(_.nonEmpty).flatMap(_.toIntOption)
