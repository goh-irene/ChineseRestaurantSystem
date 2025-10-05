package mysystem.view

import javafx.fxml.FXML
import javafx.scene.control.{Button, TableColumn, TableView} // JavaFX for FXML
import scalafx.Includes.*
import scalafx.beans.property.ReadOnlyStringWrapper
import scalafx.collections.ObservableBuffer

import mysystem.MainApp
import mysystem.model.Staff
import mysystem.util.Session

import scala.util.{Success, Failure}

@FXML
class StaffAccountsController extends BaseController:
  
  @FXML private var staffTable: TableView[Staff] = _
  @FXML private var colStaffId: TableColumn[Staff, String] = _
  @FXML private var colUsername: TableColumn[Staff, String] = _
  @FXML private var colRole: TableColumn[Staff, String] = _
  @FXML private var btnAdd: Button = _
  @FXML private var btnEdit: Button = _
  @FXML private var btnDelete: Button = _

  // --- Backing data ---
  private val staffData: ObservableBuffer[Staff] = ObservableBuffer[Staff]()

  @FXML def initialize(): Unit =
    // Properties bindings 
    colStaffId.cellValueFactory   = cd => ReadOnlyStringWrapper(cd.value.getStaffId)
    colUsername.cellValueFactory  = cd => ReadOnlyStringWrapper(cd.value.getUsername)
    colRole.cellValueFactory      = cd => ReadOnlyStringWrapper(cd.value.getRole)

    // Load staff data
    loadStaffData()
    staffTable.items = staffData

    // Hide add/edit/delete if not admin 
    val isAdmin = Session.isAdmin
    btnAdd.visible   = isAdmin
    btnAdd.managed   = isAdmin
    btnEdit.visible  = isAdmin
    btnEdit.managed  = isAdmin
    btnDelete.visible = isAdmin
    btnDelete.managed = isAdmin

  private def loadStaffData(): Unit =
    staffData.clear()
    try
      val users = Staff.getAllUsers()
      staffData ++= users
    catch
      case ex: Exception =>
        showError(s"Error! Failed to load staff data: ${ex.getMessage}")
        // fallback sample data (only for debugging)
        staffData ++= Seq(
          Staff("S001", "admin", "admin123", "ADMIN"),
          Staff("S002", "chef", "chef123", "STAFF"),
          Staff("S003", "waiter", "waiter123", "STAFF")
        )

  @FXML def handleAdd(): Unit =
    showStaffDialog(null, isEdit = false)

  @FXML def handleEdit(): Unit =
    Option(staffTable.getSelectionModel.getSelectedItem) match
      case Some(selected) =>
        showStaffDialog(selected, isEdit = true)
      case None =>
        showError("No Selection. Please select a staff member to edit.")

  @FXML def handleDelete(): Unit =
    Option(staffTable.getSelectionModel.getSelectedItem) match
      case Some(selected) =>
        if showConfirm("Confirm Delete", s"Are you sure you want to delete ${selected.getUsername}?") then
          selected.delete() match
            case Success(_) =>
              staffData -= selected
              showInfo("Staff account deleted successfully.")
            case Failure(ex) =>
              showError(s"Failed to delete staff account: ${ex.getMessage}")
      case None =>
        showError("Please select a staff member to delete.")

  @FXML def handleBack(): Unit =
    MainApp.showStaffHub()

  private def showStaffDialog(staff: Staff, isEdit: Boolean): Unit =
    val result = MainApp.showStaffDialog(
      staffTable.getScene.getWindow,
      staff,
      isEdit
    )

    // If dialog was successful (OK clicked), refresh the table
    result.foreach { savedStaff =>
      if isEdit then
        val index = staffData.indexOf(staff)
        if index >= 0 then staffData.update(index, savedStaff)
      else
        staffData += savedStaff

      showInfo(if isEdit then "Staff updated successfully." else "Staff added successfully.")
    }
