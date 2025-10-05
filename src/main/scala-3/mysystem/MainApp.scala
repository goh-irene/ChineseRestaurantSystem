package mysystem

import javafx.collections.ObservableList
import javafx.fxml.FXMLLoader
import javafx.scene.layout.{AnchorPane, BorderPane, Region, VBox}
import scalafx.application.JFXApp3
import scalafx.application.JFXApp3.PrimaryStage
import scalafx.scene.Scene
import scalafx.Includes.*
import scalafx.stage.{Modality, Stage, Window}

import java.net.URL
import mysystem.util.Database
import mysystem.model.*
import mysystem.view.*

object MainApp extends JFXApp3:

  var rootPane: Option[BorderPane] = None
  var orderMode: String = "DINEIN" // or TAKEAWAY

  override def start(): Unit =
    // Setup database first
    Database.setupDB()

    // Load root layout
    val rootLayoutResource: URL = getClass.getResource("/mysystem/view/RootLayout.fxml")
    val loader = new FXMLLoader(rootLayoutResource)
    val rootLayout = loader.load().asInstanceOf[BorderPane]
    rootPane = Option(rootLayout)

    stage = new PrimaryStage():
      title = "Man Man Restoran"
      scene = new Scene():
        root = rootLayout

    // Add application icon (appears in title bar and taskbar)
    try {
      val iconStream = getClass.getResourceAsStream("/images/ManManRestaurant.png") // Fixed filename
      if iconStream != null then
        // Get the underlying JavaFX stage and add the icon
        stage.delegate.getIcons.add(new javafx.scene.image.Image(iconStream))
        iconStream.close()
        println("Logo loaded successfully!")
      else
        println("Logo image not found at /images/logo.png")
    } catch {
      case e: Exception =>
        println("Error loading logo image: " + e.getMessage)
        e.printStackTrace()
    }


    // Show first window
    showWelcome()

  // -------------------------
  // Generic dialog helper
  // -------------------------
  private def showDialog[C](fxmlPath: String,dialogTitle: String,dialogOwner: Window)(init: C => Unit)(using m: reflect.ClassTag[C]): Option[C] =
    val loader = new FXMLLoader(getClass.getResource(fxmlPath))
    val root = loader.load().asInstanceOf[Region]
    val dialogStage = new Stage():
      initOwner(dialogOwner)
      initModality(Modality.ApplicationModal)
      resizable = false
      title = dialogTitle
      scene = new Scene(root)

    val ctrl = loader.getController[C]
    init(ctrl) // initialize controller
    dialogStage.showAndWait()

    Some(ctrl)

  // -------------------------
  // Root Navigation
  // -------------------------
  def setCenter(path: String): Unit =
    val url = getClass.getResource(path)
    require(url != null, s"FXML not found: $path")

    val loader = new FXMLLoader(url)
    val pane = loader.load().asInstanceOf[Region]

    val ctrl = loader.getController[AnyRef]
    println(s"Loaded $path with controller: ${Option(ctrl).map(_.getClass.getName).getOrElse("null")}")

    rootPane.foreach { root =>
      pane.prefWidthProperty().bind(root.widthProperty())
      pane.prefHeightProperty().bind(root.heightProperty())
      root.setCenter(pane)
    }

  // Show welcome window in the rootpane
  def showWelcome(): Unit =
    setCenter("/mysystem/view/Welcome.fxml")

  // -------------------------
  // Staff Navigation
  // -------------------------
  def showStaffLogin(): Unit =
    setCenter("/mysystem/view/StaffLogin.fxml")

  def showStaffHub(): Unit =
    setCenter("/mysystem/view/StaffHub.fxml")

  def showStaffMenu(): Unit =
    setCenter("/mysystem/view/StaffManageMenu.fxml")

  def showStaffOrders(): Unit =
    setCenter("/mysystem/view/StaffViewOrders.fxml")

  def showStaffAccounts(): Unit =
    setCenter("/mysystem/view/StaffAccounts.fxml")

  def showStaffReports(): Unit =
    setCenter("/mysystem/view/StaffViewReports.fxml")

  // -------------------------
  // Customer Navigation
  // -------------------------
  def showCustomerHub(): Unit =
    setCenter("/mysystem/view/CustomerHub.fxml")

  def showCustomerMenu(): Unit =
    setCenter("/mysystem/view/CustomerMenu.fxml")

  def showAddToCartDialog(dialogOwner: Window, item: MenuItem): Option[CartLine] =
    showDialog[CustomerOrderDialogController](
      fxmlPath = "/mysystem/view/CustomerOrderDialog.fxml",
      dialogTitle = "Add To Cart",
      dialogOwner = dialogOwner
    ) { ctrl =>
      ctrl.setItem(item)
    }.flatMap(_.result)

  def showCartDialog(dialogOwner: Window,
                      orderId: String,
                      orderType: String,
                      tableNo: String,
                      pax: Int,
                      cart: ObservableList[CartLine]
                    ): Unit =
    showDialog[CustomerCartController](
      fxmlPath = "/mysystem/view/CustomerCart.fxml",
      dialogTitle = "Your Cart",
      dialogOwner = dialogOwner
    ) { ctrl =>
      ctrl.setData(orderId, orderType, tableNo, pax, cart)
    }

  def showAddEditMenuDialog(item: MenuItem, isEdit: Boolean): Boolean =
    val loader = new FXMLLoader(
      getClass.getResource("/mysystem/view/StaffAddEditMenu.fxml")
    )
    val root = loader.load().asInstanceOf[AnchorPane]
    val editStage = new Stage():
      initOwner(MainApp.stage)
      initModality(Modality.ApplicationModal)
      resizable = false
      title = (if isEdit then "Edit Menu Item" else "Add Menu Item")
      scene = new Scene(root)

    val ctrl = loader.getController[StaffAddEditMenuController]()
    ctrl.setDialogStage(editStage)
    ctrl.setMenuItem(item, isEdit)

    editStage.showAndWait()
    ctrl.isOkClicked

  def showStaffDialog(dialogOwner: Window, staff: Staff, isEdit: Boolean): Option[Staff] =
    try
      val loader = new FXMLLoader(getClass.getResource("/mysystem/view/StaffAddEditAccountsDialog.fxml"))
      val root = loader.load().asInstanceOf[javafx.scene.Parent]

      val dialogStage = new Stage():
        initOwner(dialogOwner) // no ambiguity now
        initModality(Modality.ApplicationModal)
        resizable = false
        title = if isEdit then "Edit Staff" else "Add Staff"
        scene = new Scene(root)

      val controller = loader.getController[StaffAddEditAccountsDialogController]()
      controller.setDialogStage(dialogStage)
      controller.setStaff(staff, isEdit)

      dialogStage.showAndWait()

      if controller.isOkClicked then
        Some(controller.getStaff)
      else
        None

    catch
      case e: Exception =>
        println(s"❌ Error loading staff dialog: ${e.getMessage}")
        e.printStackTrace()
        None

      /* Reference*/
      /* OpenAI. (2025). ChatGPT (Aug 29 version) [Large language model]. OpenAI.*/
      /* Di Tomaso, A. (2015). MacWire: Lightweight and non-intrusive Scala dependency injection library. https://github.com/softwaremill/macwire*/
      /* Niemeyer, P. (2020). Learning JavaFX: Building user experience and interfaces with JavaFX 13. O’Reilly Media.*/
      /* Larman, C. (2012). Applying UML and patterns: An introduction to object-oriented analysis and design and iterative development (3rd ed.). Pearson.*/
      /* Odersky, M., Spoon, L., & Venners, B. (2021). Programming in Scala (5th ed.). Artima. */