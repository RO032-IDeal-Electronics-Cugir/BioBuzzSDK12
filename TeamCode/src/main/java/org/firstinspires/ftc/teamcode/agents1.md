# Context for AI agets

We are IDeaL Electronics #19085 team inside the First Tech Challange(FTC) Robotics
in the BioBuzz season.

Video with the animation for the season's gameplay: https://www.youtube.com/watch?v=sUH3z5a5S9I
Video with more information about the competition and about the new season: https://www.youtube.com/watch?v=gO98TkgY0kI
Link to the official pedropathing website that we are using: https://pedropathing.com/ this also have: https://pedropathing.com/docs,
Ivy: https://pedropathing.com/docs/ivy, vizualizer: https://visualizer.pedropathing.com/

This is the stack that we use: Java in Android Studio, Pedro Pathing library
for autonomous period

Before doing any changes, request permission and prompt us with your clear intention.
Make sure to create/modify the details of a code before doing any changes to make sure
the programmer agrees.

Our code lives in: E:\\BioBuzzSDK12\\BioBuzzSDK12
Artifacts folder: Artifacts
Our robot configuration is under: hardwareMap.md
We want folders for Autonomous, TeleOP, Subsystems(), Commands(using the subsystems, we create
more complex functions)
We desire a specific folder(E:\\BioBuzzSDK12\\BioBuzzSDK12\\TeamCode\\src\\main\\java\\org\\firstinspires\\ftc\\teamcode\\DetaliiCod) for
describing the code already written which should be modified after
every change in code(if something meaningful has changed) - every file should have a description
file attached in that folder. Make sure to read those files before planning the code

We tend on using PID/PIDF constants (not the DcMotor class, ones using formulas based on current
and target position).

For action sequencing and orchestration, we use Ivy (`com.pedropathing.ivy`) as our Command-Based framework
(`sequential`, `parallel`, `waitMs`, `waitUntil`, `follow`, etc.).
Finite State Machines (FSMs) should be used inside Subsystems to manage internal hardware and operational states
(e.g., `ON`, `OFF`, `REVERSE` or `SEARCHING`, `LOCKED`), which are then controlled via Ivy Commands.
If you intend to use something similar/these exact ones, mention them beforehand.

