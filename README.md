# Flock simulation

A flock simulation created as a Scala programming course project.

The simulation has sliders and multiple target modes for controlling the flock's movement. Additionally, the simulation has a scatter special effect.

Detailed documentation and instructions can be found in the file Project_document.pdf

## Tasks and progress logs

### Weeks 1-2
- [x] Implement M2DVector
- [x] Implement Boid
- [x] Implement Flock
- [x] Implement FlockSimulation
- [x] Plan additional features
- [x] Implement JSON file handling

### Weeks 3-4
- [x] Plan GUI implementation (at the beginning of week 3 at the latest)
- [x] Implement GUI

### Weeks 5-6
- [x] GUI polishing
- [x] Add GUI JSON error messages
- [x] Implement additional flock movement features
- [x] Testing and bug fixing
- [x] Fix angle method

### Weeks 7-8
- [x] Finalize project files
- [x] Check project instructions
- [x] Write document
- [x] **Sumbit project**

### Weeks 1-2 progress
I implemented classes M2DVector, Boid, Flock and Simulation. All of them have the planned functionalities (some methods from the original plan have changed). I also added basic unit tests and created a simple testing GUI for testing the flock's movement. The biggest issue was that the flock got stuck at the edges of the simulation area. I fixed it with adding a changing target that the flock approaches, which made the flock's movement more natural. I implemented JSON file handling for an error-free file, but it lacks proper error handling, which I will add in the next sprint. Overall, the project's progress matches the planned timetable.

Project workload so far: 20h

### Weeks 3-4 progress
I added JSON error handling, which was left from the previous sprint. I implemented a first version of the program's GUI that has most of the planned functionalities. It still lacks JSON error messages. I didn't have time to implement the additional flock movement features, so I have to add them during the next sprint. One issue was a distracting flicker in the flock's movement. I fixed it by using the previous speed vector in the calculation of the boid positions and by limiting the value ranges the user can select. Getting the different parts of the program to work with each other in the GUI was a bit tricky and I had to make some changes to, for example, the Simulation class. The project is a bit behind schedule, but I will have more time during the next sprint.

Project workload so far: 40h

### Weeks 5-6 progress
I fixed the angle method and overlapping boids issue, added JSON error messages to the GUI and added the additional flock movement special features. Additionally, I tested my program and fixed bugs. The biggest problem was that with some of the special features, the user was able to make changes to other parts of the simulation that caused an error. I solved the problem by limiting what the user can do when using the special effects. Fixing the overlapping boids issue was also a bit tricky, but I was able to change the logic of the algorithm to work better with boids that are close to each other. The project's progress matches the planned timetable.

Project workload so far: 60h

### Weeks 7-8 progress
I finalized the project files, tested the program and fixed some bugs, updated the UML diagram and wrote the final document. After that, I submitted my project. I did not have any major problems, but overall, this sprint was a bit more time-consuming than I had estimated. The project's progress mathces the planned timetable in the sense that I was able to submit it in time to get the small bonus to the grade.

Total project workload: 85h


