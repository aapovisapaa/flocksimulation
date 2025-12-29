package JSONhandling

import io.circe.generic.auto.*
import cats.syntax.either.*
import flockSimulation.{Flock, M2DVector}
import io.circe.*

import scala.collection.mutable.ArrayBuffer

case class Flocks(flocks: List[Flock1])
case class Flock1(boids: List[Boid1])
case class Boid1(id: Int, position: (Int, Int), velocity: (Int, Int))

class JSONReader:
  //Case class for handling files with invalid boid positions
  private case class InvalidBoidData(description: String)
    extends java.lang.Exception(description)
  
  //Takes as input a string
  //Reads the positions and velocities of boids from input JSON string
  //Returns an (Option[Flock], String) tuple
  def readFile(jsonString: String): (Option[Flock], String) =
    try
      val decodedFlock = parser.decode[Flock1](jsonString)
      decodedFlock match
        case Right(flock) =>
          flock.boids.foreach(boid=>
            if (boid.position._1 < 0) || (boid.position._1 > 600) then
              throw InvalidBoidData("Invalid boid position. Boid " + boid.id + " has invalid x-coordinate " + boid.position._1 + ".")
            else if (boid.position._2 < 0) || (boid.position._2 > 600) then
              throw InvalidBoidData("Invalid boid position. Boid " + boid.id + " has invalid y-coordinate " + boid.position._1 + ".")
          )
          val result = Flock(ArrayBuffer())
          flock.boids.foreach(boid => result.addBoid(M2DVector(boid.position._1, boid.position._2), M2DVector(boid.velocity._1, boid.velocity._2)))
          if result.flockSize <= 1 then
            (None, "A flock must have at least 2 boids.")
          else
            (Some(result), "Flock ready.")
        case Left(err) =>
          if err.getMessage.take(15) == "DecodingFailure" then //Two possible cases, DecodingFailure or ParsingFailure
            (None, "Error with decoding JSON file.")
          else
            (None, "Error with parsing JSON file.")
    catch
      case InvalidBoidData(a) =>
        (None, a)
      case _ =>
        (None, "Unexpected error with JSON file.")
  end readFile

