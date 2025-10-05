package mysystem.view

import javafx.fxml.FXML
import javafx.scene.image.ImageView
import javafx.scene.layout.{BorderPane, StackPane}
import scalafx.Includes._
import mysystem.MainApp

class WelcomeController:

  @FXML private var root: StackPane = _
  @FXML private var backgroundImage: ImageView = _
  @FXML private var bp: BorderPane = _

  @FXML
  def handleCustomer(): Unit =
    MainApp.showCustomerHub()

  @FXML
  def handleStaff(): Unit =
    MainApp.showStaffLogin()


  @FXML
  def initialize(): Unit =
    // Make sure content pane can grow inside StackPane
    bp.setMaxSize(Double.MaxValue, Double.MaxValue)

    // Stretch background to the root’s size (more robust than binding to Scene)
    backgroundImage.setPreserveRatio(false)
    backgroundImage.fitWidthProperty.bind(root.widthProperty)
    backgroundImage.fitHeightProperty.bind(root.heightProperty)