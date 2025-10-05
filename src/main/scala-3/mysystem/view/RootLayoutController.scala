package mysystem.view

import javafx.event.ActionEvent
import javafx.fxml.FXML
import scalafx.scene.input.Clipboard
import mysystem.MainApp
import scala.collection.mutable

class RootLayoutController extends BaseController:
  
  // ----- zoom tracking -----
  private val zoomHistory = mutable.Stack[Double](1.0)
  private var currentZoom: Double = 1.0

  // ---- File ----
  @FXML
  def handleClose(action: ActionEvent): Unit =
    System.exit(0)

  @FXML
  def handleQuit(action: ActionEvent): Unit =
    showInfo("Application will now quit.", "Quit")
    System.exit(0)

  // ---- Edit ----
  @FXML
  def handleUndo(action: ActionEvent): Unit =
    if zoomHistory.nonEmpty then
      zoomHistory.pop()
      currentZoom = if zoomHistory.nonEmpty then zoomHistory.top else 1.0
      applyZoom(currentZoom)
      showInfo(s"Undo applied. Zoom reset to ${"%.2f".format(currentZoom)}x")

  @FXML
  def handleDelete(action: ActionEvent): Unit =
    showWarning("Delete triggered (no content selected).")

  @FXML
  def handleCut(action: ActionEvent): Unit =
    showInfo("Cut triggered.")

  @FXML
  def handleCopy(action: ActionEvent): Unit =
    showInfo("Copy triggered.")

  @FXML
  def handlePaste(action: ActionEvent): Unit =
    val clipboard = Clipboard.systemClipboard
    val pasted = Option(clipboard.string).getOrElse("")
    if pasted.nonEmpty then
      showSuccess(s"Pasted: $pasted")
    else
      showWarning("Clipboard is empty!")

  @FXML
  def handleSelectAll(action: ActionEvent): Unit =
    showInfo("Select All triggered.")

  // ---- View ----
  @FXML
  def handleZoomIn(action: ActionEvent): Unit =
    currentZoom *= 1.1
    zoomHistory.push(currentZoom)
    applyZoom(currentZoom)
    showInfo(s"Zoomed In: ${"%.2f".format(currentZoom)}x")

  @FXML
  def handleZoomOut(action: ActionEvent): Unit =
    currentZoom /= 1.1
    zoomHistory.push(currentZoom)
    applyZoom(currentZoom)
    showInfo(s"Zoomed Out: ${"%.2f".format(currentZoom)}x")

  private def applyZoom(scale: Double): Unit =
    val scene = MainApp.stage.scene.value
    if scene != null then
      scene.getRoot.setScaleX(scale)
      scene.getRoot.setScaleY(scale)

  // ---- Help ----
  @FXML
  def handleShowWelcome(action: ActionEvent): Unit =
    MainApp.showWelcome()
    showInfo("Returned to Welcome Page.")
