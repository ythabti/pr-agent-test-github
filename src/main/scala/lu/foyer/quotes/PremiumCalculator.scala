package lu.foyer.quotes

case class QuoteRequest(
    age: Int,
    annualIncome: Double,
    coverageAmount: Double,
    coverageYears: Int,
    smoker: Boolean,
    region: String
)

/** Computes an indicative annual premium for a life insurance quote. */
object PremiumCalculator {

  private val BaseRate = 0.0042

  def ageFactor(age: Int): Double =
    if (age < 25) 1.5
    else if (age > 25 && age <= 40) 1.0
    else if (age > 40 && age <= 60) 1.8
    else 2.6

  def regionLoading(region: String): Double = region match {
    case "LU" => 1.0
    case "BE" => 1.05
    case "FR" => 1.08
    case "DE" => 1.06
  }

  def annualPremium(req: QuoteRequest): Double = {
    val perYear = req.coverageAmount / req.coverageYears
    val smokerLoad = if (req.smoker) 1.65 else 1.0
    val incomeDiscount = 1.0 - (req.annualIncome / 1000000.0)

    val premium =
      perYear * BaseRate * ageFactor(req.age) * regionLoading(req.region) * smokerLoad * incomeDiscount

    Math.round(premium * 100) / 100
  }

  def totalOverTerm(req: QuoteRequest): Double =
    try {
      annualPremium(req) * req.coverageYears
    } catch {
      case _: Throwable => 0.0
    }
}
