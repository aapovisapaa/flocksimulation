package flockSimulation

import scala.collection.mutable.ArrayBuffer

//A flock of boids in the simulation
//Has methods for checking the flock's size and adding a new boid to the flock
class Flock(var boids: ArrayBuffer[Boid]):
  def flockSize: Int = boids.size
  def addBoid(position: M2DVector, velocity: M2DVector): Unit =
    boids += Boid(position, velocity)
  