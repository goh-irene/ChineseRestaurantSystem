package mysystem.view

import javafx.fxml.FXML
import javafx.scene.control.Button
import mysystem.MainApp

class CustomerHubController:

  @FXML private var backBtn: Button = _
  @FXML private var dineInBtn: Button = _
  @FXML private var takeawayBtn: Button = _


  @FXML def handleDineIn(): Unit = {
    MainApp.orderMode = "DINEIN"; MainApp.showCustomerMenu()
  }

  @FXML def handleTakeaway(): Unit = 
    MainApp.orderMode = "TAKEAWAY"; MainApp.showCustomerMenu()
  
  
  @FXML
  def handleBack(): Unit =
    MainApp.showWelcome()
