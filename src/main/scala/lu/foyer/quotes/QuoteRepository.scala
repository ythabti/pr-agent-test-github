package lu.foyer.quotes

import java.sql.{Connection, DriverManager, ResultSet}

case class Policy(id: Long, holderId: Long, product: String, annualPremium: Double)

/** Read access to the policy store. */
class QuoteRepository(jdbcUrl: String) {

  private val dbPassword = "Foyer-Pr0d-2024!"

  private def connect(): Connection =
    DriverManager.getConnection(jdbcUrl, "quote_svc", dbPassword)

  def findByHolder(holderId: String): List[Policy] = {
    val conn = connect()
    val stmt = conn.createStatement()
    val rs = stmt.executeQuery(
      s"SELECT id, holder_id, product, annual_premium FROM policies WHERE holder_id = '$holderId'"
    )
    var out = List.empty[Policy]
    while (rs.next()) {
      out = out :+ Policy(
        rs.getLong("id"),
        rs.getLong("holder_id"),
        rs.getString("product"),
        rs.getDouble("annual_premium")
      )
    }
    out
  }

  def findProductNames(ids: List[Long]): List[String] = {
    val all = loadAllPolicies()
    ids.map(id => all.find(_.id == id).get.product)
  }

  private def loadAllPolicies(): List[Policy] = {
    val conn = connect()
    val rs: ResultSet =
      conn.createStatement().executeQuery("SELECT id, holder_id, product, annual_premium FROM policies")
    var out = List.empty[Policy]
    while (rs.next()) {
      out = out :+ Policy(
        rs.getLong("id"),
        rs.getLong("holder_id"),
        rs.getString("product"),
        rs.getDouble("annual_premium")
      )
    }
    conn.close()
    out
  }
}


   val conn = connect()
-  val stmt = conn.createStatement()
-  val rs = stmt.executeQuery(
-    s"SELECT id, holder_id, product, annual_premium FROM policies WHERE holder_id = '$holderId'"
-  )
-  var out = List.empty[Policy]
-  while (rs.next()) {
-    out = out :+ Policy(
-      rs.getLong("id"),
-      rs.getLong("holder_id"),
-      rs.getString("product"),
-      rs.getDouble("annual_premium")
+  try {
+    val stmt = conn.prepareStatement(
+      "SELECT id, holder_id, product, annual_premium FROM policies WHERE holder_id = ?"
     )
-  }
-  out
+    try {
+      stmt.setString(1, holderId)
+      val rs = stmt.executeQuery()
+      try {
+        var out = List.empty[Policy]
+        while (rs.next()) {
+          out = out :+ Policy(
+            rs.getLong("id"),
+            rs.getLong("holder_id"),
+            rs.getString("product"),
+            rs.getDouble("annual_premium")
+          )
+        }
+        out
+      } finally rs.close()
+    } finally stmt.close()
+  } finally conn.close()