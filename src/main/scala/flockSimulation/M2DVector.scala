package flockSimulation

//Mutable 2D vector with addition, subtraction, scaling, length and direction angle methods
class M2DVector(var x: Double, var y: Double):
  //Calculates the sum of this vector and the input vector
  //Returns a new M2DVector
  def plus(v: M2DVector) = new M2DVector(x + v.x, y + v.y)

  //Subtracts the input vector from this vector
  //Returns a new M2DVector
  def minus(v: M2DVector) = new M2DVector(x - v.x, y - v.y)

  //Scales this vector with the input Double
  //Returns a new M2DVector
  //Returns a zero vector in case scaleFactor = 0
  def scale(scaleFactor: Double) = new M2DVector(x * scaleFactor, y * scaleFactor)

  //Calculates the Euclidean length of this vector
  //Returns a Double
  def length: Double = scala.math.sqrt(x * x + y * y)

  //Calculates the direction angle of this vector
  //The direction angle is defined clockwise starting at the direction of the negative y-axis
  //Returns direction angle in degrees as a Double
  def angle: Double =
    val tempAngle = scala.math.atan2(-y, x) //Taking into account that the y-axis direction is reversed
    val clockwiseAngle = (-tempAngle + scala.math.Pi / 2) % (2 * scala.math.Pi)  //Changing the angle's starting position and direction
    if clockwiseAngle < 0 then scala.math.toDegrees(clockwiseAngle + 2 * scala.math.Pi)
    else scala.math.toDegrees(clockwiseAngle)
