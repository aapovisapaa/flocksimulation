import flockSimulation.M2DVector
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

import scala.language.postfixOps

//Testing class
//Contains unit tests for methods in M2DVector class
class VectorTests extends AnyFlatSpec with Matchers:
  "x and y components" should "be able to update and have correct values" in {
    val testVector1 = M2DVector(1,1)
    testVector1.x should equal (1)
    testVector1.y should equal (1)
    testVector1.x = 1.5
    testVector1.y = -1.5
    testVector1.x should equal (1.5)
    testVector1.y should equal (-1.5)
  }
  "vector addition" should "work correctly" in {
    val testVector1 = M2DVector(1,1)
    val testVector2 = M2DVector(-0.7, 1.2)
    val testVector3 = M2DVector(0, 50)
    val testVector4 = M2DVector(-40, 0)
    val testVector5 = M2DVector(0,0)
    testVector1.plus(testVector1).x should equal (2)
    testVector1.plus(testVector1).y should equal (2)
    testVector1.plus(testVector2).x should equal (0.3 +- 0.0001)
    testVector1.plus(testVector2).y should equal (2.2 +- 0.0001)
    testVector3.plus(testVector4).x should equal (-40)
    testVector3.plus(testVector4).y should equal (50)
    testVector2.plus(testVector5).x should equal (-0.7 +- 0.0001)
    testVector2.plus(testVector5).y should equal (1.2 +- 0.0001)
    testVector5.plus(testVector5).x should equal (0)
    testVector5.plus(testVector5).y should equal (0)
  }
  "vector subtraction" should "work correctly" in {
    val testVector1 = M2DVector(1, 1)
    val testVector2 = M2DVector(-0.7, 1.2)
    val testVector3 = M2DVector(0, 50)
    val testVector4 = M2DVector(-40, 0)
    val testVector5 = M2DVector(0, 0)
    testVector1.minus(testVector1).x should equal(0)
    testVector1.minus(testVector1).y should equal(0)
    testVector1.minus(testVector2).x should equal(1.7 +- 0.0001)
    testVector1.minus(testVector2).y should equal(-0.2 +- 0.0001)
    testVector3.minus(testVector4).x should equal(40)
    testVector3.minus(testVector4).y should equal(50)
    testVector2.minus(testVector5).x should equal(-0.7 +- 0.0001)
    testVector2.minus(testVector5).y should equal(1.2 +- 0.0001)
    testVector5.minus(testVector5).x should equal(0)
    testVector5.minus(testVector5).y should equal(0)
  }
  "vector scaling" should "work correctly" in {
    val testVector1 = M2DVector(1,1)
    val testVector2 = M2DVector(0,0)
    testVector1.scale(-1.1).x should equal (-1.1)
    testVector1.scale(-1.1).y should equal (-1.1)
    testVector1.scale(1.5).x should equal (1.5)
    testVector1.scale(1.5).y should equal (1.5)
    testVector1.scale(0).x should equal (0)
    testVector1.scale(0).y should equal (0)
    testVector2.scale(1.7).x should equal (0)
    testVector2.scale(1.7).y should equal (0)
  }
  "vector length" should "work correctly" in {
    val testVector1 = M2DVector(0,0)
    val testVector2 = M2DVector(1,1)
    val testVector3 = M2DVector(0.6, 0.8)
    val testVector4 = M2DVector(-12, -5)
    testVector1.length should equal (0)
    testVector2.length should equal (1.414 +- 0.01)
    testVector3.length should equal (1)
    testVector4.length should equal (13)
  }

  "vector angle" should "work correctly" in {
    val testVector1 = M2DVector(0,10)
    val testVector2 = M2DVector(10,0)
    val testVector3 = M2DVector(2,1)
    val testVector4 = M2DVector(2,-1)
    val testVector5 = M2DVector(0,0)
    testVector1.angle should equal (180)
    testVector1.scale(-1).angle should equal (0)
    testVector2.angle should equal (90)
    testVector2.scale(-1).angle should equal (270)
    testVector3.angle should equal (116.5 +- 0.5)
    testVector3.scale(-1).angle should equal (296.5 +- 0.5)
    testVector4.angle should equal (63.5 +- 0.5)
    testVector4.scale(-1).angle should equal (243.5 +- 0.5)
    testVector5.angle should equal (90)
  }