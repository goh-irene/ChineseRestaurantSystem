package mysystem.model

class CartLine(val item: MenuItem, val size: String, val qty: Int, val price: Double) {
  def getItem: MenuItem = item
  def getSize: String = size
  def getQuantity: Int = qty
  def getPrice: Double = price
  def getTotal: Double = qty * price

  override def toString: String = s"${item.name.value} x$qty ($size) - RM $getTotal"
}

object CartLine {
  def apply(item: MenuItem, size: String, quantity: Int, price: Double): CartLine =
    new CartLine(item, size, quantity, price)
}
