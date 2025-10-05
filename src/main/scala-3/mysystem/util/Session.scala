package mysystem.util

import mysystem.model.Staff

object Session {
  private var currentUser: Option[Staff] = None

  def login(user: Staff): Unit = currentUser = Some(user)
  def logout(): Unit = currentUser = None

  def isLoggedIn: Boolean = currentUser.isDefined
  def isAdmin: Boolean =
    currentUser.exists(_.getRole == "ADMIN")

  def currentUserId: Option[String] =
    currentUser.map(_.getStaffId)
}
