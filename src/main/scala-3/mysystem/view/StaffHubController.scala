package mysystem.view

import javafx.fxml.FXML
import javafx.scene.control.Button
import scalafx.Includes.*
import mysystem.util.Session
import mysystem.MainApp

@FXML
class StaffHubController:

  @FXML private var manageStaffBtn: Button = null
  @FXML private var manageMenuBtn: Button = null
  @FXML private var viewOrdersBtn: Button = null
  @FXML private var reportsBtn: Button = null

  @FXML def initialize(): Unit =
    val isAdmin = Session.isAdmin

    // Only Admin can manage staff
    manageStaffBtn.visible = isAdmin
    manageStaffBtn.managed = isAdmin

    // Everyone can manage menu, view orders, and see reports
    manageMenuBtn.visible = true
    manageMenuBtn.managed = true

    viewOrdersBtn.visible = true
    viewOrdersBtn.managed = true

    reportsBtn.visible = true
    reportsBtn.managed = true

  @FXML def openMenu(): Unit =
    MainApp.showStaffMenu()

  @FXML def openOrders(): Unit =
    MainApp.showStaffOrders()

  @FXML def openReports(): Unit =
    MainApp.showStaffReports()

  @FXML def openStaffAccounts(): Unit =
    if Session.isAdmin then
      MainApp.showStaffAccounts()

  @FXML def handleBack(): Unit =
    Session.logout()
    MainApp.showWelcome()
