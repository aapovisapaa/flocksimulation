package GUI

import GUI.Main.stage
import JSONhandling.JSONReader
import flockSimulation.{Boid, Flock, Simulation}
import scalafx.animation.AnimationTimer
import scalafx.application.JFXApp3
import scalafx.collections.ObservableBuffer
import scalafx.scene.Scene
import scalafx.scene.control.Alert.AlertType
import scalafx.scene.control.*
import scalafx.scene.layout.{HBox, Pane, VBox}
import scalafx.scene.paint.Color
import scalafx.scene.shape.Polygon
import scalafx.scene.text.Font
import scalafx.stage.FileChooser
import scalafx.stage.FileChooser.ExtensionFilter

import java.io.File
import scala.io.Source
import scala.language.postfixOps

//Flock simulation GUI
object Main extends JFXApp3:

  def start() =
    stage = new JFXApp3.PrimaryStage:
      title = "Flock Simulation"
      width = 800
      height = 600
      resizable = false
    val root = new HBox()
    val scene = Scene(parent = root)
    stage.scene = scene

    val activeSimulation: Simulation = Simulation(Array())

    //Helper variable for target modes
    var followMouseMovements: Boolean = false

    //Simulation area
    val simulation = new Pane {
      minWidth = 600
      maxWidth = 600
      //Event listener for target modes follow the leader and scatter
      onMouseMoved = (event) => {
        if followMouseMovements then
          activeSimulation.currentTarget.x = event.getX
          activeSimulation.currentTarget.y = event.getY
      }
    }

    //Menu with sliders and buttons
    val menu = new VBox {
      minWidth = 200
      style = "-fx-background-color : lightgray;"
      spacing = 30
    }

    //Part of the menu with simulation rule sliders
    val sliderMenu = new VBox {
      minWidth = 200
      style = "-fx-background-color : lightgray;"
    }

    //Part of the menu with special features (automatic scatter and target mode selection)
    val specialFeaturesMenu = new VBox {
      minWidth = 200
      style = "-fx-background-color : lightgray;"
    }

    //Part of the menu with play, pause and load new flock buttons
    val simulationControlsMenu = new VBox {
      minWidth = 200
      style = "-fx-background-color : lightgray;"
    }

    //Menu titles
    val simulationRulesTitle = Label("Simulation rules:")
    val specialFeaturesTitle = Label("Special features:")
    val simulationControlsTitle = Label("Simulation control:")
    simulationRulesTitle.font = new Font("Arial", 20)
    specialFeaturesTitle.font = new Font("Arial", 20)
    simulationControlsTitle.font = new Font("Arial", 20)

    //Simulation rule labels
    val separationLabel = Label("Separation: " + activeSimulation.separation)
    val alignmentLabel = Label("Alignment: " + activeSimulation.alignment)
    val cohesionLabel = Label("Cohesion: " + activeSimulation.cohesion)
    val speedLimitLabel = Label("Boid speed limit: " + activeSimulation.maxSpeedCoefficient*5) //This is multiplied by 5 to make the visible value 1
    separationLabel.font = new Font("Arial", 16)
    alignmentLabel.font = new Font("Arial", 16)
    cohesionLabel.font = new Font("Arial", 16)
    speedLimitLabel.font = new Font("Arial", 16)

    val targetModeLabel = Label("Selected target mode:")
    targetModeLabel.font = new Font("Arial", 16)

    //Simulation rule sliders
    val separationSlider = Slider(0.5, 2, 1)
    val alignmentSlider = Slider(0, 6, 1)
    val cohesionSlider = Slider(0, 3, 1)
    val speedLimitSlider = Slider(0, 0.4, 0.2)
    val sliders = Array(separationSlider, alignmentSlider, cohesionSlider, speedLimitSlider)
    activeSimulation.separation = separationSlider.value()
    activeSimulation.alignment = alignmentSlider.value()
    activeSimulation.cohesion = cohesionSlider.value()
    activeSimulation.maxSpeedCoefficient = speedLimitSlider.value()

    //Event listeners for changing the values of the simulation rules with sliders
    separationSlider.value.onChange { (source, oldValue, newValue) =>
      activeSimulation.separation = newValue.doubleValue()
      separationLabel.setText("Separation: " + (activeSimulation.separation*100).toInt/100.0)
    }
    alignmentSlider.value.onChange { (source, oldValue, newValue) =>
      activeSimulation.alignment = newValue.doubleValue()
      alignmentLabel.setText("Alignment: " + (activeSimulation.alignment*100).toInt/100.0)
    }
    cohesionSlider.value.onChange { (source, oldValue, newValue) =>
      activeSimulation.cohesion = newValue.doubleValue()
      cohesionLabel.setText("Cohesion: " + (activeSimulation.cohesion*100).toInt/100.0)
    }
    speedLimitSlider.value.onChange { (source, oldValue, newValue) =>
      activeSimulation.maxSpeedCoefficient = newValue.doubleValue()
      speedLimitLabel.setText("Boid speed limit: " + (activeSimulation.maxSpeedCoefficient*5*100).toInt/100.0)
    }

    //Helper function for restoring simulation rule sliders to default values
    def restoreCoefficients(): Unit =
      activeSimulation.separation = 1; separationSlider.setValue(1)
      activeSimulation.alignment = 1; alignmentSlider.setValue(1)
      activeSimulation.cohesion = 1; cohesionSlider.setValue(1)
      activeSimulation.maxSpeedCoefficient = 0.2; speedLimitSlider.setValue(0.2)

    val restoreCoefficientsButton = new Button("Restore default coefficients"):
      onAction = (event) => restoreCoefficients()

    //Button for changing starting position by loading new flock
    val newFlockButton = Button("Load new flock")

    val playButton = new Button("Start simulation"):
      onAction = (event) => if !activeSimulation.isActive then activeSimulation.isActive = true

    val pauseButton = new Button("Stop simulation"):
      onAction = (event) => if activeSimulation.isActive then activeSimulation.isActive = false

    //Choice box for changing active target mode
    val targetModes = new ChoiceBox[String] {
      items = ObservableBuffer("Changing target", "Follow the leader (cursor)", "Scatter (with cursor)", "Target mode off")
      value = "Changing target"
    }

    //Automatic scatter special effect button
    val scatterButton = new Button("Scatter flock"):
      onAction = (event) =>
        if activeSimulation.flocks.nonEmpty then //This makes sure that the program cannot get stuck by starting a scatter without a flock
          if activeSimulation.scatterTimer == 0 then
            activeSimulation.scatterTimer = 45
            sliders.foreach(_.disable = true)
            restoreCoefficientsButton.disable = true
            newFlockButton.disable = true
            targetModes.disable = true

    //Helper variable for checking if automatic scatter effect is ending
    var scatterEnding: Boolean = false

    //Checks the status of automatic scatter effect and enables controls if scatter is ending
    def scatterCheck(): Unit =
      if scatterEnding then
        sliders.foreach(_.disable = false)
        restoreCoefficientsButton.disable = false
        newFlockButton.disable = false
        targetModes.disable = false
        scatterEnding = false
      if activeSimulation.scatterTimer == 1 then
        scatterEnding = true

    //Helper function for changing target mode
    //Takes as input boolean values and one integer
    //Changes simulation variables and disables or enables controls
    def changeTargetMode(a: Boolean, b: Int, c: Boolean, d: Boolean, e: Boolean): Unit =
      followMouseMovements = a
      activeSimulation.targetApproachingCoefficient = b
      activeSimulation.targetUpdating = c
      activeSimulation.manualScatterMode = d
      sliders.foreach(_.disable = e)
      restoreCoefficientsButton.disable = e
      newFlockButton.disable = e
      scatterButton.disable = e

    //Event listener for changing active target mode
    targetModes.onAction = (event) => {
      targetModes.value.value match
        case "Changing target" =>
          changeTargetMode(false, 1, true, false, false)
          activeSimulation.currentTarget.x = 100
          activeSimulation.currentTarget.y = 100
        case "Follow the leader (cursor)" =>
          changeTargetMode(true, 1, false, false, true)
        case "Scatter (with cursor)" =>
          activeSimulation.currentTarget.x = 700 //This prevents an unplanned automatic scatter effect when changing to manual scatter mode
          activeSimulation.currentTarget.y = 700 //by temporarily moving the target outside the simulation area
          changeTargetMode(true, 1, false, true, true)
        case "Target mode off" =>
          changeTargetMode(false, 0, true, false, false)
          activeSimulation.currentTarget.x = 100
          activeSimulation.currentTarget.y = 100
    }

    //Helper function for drawing boids
    //Takes as input a boid and returns a Polygon (triangle)
    def drawBoid(boid: Boid): Polygon =
      new Polygon:
        fill = Color.DarkBlue
        points.addAll(
          boid.position.x,
          boid.position.y - 20,
          boid.position.x - 5,
          boid.position.y,
          boid.position.x + 5,
          boid.position.y
        )
        rotate = boid.velocity.angle

    //Updates the positions of boids
    //Draws boids with triangles and rotates them based on the direction angles of boid velocity vectors
    def moveBoids(): Unit =
      if activeSimulation.flocks.nonEmpty then
        scatterCheck()
        activeSimulation.moveBoidsToNewPositions(activeSimulation.flocks.head)
        val NewBoids = activeSimulation.flocks.head.boids.map(drawBoid)
        simulation.children.clear()
        NewBoids.foreach( a => simulation.children += a)

    //Helper variable for checking if the user has loaded a flock
    var hasFirstFlock = false

    //Changes the flock and draws its boids when new flock is loaded from a JSON file
    //Takes as input a Flock
    def updateFlock(f: Flock): Unit =
      if !hasFirstFlock then //Enable controls when first flock is loaded
        sliders.foreach(_.disable = false)
        restoreCoefficientsButton.disable = false
        scatterButton.disable = false
        playButton.disable = false
        pauseButton.disable = false
        targetModes.disable = false
        hasFirstFlock = true

      activeSimulation.flocks = Array(f)
      val NewBoids = activeSimulation.flocks.head.boids.map(drawBoid)
      simulation.children.clear()
      activeSimulation.isActive = false
      restoreCoefficients()
      NewBoids.foreach(a => simulation.children += a)

    //FileChooser button
    val fileChooserButton = ButtonType("Choose JSON file")

    //Default flock button
    val defaultFlockButton = ButtonType("Use default flock")

    //Alert window for loading new flock
    val selectFileAlert = new Alert(AlertType.Confirmation):
      initOwner(stage)
      title = "Starting position selection"
      headerText = "You can load the default flock or use your own JSON file."
      graphic = null
      buttonTypes = Array(fileChooserButton, defaultFlockButton, ButtonType.Cancel)

    //Error messages for Filechooser
    //Takes as parameters error message string and a boolean value that determines if the message includes a default ending
    def errorMessage(m: String, d: Boolean) = new Alert(AlertType.Confirmation):
      initOwner(stage)
      title = "Error"
      if d then
        headerText = m + " Please check JSON file and try again."
      else
        headerText = m
      graphic = null
      buttonTypes = Array(ButtonType.Close)

    //Helper method for selecting a file
    def selectFile(): Option[File] =
      val fileChooser = new FileChooser:
        initialDirectory = new File(".")
        extensionFilters.add(ExtensionFilter("JSON", "*.json")) // User can only select JSON files
      val selectedFile = fileChooser.showOpenDialog(stage)
      if selectedFile != null then
        Some(selectedFile)
      else
        None

    val JSONReader1 = new JSONReader

    //Event listener for select JSON file button
    newFlockButton.onAction = (event) =>
      val result = selectFileAlert.showAndWait()
      result match
        case Some(button) =>
          if button == fileChooserButton then
            selectFile() match
              case Some(file) =>
                val result: (Option[Flock], String) = JSONReader1.readFile(Source.fromFile(file).mkString)
                result match
                  case (Some(f),a) => updateFlock(f)
                  case (None, a) => errorMessage(a, true).showAndWait()
              case None => errorMessage("No file selected. Please try again.", false).showAndWait()
          else if button == defaultFlockButton then JSONReader1.readFile(Source.fromFile("./src/main/resources/default_flock.json").mkString) match
            case (Some(f),a) => updateFlock(f)
            case (None, a) => errorMessage(a, true).showAndWait()
        case _ => errorMessage("Unexpected error occurred. Please try again.", false).showAndWait()

    //AnimationTimer for updating boid positions 60 times per second
    var lastTime = 0L
    val updateInterval = 16666666L
    val timer = AnimationTimer(t => {
      if (t-lastTime >= updateInterval) {
        lastTime = t
        if activeSimulation.isActive then
          moveBoids()
      }
    })
    timer.start()

    //Disable other features before loading first flock
    sliders.foreach(_.disable = true)
    restoreCoefficientsButton.disable = true
    scatterButton.disable = true
    playButton.disable = true
    pauseButton.disable = true
    targetModes.disable = true

    root.children += simulation
    root.children += menu

    menu.children += sliderMenu
    menu.children += specialFeaturesMenu
    menu.children += simulationControlsMenu

    sliderMenu.children += simulationRulesTitle
    sliderMenu.children += separationLabel; sliderMenu.children += separationSlider
    sliderMenu.children += alignmentLabel; sliderMenu.children += alignmentSlider
    sliderMenu.children += cohesionLabel; sliderMenu.children += cohesionSlider
    sliderMenu.children += speedLimitLabel; sliderMenu.children += speedLimitSlider
    sliderMenu.children += restoreCoefficientsButton

    specialFeaturesMenu.children += specialFeaturesTitle
    specialFeaturesMenu.children += scatterButton
    specialFeaturesMenu.children += targetModeLabel
    specialFeaturesMenu.children += targetModes

    simulationControlsMenu.children += simulationControlsTitle
    simulationControlsMenu.children += newFlockButton
    simulationControlsMenu.children += playButton
    simulationControlsMenu.children += pauseButton
  end start
end Main

