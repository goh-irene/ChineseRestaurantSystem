package mysystem.view

import javafx.fxml.FXML
import javafx.scene.control.{Button, Label, TableColumn, TableView, TableCell} // JavaFX for FXML
import scalafx.Includes.*
import scalafx.beans.property.{ReadOnlyObjectWrapper, ReadOnlyStringWrapper, StringProperty, IntegerProperty, DoubleProperty}
import scalafx.beans.binding.Bindings
import scalafx.collections.ObservableBuffer
import scalafx.stage.Stage

import mysystem.MainApp
import mysystem.model.{CartLine, Order, OrderItem}

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import scala.util.Try

@FXML
class CustomerCartController extends BaseController:

  // --- Header labels ---
  @FXML private var lblTableNo: Label = null
  @FXML private var lblOrderId: Label = null
  @FXML private var lblType:    Label = null
  @FXML private var lblPax:     Label = null
  @FXML private var lblTotal:   Label = null

  // --- Table ---
  @FXML private var cartTable: TableView[CartLine] = null
  @FXML private var colFood:   TableColumn[CartLine, String] = null
  @FXML private var colSize:   TableColumn[CartLine, String] = null
  @FXML private var colQty:    TableColumn[CartLine, java.lang.Integer] = null
  @FXML private var colPrice:  TableColumn[CartLine, java.lang.Double] = null
  @FXML private var colDelete: TableColumn[CartLine, CartLine] = null

  // --- Footer ---
  @FXML private var btnFinish: Button = null

  // --- Non-FXML objects ---
  var dialogStage: Stage = null
  private var cart: ObservableBuffer[CartLine] = ObservableBuffer[CartLine]()

  // --- properties for binding ---
  private val orderIdProp   = StringProperty("")
  private val orderTypeProp = StringProperty("")
  private val tableNoProp   = StringProperty("")
  private val paxProp       = IntegerProperty(0)
  private val totalProp     = DoubleProperty(0.0)

  @FXML def initialize(): Unit =
    // columns
    colFood.cellValueFactory  = cd => ReadOnlyStringWrapper(cd.value.item.name.value)
    colSize.cellValueFactory  = cd => ReadOnlyStringWrapper(cd.value.size)
    colQty.cellValueFactory   = cd => ReadOnlyObjectWrapper(cd.value.qty)
    colPrice.cellValueFactory = cd => ReadOnlyObjectWrapper(cd.value.getTotal)

    // delete button
    colDelete.cellValueFactory = cd => ReadOnlyObjectWrapper(cd.value)
    colDelete.setCellFactory(_ => new TableCell[CartLine, CartLine]:
      private val btn = new Button("Delete")
      btn.styleClass += "delete-btn"
      btn.onAction = _ => Option(this.getItem).foreach(it => cart.remove(it))

      override def updateItem(it: CartLine, empty: Boolean): Unit =
        super.updateItem(it, empty)
        setGraphic(if empty || it == null then null else btn)
    )

    cartTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY)

    // Bind labels to properties
    lblOrderId.text <== orderIdProp
    lblType.text    <== orderTypeProp
    lblTableNo.text <== tableNoProp
    lblPax.text     <== paxProp.asString
    lblTotal.text   <== Bindings.createStringBinding(
      () => f"RM ${totalProp.value}%.2f",
      totalProp
    )

  def setDialogStage(s: Stage): Unit =
    dialogStage = s

  /** Inject meta + live cart list from the menu screen */
  def setData(orderId: String, orderType: String, tableNo: String, pax: Int,
              cartList: ObservableBuffer[CartLine]): Unit =
    orderIdProp.value   = orderId
    orderTypeProp.value = orderType
    tableNoProp.value   = Option(tableNo).filter(_.nonEmpty).getOrElse("-")
    paxProp.value       = pax

    cart = cartList
    cartTable.items = cart

    // auto-update total whenever cart changes
    cart.onChange((_, _) => updateTotal())
    updateTotal()

  private def updateTotal(): Unit =
    totalProp.value = cart.map(_.getTotal).sum

    // validation rules for Finish button
    val hasCart   = cart != null && cart.nonEmpty
    val hasPax    = paxProp.value > 0
    val hasTable  = if orderTypeProp.value == "Dine In" then
      tableNoProp.value != null &&
        tableNoProp.value.trim.nonEmpty &&
        tableNoProp.value != "-"
    else true

    btnFinish.disable = !(hasCart && hasPax && hasTable)

  @FXML def handleFinishOrder(): Unit =
    if cart == null || cart.isEmpty then
      showError("Your cart is empty.")
      return
    if orderTypeProp.value == "Dine In" &&
      (tableNoProp.value == "-" || tableNoProp.value.trim.isEmpty) then
      showError("Please select a Table No before submitting order.")
      return
    if paxProp.value <= 0 then
      showError("Please select No of Pax before submitting order.")
      return

    if !showConfirm("Confirm Order", "Submit this order now?") then return

    val nowStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))

    val subtotal = cart.map(_.getTotal).sum
    val tax = 0.0
    val total = subtotal + tax

    val h = Try {
      Order.insertHeader(orderIdProp.value, orderTypeProp.value, tableNoProp.value, paxProp.value,
        nowStr, "NEW", subtotal, tax, total, None)
    }.recover { case ex =>
      showError(s"Failed to save order: ${ex.getMessage}")
      0
    }.get
    if h == 0 then return

    var ok = true
    var lineNo = 1
    val it2 = cart.iterator
    while ok && it2.hasNext do
      val cl = it2.next()
      val r = Try {
        OrderItem.insertLine(orderIdProp.value, lineNo, cl.item.foodId.value,
          cl.size, cl.qty, cl.price, cl.getTotal)
      }.recover { case ex =>
        showError(s"Failed to save line $lineNo: ${ex.getMessage}")
        0
      }.get
      if r == 0 then ok = false else lineNo += 1
    if !ok then return

    cart.clear()
    showSuccess("Order submitted successfully!")

    if dialogStage != null then dialogStage.close()
    MainApp.showCustomerHub()

  @FXML def handleBack(): Unit =
    // close the dialog we opened from CustomerMenu
    if dialogStage != null then
      dialogStage.close()
    else {
      // fallback if dialogStage was not set
      val w = Option(btnFinish).flatMap(b => Option(b.getScene)).map(_.getWindow).orNull
      if w != null then w.hide()
    }
  