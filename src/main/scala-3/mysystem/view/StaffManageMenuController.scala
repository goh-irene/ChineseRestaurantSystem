package mysystem.view

import javafx.fxml.FXML
import javafx.scene.control.{Button, TableColumn, TableView}   
import scalafx.Includes.*
import scalafx.collections.ObservableBuffer
import scalafx.collections.transformation.FilteredBuffer

import mysystem.model.MenuItem
import mysystem.MainApp

@FXML
class StaffManageMenuController extends BaseController:

  // --- Table + Columns ---
  @FXML private var menuTable: TableView[MenuItem] = null
  @FXML private var colId: TableColumn[MenuItem, String] = null
  @FXML private var colName: TableColumn[MenuItem, String] = null
  @FXML private var colCategory: TableColumn[MenuItem, String] = null
  @FXML private var colSmallPrice: TableColumn[MenuItem, java.lang.Number] = null
  @FXML private var colMediumPrice: TableColumn[MenuItem, java.lang.Number] = null
  @FXML private var colLargePrice: TableColumn[MenuItem, java.lang.Number] = null

  // --- Category buttons ---
  @FXML private var btnVegetables: Button = null
  @FXML private var btnChicken: Button = null
  @FXML private var btnFish: Button = null
  @FXML private var btnTofu: Button = null
  @FXML private var btnEgg: Button = null
  @FXML private var btnRice: Button = null
  @FXML private var btnNoodles: Button = null
  @FXML private var btnDrinks: Button = null

  // Track currently selected button
  private var currentlySelectedButton: Option[Button] = None

  // --- backing list ---
  private val masterData: ObservableBuffer[MenuItem] = ObservableBuffer[MenuItem]()
  private val filteredData: FilteredBuffer[MenuItem] = new FilteredBuffer(masterData)
  

  @FXML def initialize(): Unit =
    colId.setCellValueFactory(cd => cd.getValue.foodId)
    colName.setCellValueFactory(cd => cd.getValue.name)
    colCategory.setCellValueFactory(cd => cd.getValue.category)
    colSmallPrice.setCellValueFactory(cd => cd.getValue.sPrice)
    colMediumPrice.setCellValueFactory(cd => cd.getValue.mPrice)
    colLargePrice.setCellValueFactory(cd => cd.getValue.lPrice)

    // Bind table to the live filtered view (never reassign this again)
    menuTable.items = filteredData
    menuTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY)

    // Start with "show all"
    filteredData.predicate = (_: MenuItem) => true

    refreshFromDB()

  private def refreshFromDB(): Unit =
    masterData.clear()
    masterData ++= MenuItem.getAllItemsDetails
  // no need to touch menuTable.items; filteredData updates automatically

  // --- button handlers ---
  @FXML def handleAdd(): Unit =
    val draft = new MenuItem("", "")
    if MainApp.showAddEditMenuDialog(draft, isEdit = false) then
      draft.save().fold(
        ex => showError(ex.getMessage),
        _ => refreshFromDB()
      )

  @FXML def handleEdit(): Unit =
    val sel = menuTable.selectionModel().selectedItem.value
    if sel == null then
      showError("No item selected to edit")
    else
      val copy = MenuItem(
        sel.foodId.value,
        sel.name.value,
        sel.category.value,
        sel.sPrice.value,
        sel.mPrice.value,
        sel.lPrice.value,
        sel.caloriesProp.value,
        sel.carbsProp.value,
        sel.proteinProp.value,
        sel.fatProp.value,
        sel.fiberProp.value
      )
      if MainApp.showAddEditMenuDialog(copy, isEdit = true) then
        copy.save().fold(
          ex => showError(ex.getMessage),
          _ => refreshFromDB()
        )

  @FXML def handleDelete(): Unit =
    val sel = menuTable.selectionModel().selectedItem.value
    if sel == null then
      showError("Please select a menu item to delete.")
    else
      val id = sel.foodId.value;
      val name = sel.name.value
      val msg = s"Are you sure you want to delete $id - $name? This cannot be undone."
      if showConfirm("Delete Menu Item", msg) then
        sel.delete().fold(
          ex => {
            showError(ex.getMessage); refreshFromDB()
          },
          rows => {
            if rows > 0 then showInfo(s"Menu item $id deleted.")
            else showInfo(s"Menu item $id was not found (maybe already deleted).")
            refreshFromDB()
          }
        )

  // --- filters (only change predicate) ---
  @FXML def showAll(): Unit =
    filteredData.predicate = (_: MenuItem) => true
    resetButtonStyles()
    
  @FXML def handleBack(): Unit =
    MainApp.showStaffHub()

  private def filterBy(category: String, btn: Button): Unit =
    filteredData.predicate = (mi: MenuItem) => mi.category.value == category
    highlightButton(btn)

  @FXML def showVegetables(): Unit = filterBy("Vegetables", btnVegetables)

  @FXML def showChicken(): Unit = filterBy("Chicken", btnChicken)

  @FXML def showFish(): Unit = filterBy("Fish", btnFish)

  @FXML def showTofu(): Unit = filterBy("Tofu", btnTofu)

  @FXML def showEgg(): Unit = filterBy("Egg", btnEgg)

  @FXML def showRice(): Unit = filterBy("Rice", btnRice)

  @FXML def showNoodles(): Unit = filterBy("Noodles", btnNoodles)

  @FXML def showDrinks(): Unit = filterBy("Drinks", btnDrinks)

  // --- UI helpers ---
  private def resetButtonStyles(): Unit =
    val buttons = List(btnVegetables, btnChicken, btnFish, btnTofu, btnEgg, btnRice, btnNoodles, btnDrinks)
    buttons.foreach { b =>
      b.styleClass.remove("staff-category-btn-active")
      if !b.styleClass.contains("staff-category-btn") then
        b.styleClass.add("staff-category-btn")
    }
    currentlySelectedButton = None

  private def highlightButton(btn: Button): Unit =
    // Remove active class from previously selected button
    currentlySelectedButton.foreach { selectedBtn =>
      selectedBtn.styleClass.remove("staff-category-btn-active")
      if !selectedBtn.styleClass.contains("staff-category-btn") then
        selectedBtn.styleClass.add("staff-category-btn")
    }

    // Add active class to new selected button
    btn.styleClass.remove("staff-category-btn")
    if !btn.styleClass.contains("staff-category-btn-active") then
      btn.styleClass.add("staff-category-btn-active")

    currentlySelectedButton = Some(btn)