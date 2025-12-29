import flockSimulation.{Flock, M2DVector, Simulation}
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

import scala.collection.mutable.ArrayBuffer
import scala.language.postfixOps

//Testing class
//Contains unit tests for main functionalities of the Simulation class
class SimulationTests extends AnyFlatSpec with Matchers:
  val testFlock = Flock(ArrayBuffer())
  testFlock.addBoid(M2DVector(100,100), M2DVector(5,5))
  testFlock.addBoid(M2DVector(100,110), M2DVector(-2.5,5))
  testFlock.addBoid(M2DVector(200,100), M2DVector(0, 5))
  testFlock.addBoid(M2DVector(200,200), M2DVector(5,5))

  val testFlock2 = Flock(ArrayBuffer())
  testFlock2.addBoid(M2DVector(100, 100), M2DVector(20, 20))
  testFlock2.addBoid(M2DVector(70, 70), M2DVector(0, 0))

  "separation rule" should "work correctly" in {
    val tS1 = Simulation(Array(testFlock))
    tS1.calculateSeparation(tS1.flocks.head.boids.head, tS1.flocks.head).x should equal (0.0)
    tS1.calculateSeparation(tS1.flocks.head.boids.head, tS1.flocks.head).y should equal (-20.0)
    tS1.calculateSeparation(tS1.flocks.head.boids(1), tS1.flocks.head).x should equal (0.0)
    tS1.calculateSeparation(tS1.flocks.head.boids(1), tS1.flocks.head).y should equal (20.0)
  }
  "alignment rule" should "work correctly" in {
    val tS1 = Simulation(Array(testFlock))
    tS1.calculateAlignment(tS1.flocks.head.boids.head, tS1.flocks.head).x should equal (-0.52 +- 0.01)
    tS1.calculateAlignment(tS1.flocks.head.boids.head, tS1.flocks.head).y should equal (0.0 +- 0.01)
  }
  "cohesion rule" should "work correctly" in {
    val tS1 = Simulation(Array(testFlock))
    tS1.calculateCohesion(tS1.flocks.head.boids.head, tS1.flocks.head).x should equal (1.33 +- 0.01)
    tS1.calculateCohesion(tS1.flocks.head.boids.head, tS1.flocks.head).y should equal (0.73 +- 0.01)
  }
  "moving boids to new positions" should "work correctly" in {
    val tS1 = Simulation(Array(testFlock))
    tS1.moveBoidsToNewPositions(tS1.flocks.head)
    tS1.flocks.head.boids(0).velocity.x should equal(5.3 +- 0.1)
    tS1.flocks.head.boids(0).velocity.y should equal(2.1 +- 0.1)
    tS1.flocks.head.boids(0).position.x should equal(101.1 +- 0.1)
    tS1.flocks.head.boids(0).position.y should equal(100.4 +- 0.1)
  }
  "position limit" should "work correctly" in {
    val tS2 = Simulation(Array(testFlock2))
    tS2.limitPosition(tS2.flocks.head.boids(1)).x should equal(15.0 +- 0.01)
    tS2.limitPosition(tS2.flocks.head.boids(1)).y should equal(15.0 +- 0.01)
  }
  "velocity limit" should "work correctly" in {
    val tS2 = Simulation(Array(testFlock2))
    tS2.limitVelocity(tS2.flocks.head.boids.head)
    tS2.flocks.head.boids.head.velocity.x should equal (14.14 +- 0.01)
    tS2.flocks.head.boids.head.velocity.y should equal (14.14 +- 0.01)
  }
  "approaching target" should "work correctly" in {
    val tS2 = Simulation(Array(testFlock2))
    tS2.approachTarget(tS2.flocks.head.boids(1)).x should equal(6.0 +- 0.01)
    tS2.approachTarget(tS2.flocks.head.boids(1)).y should equal(6.0 +- 0.01)
  }
  "updating target" should "work correctly" in {
    val tS2 = Simulation(Array(testFlock2))
    for i <- 1 to 10 do
      tS2.updateTarget()
    val newTargetTest = tS2.currentTarget.x > 340 || tS2.currentTarget.y > 340
    newTargetTest should equal(true)
    tS2.targetTimer should equal (116)
  }
  "approaching target with manual scatter mode enabled" should "work correctly" in {
    val tS2 = Simulation(Array(testFlock2))
    tS2.manualScatterMode = true
    tS2.currentTarget = M2DVector(110,110)
    tS2.approachTarget(tS2.flocks.head.boids.head).x should equal(-20.0 +- 0.01)
    tS2.approachTarget(tS2.flocks.head.boids.head).y should equal(-20.0 +- 0.01)
  }
  "automatic scatter effect" should "work correctly" in {
    val tS2 = Simulation(Array(testFlock2))
    tS2.scatterTimer = 45
    tS2.updateScatter()
    tS2.targetApproachingCoefficient should equal (0)
    tS2.separation should equal (10)
    tS2.scatterTimer should equal (44)
    for i <- 1 to 44 do
      tS2.updateScatter()
    end for
    tS2.targetApproachingCoefficient should equal (1)
    tS2.separation should equal (1)
    tS2.scatterTimer should equal (0)
  }


