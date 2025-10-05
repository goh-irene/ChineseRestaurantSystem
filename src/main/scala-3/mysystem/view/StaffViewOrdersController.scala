package mysystem.view

import javafx.fxml.FXML
import javafx.scene.control.{Button, TableColumn, TableView, TableCell}
import javafx.beans.property.ReadOnlyObjectWrapper
import scalafx.Includes.*
import scalafx.collections.ObservableBuffer
import mysystem.MainApp
import mysystem.model.Order

@FXML
class StaffViewOrdersController extends BaseController:

  // Tables
  @FXML private var dineInTable: TableView[Order] = null
  @FXML private var takeAwayTable: TableView[Order] = null

  // Columns Dine In
  @FXML private var colDineOrderId: TableColumn[Order, String] = null
  @FXML private var colDineTableNo: TableColumn[Order, String] = null
  @FXML private var colDineAmount: TableColumn[Order, java.lang.Number] = null
  @FXML private var colDinePayment: TableColumn[Order, Order] = _

  // Columns TakeAway
  @FXML private var colTakeOrderId: TableColumn[Order, String] = null
  @FXML private var colTakeAmount: TableColumn[Order, java.lang.Number] = null
  @FXML private var colTakePayment: TableColumn[Order, Order] = _

  // Buttons 
  @FXML private var btnCancel: Button = null

  // Data
  private val dineInData  = ObservableBuffer[Order]()
  private val takeAwayData = ObservableBuffer[Order]()

  @FXML
  def initialize(): Unit =
    // Bind to model properties
    colDineOrderId.cellValueFactory = _.value.orderId
    colDineTableNo.cellValueFactory = _.value.tableNo
    colDineAmount.cellValueFactory  = _.value.total.delegate

    colTakeOrderId.cellValueFactory = _.value.orderId
    colTakeAmount.cellValueFactory  = _.value.total.delegate

    // Resize policy
    dineInTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY)
    takeAwayTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY)

    loadOrdersFromDB()

  /** Load dine-in & takeaway orders from DB into tables. */
  private def loadOrdersFromDB(): Unit =
    dineInData.clear()
    takeAwayData.clear()
    val allOrders = Order.getAllOrders
    dineInData ++= allOrders.filter(o =>
      (o.orderType.value.equalsIgnoreCase("DINEIN") || o.orderType.value.equalsIgnoreCase("Dine In")) &&
        o.paymentStatus.value != "PAID"
    )
    takeAwayData ++= allOrders.filter(o =>
      (o.orderType.value.equalsIgnoreCase("TAKEAWAY") || o.orderType.value.equalsIgnoreCase("Takeaway")) &&
        o.paymentStatus.value != "PAID"
    )
    dineInTable.items  = dineInData
    takeAwayTable.items = takeAwayData

    // --- Payment column for DineIn ---
    colDinePayment.setCellValueFactory(param => ReadOnlyObjectWrapper(param.getValue))
    colDinePayment.setCellFactory(_ => new TableCell[Order, Order] {
      private val btn = new Button("Mark Paid")
      btn.styleClass += "payment-btn"
      btn.setOnAction(_ => {
        val order = getItem
        if (order != null) {
          order.markAsPaid()
          loadOrdersFromDB()
        }
      })

      override def updateItem(item: Order, empty: Boolean): Unit = {
        super.updateItem(item, empty)
        setGraphic(if empty || item == null || item.paymentStatus.value == "PAID" then null else btn)
      }
    })

    // --- Payment column for TakeAway ---
    colTakePayment.setCellValueFactory(param => ReadOnlyObjectWrapper(param.getValue))
    colTakePayment.setCellFactory(_ => new TableCell[Order, Order] {
      private val btn = new Button("Mark Paid")
      btn.styleClass += "payment-btn"
      btn.setOnAction(_ => {
        val order = getItem
        if (order != null) {
          order.markAsPaid()
          loadOrdersFromDB()
        }
      })

      override def updateItem(item: Order, empty: Boolean): Unit =
        super.updateItem(item, empty)
        setGraphic(if empty || item == null || item.paymentStatus.value == "PAID" then null else btn)
    })
  

  @FXML
  def handleCancel(): Unit =
    val selected = Option(dineInTable.getSelectionModel.getSelectedItem)
      .orElse(Option(takeAwayTable.getSelectionModel.getSelectedItem))

    selected match
      case Some(order) =>
        if showConfirm("Cancel Order", s"Are you sure you want to cancel order ${order.orderId.value}?") then
          order.delete()
          loadOrdersFromDB()
          showInfo(s"Order ${order.orderId.value} canceled.")
      case None =>
        showError("Please select an order to cancel.")

  @FXML
  def handleBack(): Unit =
    MainApp.showStaffHub()
