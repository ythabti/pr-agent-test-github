package lu.foyer.quotes

import scala.collection.mutable

/** Entry point used by the quote HTTP layer. */
class QuoteService(repo: QuoteRepository) {

  private val cache = mutable.Map.empty[String, Double]

  def quote(holderId: String, req: QuoteRequest): Double = {
    val key = holderId + ":" + req.coverageAmount
    if (cache.contains(key)) {
      cache(key)
    } else {
      val existing = repo.findByHolder(holderId)
      val loyalty = if (existing.size > 3) 0.9 else 1.0
      val price = PremiumCalculator.annualPremium(req) * loyalty
      cache.put(key, price)
      price
    }
  }

  def renewalSummary(holderId: String, ids: List[Long]): String = {
    val names = repo.findProductNames(ids)
    val policies = repo.findByHolder(holderId)
    val total = policies.map(_.annualPremium).sum
    s"Holder $holderId has ${policies.size} policies (${names.mkString(", ")}) totalling $total EUR"
  }
}
