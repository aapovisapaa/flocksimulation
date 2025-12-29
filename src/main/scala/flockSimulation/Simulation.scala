package flockSimulation

import scala.language.postfixOps
import scala.util.Random

//Simulation instance
//Contains information about the simulation's current status
//Has simulation rule methods separation, alignment and cohesion for calculating boid positions with the simple vehicle model (Source: Craig Reynolds)
//Has methods for the simulation's special features, limiting the positions and velocities of boids, and updating the positions of boids
//Many of the methods could have been private, but they are public to make testing easier
class Simulation(var flocks: Array[Flock]):
  var isActive: Boolean = false
  private val randomGenerator = new Random()

  //Simulation rule coefficients. The user can edit the flock's movement by changing these coefficients
  var separation: Double = 1
  var alignment: Double = 1
  var cohesion: Double = 1
  var maxSpeedCoefficient: Double = 0.2

  //Target mode variables
  var targetApproachingCoefficient: Double = 1
  var targetUpdating: Boolean = true
  var currentTarget: M2DVector = M2DVector(100, 100)
  var targetTimer: Int = 5

  //Scatter mode helper variables
  private var targetApproachingCoefficient1: Double = 1
  private var separation1: Double = 1
  var scatterTimer: Int = 0
  var manualScatterMode: Boolean = false

  //Takes as input the boid that is calculating separation and its flock
  //Returns a M2DVector
  def calculateSeparation(b: Boid, f: Flock): M2DVector =
    var separationVector: M2DVector = new M2DVector(0,0)
    for boid <- f.boids do
      if b != boid then
        val distance = boid.position.minus(b.position).length
        if boid.position.minus(b.position).length < 25*separation then //For every boid that is inside a distance limit
          separationVector = separationVector minus boid.position.minus(b.position).scale(200*separation/(distance * distance)) //Move this boid away
        end if
      end if
    end for
    separationVector
  end calculateSeparation

  //Takes as input the boid that is calculating alignment and its flock
  //Returns a M2DVector
  def calculateAlignment(b: Boid, f: Flock): M2DVector =
    var avgVelocity: M2DVector = new M2DVector(0,0)
    for boid <- f.boids do
      if b != boid then
        avgVelocity = avgVelocity plus boid.velocity
      end if
    avgVelocity = avgVelocity.scale(1.toDouble/(f.flockSize - 1))
    (avgVelocity minus b.velocity).scale(0.125) //Change the velocity of this boid to match the average velocity of other boids in the flock
  end calculateAlignment

  //Takes as input the boid that is calculating cohesion and its flock
  //Returns a M2DVector
  def calculateCohesion(b: Boid, f: Flock): M2DVector =
    var avgPosition: M2DVector = new M2DVector(0,0)
    for boid <- f.boids do
      if b != boid then
        avgPosition = avgPosition plus boid.position
      end if
    avgPosition = avgPosition.scale(1.toDouble/(f.flockSize - 1))
    (avgPosition minus b.position).scale(0.02) //Move this boid towards the average position of other boids in the flock
  end calculateCohesion

  //This method bounds the positions of the boids so that the flock stays in the simulation area
  //When a boid is too close to an edge of the view, moves the boid away from the edge
  //Takes as input a boid and returns a M2DVector
  def limitPosition(b: Boid): M2DVector =
    val positionLimitVector = new M2DVector(0, 0)
    val xMin = 80; val xMax = 520; val yMin = 80; val yMax = 520
    if b.position.x < xMin then positionLimitVector.x = 15
    if b.position.x > xMax then positionLimitVector.x = -15
    if b.position.y < yMin then positionLimitVector.y = 15
    if b.position.y > yMax then positionLimitVector.y = -15
    positionLimitVector
  end limitPosition

  //Limits the velocity of a boid with a defined maximum speed that is calculated from the maxSpeedCoefficient
  //Takes as input a boid
  def limitVelocity(b: Boid): Unit =
    val limit = 100*maxSpeedCoefficient
    if b.velocity.length > limit then
      b.velocity = b.velocity.scale(limit / b.velocity.length)
  end limitVelocity

  //Takes as input a boid
  //Moves the boid towards the target or away from it, depending on which target mode is selected
  //Returns a M2DVector
  def approachTarget(b: Boid): M2DVector =
    if manualScatterMode then
      if (b.position minus currentTarget).length < 100 then //Manual scatter mode only affects boids that are close to the target
        (currentTarget minus b.position).scale(0.2).scale(targetApproachingCoefficient).scale(-10)
      else
        M2DVector(0,0)
    else
      (currentTarget minus b.position).scale(0.2).scale(targetApproachingCoefficient)
  end approachTarget

  //Updates the target when the target timer reaches 0 and resets the target timer
  //If the timer is not at 0, reduces the time left in the timer by 1
  def updateTarget(): Unit =
    if targetUpdating then
      if targetTimer == 0 then
        var done = false
        val previousTarget = new M2DVector(currentTarget.x, currentTarget.y)
        while !done do
          currentTarget.x = randomGenerator.nextInt(500) + 50
          currentTarget.y = randomGenerator.nextInt(500) + 50
          if scala.math.abs(previousTarget.x - currentTarget.x) > 240 || (scala.math.abs(previousTarget.y - currentTarget.y) > 240) then // this check makes sure that the flock moves to a different position when the target is updated
            done = true
        end while
        targetTimer = (24/maxSpeedCoefficient).toInt
      else
        targetTimer -= 1
      end if
  end updateTarget

  //Checks if an automatic scatter effect is in progress
  //If the user has started a scatter, saves the previous separation and targetapproaching values
  //If a scatter effect is ending, reverts separation and targetapproaching back to the saved previous values
  def updateScatter(): Unit =
    if scatterTimer == 45 then
      targetApproachingCoefficient1 = targetApproachingCoefficient
      separation1 = separation
      separation = 10
      targetApproachingCoefficient = 0
      scatterTimer -= 1
    else if scatterTimer > 1 then
      scatterTimer -= 1
    else if scatterTimer == 1 then
      targetApproachingCoefficient = targetApproachingCoefficient1
      separation = separation1
      scatterTimer -= 1

  //Takes as input a flock
  //Checks if scatter effect is in progress
  //For each boid in the flock:
  //-calculates the weighted sum of separation, alignment and cohesion vectors and updates the velocity
  //-bounds the position, approaches target depending on selected target mode and limits velocity
  //-updates position
  //Updates the target once
  def moveBoidsToNewPositions(f: Flock): Unit =
    updateScatter()

    val sumVectors: Array[M2DVector] = Array.fill(f.flockSize)(M2DVector(0,0))
    for boid <- f.boids.zipWithIndex do
      object CalculateSumV extends Thread:
        override def run(): Unit =
          val v1 = calculateSeparation(boid._1, f).scale(separation)
          val v2 = calculateAlignment(boid._1, f).scale(alignment)
          val v3 = calculateCohesion(boid._1, f).scale(cohesion)
          sumVectors(boid._2) = v1 plus v2 plus v3
      end CalculateSumV
      Thread(CalculateSumV).start()
    end for

    for boid <- f.boids.zipWithIndex do
      object MoveBoid extends Thread:
        override def run(): Unit =
          boid._1.velocity = boid._1.velocity plus (boid._1.velocity.scale(0.2) plus sumVectors(boid._2).scale(0.8)).scale(0.2) //Use previous speed vector to make boid movement changes smoother
          boid._1.velocity = boid._1.velocity plus limitPosition(boid._1).scale(0.2)
          boid._1.velocity = boid._1.velocity plus approachTarget(boid._1).scale(0.2)
          limitVelocity(boid._1)
          boid._1.position = boid._1.position plus boid._1.velocity.scale(0.2) //Scaling with 0.2 makes boid movement smooth
      end MoveBoid
      Thread(MoveBoid).start()
    end for
    updateTarget()
  end moveBoidsToNewPositions