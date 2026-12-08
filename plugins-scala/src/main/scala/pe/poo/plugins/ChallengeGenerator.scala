package pe.poo.plugins

import pe.poo.api.Strategy
import pe.poo.game.{Arena, LevelLayout, LevelRequest}

final class ChallengeGenerator extends Strategy[LevelRequest, LevelLayout]:

  private val baseDensity: Double = 0.43
  private val maxDensity: Double = 0.60
  private val densityIncrement: Double = 0.01
  private val maxEnemies: Int = 10

  override def id(): String = "desafío"

  override def supports(request: LevelRequest): Boolean =
    request != null &&
      request.number() > 0 &&
      request.damage() >= 0 &&
      request.seconds() >= 0

  private def calculateDensity(level: Int): Double =
    math.min(maxDensity, baseDensity + (level - 1) * densityIncrement)

  private val performanceRules: List[LevelRequest => Int] =
    List(
      request => if request.damage() == 0 then 1 else 0,
      request => if request.seconds() < 30 then 1 else 0
    )

  private def calculateEnemies(request: LevelRequest): Int =
    val baseEnemies = 4 + (request.number() - 1) / 3

    val performanceBonus = performanceRules
      .map(rule => rule(request))
      .sum

    math.min(maxEnemies, baseEnemies + performanceBonus)

  override def execute(request: LevelRequest): LevelLayout =
    require(supports(request), "Solicitud de nivel inválida")

    val level = request.number()
    val density = calculateDensity(level)
    val enemies = calculateEnemies(request)

    new LevelLayout(
      new Arena(request.seed(), density),
      enemies
    )