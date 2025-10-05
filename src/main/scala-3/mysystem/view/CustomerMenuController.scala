package mysystem.view

import javafx.fxml.FXML
import javafx.scene.control.{Button, ComboBox, Label, TableColumn, TableView, TableCell}
import javafx.collections.transformation.FilteredList

import scalafx.Includes.*
import scalafx.beans.property.{ReadOnlyObjectWrapper, ReadOnlyStringWrapper, StringProperty}
import scalafx.beans.binding.Bindings
import scalafx.collections.ObservableBuffer

import mysystem.MainApp
import mysystem.model.{CartLine, MenuItem}

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import scala.jdk.CollectionConverters.*

@FXML
class CustomerMenuController extends BaseController:

  // --- Header ---
  @FXML private var lblType: Label = _
  @FXML private var lblTableNoTitle: Label = _
  @FXML var cbTableNo: ComboBox[String] = _
  @FXML var cbPax: ComboBox[Integer] = _
  @FXML private var lblOrderId: Label = _

  // --- Category buttons ---
  @FXML private var btnChicken: Button = _
  @FXML private var btnFish: Button = _
  @FXML private var btnVegetables: Button = _
  @FXML private var btnTofu: Button = _
  @FXML private var btnEgg: Button = _
  @FXML private var btnRice: Button = _
  @FXML private var btnNoodles: Button = _
  @FXML private var btnDrinks: Button = _

  // --- Table ---
  @FXML private var lblHeading: Label = _
  @FXML private var itemsTable: TableView[MenuItem] = _
  @FXML private var colCode: TableColumn[MenuItem, String] = _
  @FXML private var colFood: TableColumn[MenuItem, String] = _
  @FXML private var colCalories: TableColumn[MenuItem, String] = _
  @FXML private var colPrices: TableColumn[MenuItem, String] = _
  @FXML private var colAdd: TableColumn[MenuItem, MenuItem] = _

  // --- Bottom ---
  @FXML private var btnCart: Button = _

  // --- In-memory cart ---
  private val cart = ObservableBuffer[CartLine]()

  // --- Backing lists ---
  private val allData = ObservableBuffer[MenuItem]()
  private var filtered: FilteredList[MenuItem] = _

  // --- Properties ---
  private val currentCategory = StringProperty("")
  private val orderIdProp     = StringProperty("")
  private val orderTypeProp   = StringProperty("")
  private val tableNoProp     = StringProperty("")

  @FXML def initialize(): Unit =
    setupTable()
    loadFromDB()
    setupHeader()

    // default category
    switchCategory("Chicken", btnChicken)

    // Bind cart size to button text
    btnCart.text <== Bindings.createStringBinding(
      () => s"Cart (${cart.size})",
      cart
    )

    // Bind labels to properties
    lblHeading.text     <== currentCategory
    lblOrderId.text     <== orderIdProp
    lblType.text        <== orderTypeProp
    lblTableNoTitle.text <== tableNoProp

  // ---------- Header ----------
  private def setupHeader(): Unit =
    cbTableNo.setItems(javafx.collections.FXCollections.observableArrayList((1 to 30).map(n => f"T$n%02d"): _*))
    cbPax.setItems(javafx.collections.FXCollections.observableArrayList((1 to 12).map(Integer.valueOf): _*))

    orderIdProp.value = generateOrderId()
    refreshModeUI()

  private def refreshModeUI(): Unit =
    val dineIn = MainApp.orderMode == "DINEIN"
    orderTypeProp.value = if dineIn then "Dine In" else "Takeaway"
    tableNoProp.value = if dineIn then "Table No" else "" // hide label text when takeaway

    lblTableNoTitle.visible = dineIn
    lblTableNoTitle.managed = dineIn
    cbTableNo.visible = dineIn
    cbTableNo.managed = dineIn

    if !dineIn && cbPax.getValue == null then
      cbPax.getSelectionModel

  // ---------- Table ----------
  private def setupTable(): Unit =
    colCode.setCellValueFactory(cd => ReadOnlyStringWrapper(cd.getValue.foodId.value))
    colFood.setCellValueFactory(cd => ReadOnlyStringWrapper(cd.getValue.name.value))

    colCalories.setCellValueFactory(mi =>
      ReadOnlyStringWrapper({
        val c = mi.getValue.calories.intValue
        if c == 0 then "" else f"$c%d kcal / 100g"
      })
    )

    colPrices.setCellValueFactory(mi =>
      ReadOnlyStringWrapper(formatPrice(mi.getValue))
    )

    colAdd.setCellValueFactory(param => ReadOnlyObjectWrapper(param.getValue))
    colAdd.setCellFactory(_ => new TableCell[MenuItem, MenuItem]:
      private val btn = new Button("+")
      btn.getStyleClass.add("add-button")
      btn.setOnAction(_ =>
        val item = getItem
        if item != null then
          if cbTableNo.isVisible && (cbTableNo.getValue == null || cbTableNo.getValue.trim.isEmpty) then
            showInfo("Please select a Table No before adding an item.")
          else if cbPax.getValue == null then
            showError("Please select No of Pax before adding an item.")
          else
            openAddToCartDialog(item)
      )

      override def updateItem(item: MenuItem, empty: Boolean): Unit =
        super.updateItem(item, empty)
        setGraphic(if empty || item == null then null else btn)
    )

  private def loadFromDB(): Unit =
    val rows = MenuItem.getAllItemsDetails
    allData.clear()
    allData ++= rows
    filtered = new FilteredList(allData.delegate, _ => true)
    itemsTable.setItems(filtered)

  // ---------- Category ----------
  @FXML def showChicken(): Unit = switchCategory("Chicken", btnChicken)
  @FXML def showFish(): Unit = switchCategory("Fish", btnFish)
  @FXML def showVegetables(): Unit = switchCategory("Vegetables", btnVegetables)
  @FXML def showTofu(): Unit = switchCategory("Tofu", btnTofu)
  @FXML def showEgg(): Unit = switchCategory("Egg", btnEgg)
  @FXML def showRice(): Unit = switchCategory("Rice", btnRice)
  @FXML def showNoodles(): Unit = switchCategory("Noodles", btnNoodles)
  @FXML def showDrinks(): Unit = switchCategory("Drinks", btnDrinks)

  private def switchCategory(cat: String, active: Button): Unit =
    currentCategory.value = cat   // updates lblHeading via binding
    if filtered != null then filtered.setPredicate(mi => mi.category.value == cat)
    highlight(active)

  private def highlight(active: Button): Unit =
    val buttons = List(btnChicken, btnFish, btnVegetables, btnTofu, btnEgg, btnRice, btnNoodles, btnDrinks)
    buttons.filter(_ != null).foreach { b =>
      b.getStyleClass.remove("category-btn-active")
      if !b.getStyleClass.contains("category-btn") then b.getStyleClass.add("category-btn")
    }
    if active != null && !active.getStyleClass.contains("category-btn-active") then
      active.getStyleClass.add("category-btn-active")

  // ---------- Cart ----------
  private def openAddToCartDialog(item: MenuItem): Unit =
    val loader = new javafx.fxml.FXMLLoader(getClass.getResource("/mysystem/view/CustomerOrderDialog.fxml"))
    val root = loader.load[javafx.scene.layout.VBox]()
    val stage = new javafx.stage.Stage()
    stage.initOwner(itemsTable.getScene.getWindow)
    stage.setTitle("Add To Cart")
    stage.setScene(new javafx.scene.Scene(root))

    val ctrl = loader.getController[CustomerOrderDialogController]()
    ctrl.setDialogStage(stage)
    ctrl.setItem(item)
    stage.showAndWait()

    ctrl.result.foreach(addToCart)

  private def addToCart(line: CartLine): Unit =
    cart += line   // btnCart.text auto-updates via binding

  @FXML private def openCart(): Unit =
    if cbTableNo.isVisible && (cbTableNo.getValue == null || cbTableNo.getValue.trim.isEmpty) then
      showInfo("Please select a Table No before opening the cart.")
      return

    if cbPax.getValue == null then
      showError("Please select No of Pax before opening the cart.")
      return

    val loader = new javafx.fxml.FXMLLoader(getClass.getResource("/mysystem/view/CustomerCart.fxml"))
    val root = loader.load[javafx.scene.layout.BorderPane]()
    val stage = new javafx.stage.Stage()
    stage.initOwner(btnCart.getScene.getWindow)
    stage.initModality(javafx.stage.Modality.WINDOW_MODAL)
    stage.setTitle("Your Cart")
    stage.setScene(new javafx.scene.Scene(root))

    val ctrl = loader.getController[CustomerCartController]()
    val tableNo = if cbTableNo.isVisible then Option(cbTableNo.getValue).getOrElse("-") else "-"
    val pax = Option(cbPax.getValue).map(_.intValue).getOrElse(1)
    val orderType = orderTypeProp.value  // use bound property

    ctrl.setDialogStage(stage)
    ctrl.setData(orderIdProp.value, orderType, tableNo, pax, cart)
    stage.showAndWait()

  // ---------- Utils ----------
  private def generateOrderId(): String =
    val ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
    (if MainApp.orderMode == "DINEIN" then "D" else "T") + ts.takeRight(8)

  private def formatPrice(m: MenuItem): String =
    val s = if m.sPrice.value.doubleValue > 0 then f"S ${m.sPrice.value.doubleValue}%.2f" else ""
    val md = if m.mPrice.value.doubleValue > 0 then f" / M ${m.mPrice.value.doubleValue}%.2f" else ""
    val l = if m.lPrice.value.doubleValue > 0 then f" / L ${m.lPrice.value.doubleValue}%.2f" else ""
    s"$s$md$l".trim

  @FXML def handleBack(): Unit =
    MainApp.showCustomerHub()
