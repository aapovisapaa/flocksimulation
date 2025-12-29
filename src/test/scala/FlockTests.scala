import flockSimulation.{Flock, M2DVector}
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

import scala.collection.mutable.ArrayBuffer
import scala.language.postfixOps

//Testing class
//Contains unit tests for main functionalities of the Flock class
class FlockTests extends AnyFlatSpec with Matchers:
  "flockSize method" should "work correctly 1" in {
    val testFlock = Flock(ArrayBuffer())
    testFlock.flockSize should equal (0)
  }
  "addBoid method" should "work correctly" in {
    val testFlock = Flock(ArrayBuffer())
    testFlock.addBoid(M2DVector(10, 10), M2DVector(-2.3, 0))
    testFlock.addBoid(M2DVector(5, 10.5), M2DVector(-20, 0))
    testFlock.boids.head.position.x should equal (10)
    testFlock.boids.head.position.y should equal (10)
    testFlock.boids.head.velocity.x should equal (-2.3)
    testFlock.boids.head.velocity.y should equal (0)
    testFlock.boids(1).position.x should equal (5)
    testFlock.boids(1).position.y should equal (10.5)
    testFlock.boids(1).velocity.x should equal (-20)
    testFlock.boids(1).velocity.y should equal (0)
  }
  "flockSize method" should "work correctly 2" in {
    val testFlock = Flock(ArrayBuffer())
    testFlock.addBoid(M2DVector(10, 10), M2DVector(-2.3, 0))
    testFlock.addBoid(M2DVector(5, 10.5), M2DVector(-20, 0))
    testFlock.flockSize should equal (2)
  }
