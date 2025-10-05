package mysystem.view

import javafx.fxml.FXML
import javafx.scene.control.{ComboBox, PasswordField, TextField, Label}
import scalafx.stage.Stage
import scalafx.Includes.*
import mysystem.model.Staff
import scala.util.{Success, Failure}

@FXML
class StaffAddEditAccountsDialogController extends BaseController:

  @FXML private var lblTitle: Label = _
  @FXML private var txtStaffId: TextField = _
  @FXML private var txtUsername: TextField = _
  @FXML private var txtPassword: PasswordField = _
  @FXML private var cbRole: ComboBox[String] = _

  private var dialogStage: Stage = _
  private var staff: Staff = _
  private var isEditMode: Boolean = false
  private var _okClicked: Boolean = false

  def getStaff: Staff = staff

  def setDialogStage(stage: Stage): Unit =
    dialogStage = stage

  def isOkClicked: Boolean = _okClicked

  def setStaff(staff: Staff, isEdit: Boolean): Unit =
    this.staff = staff
    this.isEditMode = isEdit

    // Set dialog title based on mode
    lblTitle.text = if isEdit then "Edit Staff Member" else "Add Staff Member"

    // Pre-fill fields if editing
    if isEdit && staff != null then
      txtStaffId.text = staff.getStaffId
      txtStaffId.disable = true // Cannot change ID when editing
      txtUsername.text = staff.getUsername
      txtPassword.text = staff.getPassword
      cbRole.value = staff.getRole
    else
      txtStaffId.disable = false
      // Set default role for new staff
      cbRole.value = "STAFF"

  @FXML
  def initialize(): Unit =
    // Initialize role combo box
    cbRole.getItems.addAll("STAFF", "ADMIN")

  @FXML
  def handleSave(): Unit =
    if isInputValid() then
      val staffId   = txtStaffId.getText.trim
      val username  = txtUsername.getText.trim
      val password  = txtPassword.getText
      val role      = cbRole.getValue

      if isEditMode then
        // Update existing staff
        staff.usernameProp.set(username)
        staff.passwordProp.set(password)
        staff.roleProp.set(role)
      else
        // Create new staff
        staff = new Staff(staffId, username, password, role)

      // Save to database
      staff.save() match
        case Success(_) =>
          _okClicked = true
          dialogStage.close()
        case Failure(ex) =>
          showError(s"Failed to save staff: ${ex.getMessage}", "Save Failed")

  @FXML
  def handleCancel(): Unit =
    _okClicked = false
    dialogStage.close()

  private def isInputValid(): Boolean =
    val errors = Seq(
      if txtStaffId.getText.trim.isEmpty then Some("Staff ID is required!") else None,
      if txtUsername.getText.trim.isEmpty then Some("Username is required!") else None,
      if txtPassword.getText.isEmpty then Some("Password is required!") else None,
      if cbRole.getValue == null then Some("Role must be selected!") else None
    ).flatten

    if errors.isEmpty then true
    else
      showError("Please correct the following errors:\n" + errors.mkString("\n"), "Invalid Input")
      false

