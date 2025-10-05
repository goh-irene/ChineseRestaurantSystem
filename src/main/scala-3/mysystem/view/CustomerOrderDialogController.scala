package mysystem.view

import javafx.fxml.FXML
import javafx.scene.control.{RadioButton, Spinner, ToggleGroup, Label} // JavaFX controls for FXML
import scalafx.stage.Stage
import scalafx.Includes.*
import scalafx.beans.property.{StringProperty, IntegerProperty, DoubleProperty}

import mysystem.model.{MenuItem, CartLine}
import javafx.scene.control.SpinnerValueFactory

@FXML
class CustomerOrderDialogController extends BaseController:

  // --- FXML ---
  @FXML private var lblTitle: Label = _
  @FXML private var lblSPrice: Label = _
  @FXML private var lblMPrice: Label = _
  @FXML private var lblLPrice: Label = _
  @FXML private var lblCalories: Label = _
  @FXML private var lblCarbs: Label = _
  @FXML private var lblProtein: Label = _
  @FXML private var lblFat: Label = _
  @FXML private var lblFiber: Label = _
  @FXML private var rbS: RadioButton = _
  @FXML private var rbM: RadioButton = _
  @FXML private var rbL: RadioButton = _
  @FXML private var spQty: Spinner[Integer] = _

  private val sizeGroup = new ToggleGroup()

  // --- Properties for binding ---
  private val titleProp    = StringProperty("")
  private val sPriceProp   = StringProperty("")
  private val mPriceProp   = StringProperty("")
  private val lPriceProp   = StringProperty("")
  private val caloriesProp = StringProperty("")
  private val carbsProp    = StringProperty("")
  private val proteinProp  = StringProperty("")
  private val fatProp      = StringProperty("")
  private val fiberProp    = StringProperty("")

  // --- State ---
  private var dialogStage: Stage = null
  private var item: MenuItem = null
  private var _result: Option[CartLine] = None

  def result: Option[CartLine] = _result
  def setDialogStage(s: Stage): Unit = dialogStage = s

  @FXML def initialize(): Unit =
    // group radio buttons
    rbS.toggleGroup = sizeGroup
    rbM.toggleGroup = sizeGroup
    rbL.toggleGroup = sizeGroup

    // Bind labels to properties
    lblTitle.text    <== titleProp
    lblSPrice.text   <== sPriceProp
    lblMPrice.text   <== mPriceProp
    lblLPrice.text   <== lPriceProp
    lblCalories.text <== caloriesProp
    lblCarbs.text    <== carbsProp
    lblProtein.text  <== proteinProp
    lblFat.text      <== fatProp
    lblFiber.text    <== fiberProp

  def setItem(m: MenuItem): Unit =
    item = m
    titleProp.value  = m.name.value
    sPriceProp.value = f"RM ${m.sPrice.value.doubleValue}%.2f"
    mPriceProp.value = f"RM ${m.mPrice.value.doubleValue}%.2f"
    lPriceProp.value = f"RM ${m.lPrice.value.doubleValue}%.2f"

    caloriesProp.value = s"${m.calories.intValue}"
    carbsProp.value    = s"${m.carbs.intValue}"
    proteinProp.value  = s"${m.protein.intValue}"
    fatProp.value      = s"${m.fat.intValue}"
    fiberProp.value    = s"${m.fiber.intValue}"

    setupSizeOptions(m)

    // spinner must use JavaFX value factory
    spQty.valueFactory = new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 99, 1)

  private def setupSizeOptions(m: MenuItem): Unit =
    rbS.disable = m.sPrice.value.doubleValue <= 0.0
    rbM.disable = m.mPrice.value.doubleValue <= 0.0
    rbL.disable = m.lPrice.value.doubleValue <= 0.0

    if !rbS.disable.value then rbS.selected = true
    else if !rbM.disable.value then rbM.selected = true
    else rbL.selected = true

  def getSelectedSize: Option[String] =
    Option(sizeGroup.selectedToggle.value).map(_.asInstanceOf[RadioButton].getText)

  @FXML private def handleCancel(): Unit =
    _result = None
    dialogStage.close()

  @FXML private def handleAdd(): Unit =
    val size  = selectedSize
    val qty   = spQty.value.value.intValue
    val price = calculatePrice(size)

    _result = Some(new CartLine(item, size, qty, price))
    dialogStage.close()

  private def selectedSize: String =
    if rbS.selected.value then "S"
    else if rbM.selected.value then "M"
    else "L"

  private def calculatePrice(size: String): Double = size match
    case "S" => item.sPrice.value.doubleValue
    case "M" => item.mPrice.value.doubleValue
    case "L" => item.lPrice.value.doubleValue
    case _   => 0.0
