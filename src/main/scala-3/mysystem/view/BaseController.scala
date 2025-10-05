package mysystem.view

import scalafx.scene.control.Alert
import scalafx.scene.control.Alert.AlertType
import scalafx.scene.control.ButtonType

trait BaseController:

  /** Show a simple error popup */
  def showError(msg: String, dialogTitle: String = "Error"): Unit =
    val alert = new Alert(AlertType.Error):
      this.title = dialogTitle
      headerText = "Operation Failed"
      contentText = msg
    alert.showAndWait()

  /** Show an info popup */
  def showInfo(msg: String, dialogTitle: String = "Info"): Unit =
    val alert = new Alert(AlertType.Information):
      this.title = dialogTitle
      headerText = None
      contentText = msg
    alert.showAndWait()

  /** Show a warning popup */
  def showWarning(msg: String, dialogTitle: String = "Warning"): Unit =
    val alert = new Alert(AlertType.Warning):
      this.title = dialogTitle
      headerText = None
      contentText = msg
    alert.showAndWait()

  /** Show a confirmation popup (returns true if OK clicked) */
  def showConfirm(dialogTitle: String, message: String): Boolean =
    val alert = new Alert(AlertType.Confirmation):
      this.title = dialogTitle
      headerText = None
      contentText = message
    val result = alert.showAndWait()
    result.isDefined && result.get == ButtonType.OK

  /** Show a success popup (same style as info) */
  def showSuccess(msg: String, dialogTitle: String = "Success"): Unit =
    val alert = new Alert(AlertType.Information):
      this.title = dialogTitle
      headerText = None
      contentText = msg
    alert.showAndWait()

  /** Show a database error popup */
  def showDBError(e: Exception, context: String = "Database Error"): Unit =
    e.printStackTrace() // log for debugging
    val alert = new Alert(AlertType.Error):
      this.title = context
      headerText = "A database error occurred"
      contentText = Option(e.getMessage).getOrElse("Unknown database error")
    alert.showAndWait()
