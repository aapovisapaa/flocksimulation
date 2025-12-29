package flockSimulation
//Simplified version of a boid in the simple vehicle model (source: Craig Reynolds)
//Boid class has only position and velocity vector variables because in this simulation
//all boids have the same mass, boid velocities are limited in the Simulation class
//and the orientation of a boid is calculated from its velocity vector
class Boid(var position: M2DVector, var velocity: M2DVector)
