import JSONhandling.JSONReader
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

import scala.io.Source

//Testing class
//Contains unit tests for 4 main JSONreader result cases
class JSONTests extends AnyFlatSpec with Matchers:
  "JSON reading" should "work with error-free file" in {
    val testJSONString = Source.fromFile("./src/test/resources/test1_no_errors.json").mkString
    val testReader = new JSONReader
    val testFlock = testReader.readFile(testJSONString)
    testFlock._1 should not equal None
    testFlock._2 should equal ("Flock ready.")
    testFlock._1.get.boids.head.position.x should equal (200)
    testFlock._1.get.boids.head.position.y should equal (100)
    testFlock._1.get.boids.head.velocity.x should equal(10)
    testFlock._1.get.boids.head.velocity.y should equal(10)
    testFlock._1.get.boids(2).position.x should equal(300)
    testFlock._1.get.boids(2).position.y should equal(350)
    testFlock._1.get.boids(2).velocity.x should equal(-10)
    testFlock._1.get.boids(2).velocity.y should equal(0)
    testFlock._1.get.flockSize should equal (6)
  }
  "JSON file decoding error" should "work correctly" in {
    val testJSONString = Source.fromFile("./src/test/resources/test2_decoding_error.json").mkString
    val testReader = new JSONReader
    val testFlock = testReader.readFile(testJSONString)
    testFlock._1 should equal (None)
    testFlock._2 should equal ("Error with decoding JSON file.")
  }

  "JSON file parsing error" should "work correctly" in {
    val testJSONString = Source.fromFile("./src/test/resources/test3_parsing_error.json").mkString
    val testReader = new JSONReader
    val testFlock = testReader.readFile(testJSONString)
    testFlock._1 should equal(None)
    testFlock._2 should equal("Error with parsing JSON file.")
  }

  "JSON invalid boid position error" should "work correctly" in {
    val testJSONString = Source.fromFile("./src/test/resources/test4_invalid_position.json").mkString
    val testReader = new JSONReader
    val testFlock = testReader.readFile(testJSONString)
    testFlock._1 should equal(None)
    testFlock._2.take(12) should equal("Invalid boid")
  }

  "JSON flock size error" should "work correctly" in {
    val testJSONString1 = Source.fromFile("./src/test/resources/test5_0_boids.json").mkString
    val testJSONString2 = Source.fromFile("./src/test/resources/test5_1_boid.json").mkString
    val testReader = new JSONReader
    val testFlock1 = testReader.readFile(testJSONString1)
    val testFlock2 = testReader.readFile(testJSONString2)
    testFlock1._1 should equal(None)
    testFlock1._2 should equal("A flock must have at least 2 boids.")
    testFlock2._1 should equal(None)
    testFlock2._2 should equal("A flock must have at least 2 boids.")
  }