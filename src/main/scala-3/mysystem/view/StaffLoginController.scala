package mysystem.view

import javafx.fxml.FXML
import javafx.scene.control.{Label, PasswordField, TextField}
import javafx.scene.image.ImageView
import javafx.scene.layout.{AnchorPane, VBox}
import scalafx.Includes.* 
import scalafx.scene.input.KeyCode
import javafx.application.Platform

import mysystem.MainApp
import mysystem.model.Staff
import mysystem.util.Session

@FXML
class StaffLoginController extends BaseController:

  @FXML private var anchorPane: AnchorPane = null
  @FXML private var leftPanel: VBox = null
  @FXML private var logoImage: ImageView = null
  @FXML private var tfUsername: TextField = null       
  @FXML private var pfPassword: PasswordField = null   
  @FXML private var errorLbl: Label = null

  @FXML
  def initialize(): Unit =
    pfPassword.setOnAction(_ => login())
    tfUsername.setOnAction(_ => login())
    anchorPane.setOnKeyPressed(e => if e.getCode == KeyCode.ENTER then login())

    leftPanel.setMinWidth(220)
    leftPanel.prefWidthProperty().bind(anchorPane.widthProperty().multiply(0.30))
    leftPanel.maxWidthProperty().bind(anchorPane.widthProperty().multiply(0.36))

    logoImage.setPreserveRatio(true)
    logoImage.fitWidthProperty().bind(leftPanel.widthProperty().multiply(0.75))

    Platform.runLater(() => tfUsername.requestFocus())

  private def validate(u: String, p: String): Boolean =
    if u.isEmpty || p.isEmpty then
      showError("Please enter both username and password")
      false
    else true

  @FXML
  def login(): Unit =
    val u = tfUsername.getText.trim   
    val p = pfPassword.getText.trim

    if !validate(u, p) then return

    try
      Staff.findByUsernameAndPass(u, p) match
        case Some(staff) if staff.getRole == "STAFF" || staff.getRole == "ADMIN" =>
          Session.login(staff)
          MainApp.showStaffHub()
        case Some(_) =>
          showError("Access denied. Staff or Admin privileges required.")
        case None =>
          showError("Invalid staff credentials")
    catch
      case e: Exception =>
        showError("Database error. Please try again.")
        e.printStackTrace()

  @FXML
  def handleBack(): Unit =
    MainApp.showWelcome()
