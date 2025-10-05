package mysystem.view

import javafx.fxml.FXML
import javafx.scene.control.{Button, DatePicker, Label, TableView, TableColumn}
import scalafx.Includes.*
import scalafx.scene.control.Alert
import scalafx.collections.ObservableBuffer
import scalafx.beans.property.ReadOnlyObjectWrapper

import mysystem.MainApp
import mysystem.model.Order

import java.time.LocalDate
import java.time.format.DateTimeFormatter

case class SalesReport(date: String, orderId: String, amount: Double, orderType: String)

@FXML
class StaffReportController extends BaseController:

  // ---  Controls ---
  @FXML private var reportTable: TableView[SalesReport] = null
  @FXML private var dateFrom: DatePicker = null
  @FXML private var dateTo: DatePicker = null
  @FXML private var lblTotal: Label = null
  @FXML private var btnGenerate: Button = null

  // --- Backing data ---
  private val reportData: ObservableBuffer[SalesReport] = ObservableBuffer[SalesReport]()

  @FXML def initialize(): Unit =
    // Add columns dynamically
    val colDate = new TableColumn[SalesReport, String]("Date")
    colDate.setCellValueFactory(cd => ReadOnlyObjectWrapper(cd.getValue.date))

    val colOrderId = new TableColumn[SalesReport, String]("Order ID")
    colOrderId.setCellValueFactory(cd => ReadOnlyObjectWrapper(cd.getValue.orderId))

    val colAmount = new TableColumn[SalesReport, java.lang.Double]("Amount (RM)")
    colAmount.setCellValueFactory(cd =>
      ReadOnlyObjectWrapper[java.lang.Double](cd.getValue.amount: java.lang.Double)
    )

    val colType = new TableColumn[SalesReport, String]("Order Type")
    colType.setCellValueFactory(cd => ReadOnlyObjectWrapper(cd.getValue.orderType))

    reportTable.getColumns.setAll(colDate, colOrderId, colAmount, colType)

    // Default range = last 7 days
    dateFrom.value = LocalDate.now().minusDays(7)
    dateTo.value   = LocalDate.now()
    generateReport()

  @FXML def generateReport(): Unit =
    val fromDate = dateFrom.value.value
    val toDate   = dateTo.value.value

    if fromDate != null && toDate != null && !fromDate.isAfter(toDate) then
      reportData.clear()

      val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

      val allOrders = Order.getAllOrders
      val filtered = allOrders.filter { order =>
        val orderDate = LocalDate.parse(order.orderTime.value.take(10), formatter)
        !orderDate.isBefore(fromDate) && !orderDate.isAfter(toDate)
      }

      reportData ++= filtered.map(o =>
        SalesReport(
          date      = o.orderTime.value.take(10),
          orderId   = o.orderId.value,
          amount    = o.total.value.doubleValue,
          orderType = o.orderType.value
        )
      )

      reportTable.items = reportData
      val total = reportData.map(_.amount).sum
      lblTotal.text = f"Total: RM $total%.2f"
    else
      showError("Please select a valid date range.", "Invalid Date Range")

  @FXML def exportToCSV(): Unit =
    if reportData.nonEmpty then
      val csvContent = new StringBuilder("Date,Order ID,Amount,Order Type\n")
      reportData.foreach { r =>
        csvContent.append(s"${r.date},${r.orderId},${r.amount},${r.orderType}\n")
      }
      println("CSV Content:\n" + csvContent.toString())
      showAlert("CSV Export", "Report data ready for export (check console).")
    else
      showAlert("No Data", "No report data to export.")

  @FXML def handleBack(): Unit =
    MainApp.showStaffHub()

@FXML
private def showAlert(alertTitle: String, message: String): Unit =
  val alert = new Alert(Alert.AlertType.Information):
    title = alertTitle
    headerText = null: String
    contentText = message
  alert.showAndWait()