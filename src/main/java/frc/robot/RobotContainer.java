// Copyright 2021-2025 FRC 6328
// http://github.com/Mechanical-Advantage
//
// This program is free software; you can redistribute it and/or
// modify it under the terms of the GNU General Public License
// version 3 as published by the Free Software Foundation or
// available in the root directory of this project.
//
// This program is distributed in the hope that it will be useful,
// but WITHOUT ANY WARRANTY; without even the implied warranty of
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
// GNU General Public License for more details.

package frc.robot;

import static frc.robot.subsystems.vision.VisionConstants.*;

import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.geometry.Pose3d;
import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.math.geometry.Rotation3d;
import edu.wpi.first.wpilibj.GenericHID;
import edu.wpi.first.wpilibj.XboxController;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Commands;
import edu.wpi.first.wpilibj2.command.InstantCommand;
import edu.wpi.first.wpilibj2.command.button.CommandXboxController;
import frc.robot.commands.DriveCommands;
import frc.robot.generated.TunerConstants;
import frc.robot.subsystems.drive.Drive;
import frc.robot.subsystems.drive.GyroIO;
import frc.robot.subsystems.drive.GyroIOPigeon2;
import frc.robot.subsystems.drive.ModuleIO;
import frc.robot.subsystems.drive.ModuleIOSim;
import frc.robot.subsystems.drive.ModuleIOTalonFX;
import frc.robot.subsystems.vision.Vision;
import frc.robot.subsystems.vision.VisionIO;
import frc.robot.subsystems.vision.VisionIOPhotonVision;
import frc.robot.subsystems.vision.VisionIOPhotonVisionSim;
import frc.robot.util.Enums.*;

import org.littletonrobotics.junction.AutoLogOutput;
import org.littletonrobotics.junction.networktables.LoggedDashboardChooser;

import com.pathplanner.lib.auto.AutoBuilder;
import com.pathplanner.lib.auto.NamedCommands;

/**
 * This class is where the bulk of the robot should be declared. Since
 * Command-based is a
 * "declarative" paradigm, very little robot logic should actually be handled in
 * the {@link Robot}
 * periodic methods (other than the scheduler calls). Instead, the structure of
 * the robot (including
 * subsystems, commands, and button mappings) should be declared here.
 */
public class RobotContainer {
    // Subsystems
    private final Drive drive;

    @SuppressWarnings("unused")
    private final Vision vision;


    // Controller
    private final CommandXboxController driverController = new CommandXboxController(0);
    // private final Joystick buttonBox1 = new Joystick(1);
    // private final Joystick buttonBox2 = new Joystick(2);
    // private final ButtonBoard buttonBoard;

    // Dashboard inputs
    private final LoggedDashboardChooser<Command> autoChooser;

    private double driverOverridePercentage = 1;
    private double currentPercentage = 1;

    @AutoLogOutput(key = "ComponentPoses/ElevatorStage1")
    public static Pose3d elevatorStage1Pose = new Pose3d(0, 0, 0, new Rotation3d());

    @AutoLogOutput(key = "ComponentPoses/ElevatorStage2")
    public static Pose3d elevatorStage2Pose = new Pose3d(0, 0, 0, new Rotation3d());

    @AutoLogOutput(key = "ComponentPoses/ElevatorCarriage")
    public static Pose3d elevatorCarriagePose = new Pose3d(0, 0, 0, new Rotation3d());

    public static final double coralConeBaseHeight = 0.445;

    @AutoLogOutput(key = "ComponentPoses/CoralCone")
    public static Pose3d coralConePose = new Pose3d(0.349, 0.096, coralConeBaseHeight, new Rotation3d());

    public static final double algaeAcquirerBaseHeight = 0.188;
    @AutoLogOutput(key = "ComponentPoses/AlgaeAcquirer")
    public static Pose3d algaeAcquirerPose = new Pose3d(0.37, 0.1, 0.188, new Rotation3d());

    /**
     * The container for the robot. Contains subsystems, OI devices, and commands.
     */
    public RobotContainer() {
        switch (Constants.currentMode) {
            case REAL:
                // Real robot, instantiate hardware IO implementations
                drive = new Drive(
                        new GyroIOPigeon2(),
                        new ModuleIOTalonFX(TunerConstants.FrontLeft),
                        new ModuleIOTalonFX(TunerConstants.FrontRight),
                        new ModuleIOTalonFX(TunerConstants.BackLeft),
                        new ModuleIOTalonFX(TunerConstants.BackRight));
                vision = new Vision(
                        drive::addVisionMeasurement,
                        new VisionIOPhotonVision(camera1Name, robotToCamera1),
                        new VisionIOPhotonVision(camera2Name, robotToCamera2),
                        new VisionIOPhotonVision(camera3Name, robotToCamera3),
                        new VisionIOPhotonVision(camera4Name, robotToCamera4));

                break;

            case SIM:
                // Sim robot, instantiate physics sim IO implementations
                drive = new Drive(
                        new GyroIO() {
                        },
                        new ModuleIOSim(TunerConstants.FrontLeft),
                        new ModuleIOSim(TunerConstants.FrontRight),
                        new ModuleIOSim(TunerConstants.BackLeft),
                        new ModuleIOSim(TunerConstants.BackRight));
                vision = new Vision(
                        drive::addVisionMeasurement,
                        new VisionIOPhotonVisionSim(camera1Name, robotToCamera1,
                                drive::getPose));

                break;

            default:
                // Replayed robot, disable IO implementations
                drive = new Drive(
                        new GyroIO() {
                        },
                        new ModuleIO() {
                        },
                        new ModuleIO() {
                        },
                        new ModuleIO() {
                        },
                        new ModuleIO() {
                        });
                vision = new Vision(drive::addVisionMeasurement, new VisionIO() {});

        }

      

        

        // Set up auto routines
        autoChooser = new LoggedDashboardChooser<>("Auto Choices", AutoBuilder.buildAutoChooser());


        // // Set up SysId routines
        // autoChooser.addOption(
        // "Drive Wheel Radius Characterization",
        // DriveCommands.wheelRadiusCharacterization(drive));
        // autoChooser.addOption(
        // "Drive Simple FF Characterization",
        // DriveCommands.feedforwardCharacterization(drive));
        // autoChooser.addOption(
        // "Drive SysId (Quasistatic Forward)",
        // drive.sysIdQuasistatic(SysIdRoutine.Direction.kForward));
        // autoChooser.addOption(
        // "Drive SysId (Quasistatic Reverse)",
        // drive.sysIdQuasistatic(SysIdRoutine.Direction.kReverse));
        // autoChooser.addOption(
        // "Drive SysId (Dynamic Forward)",
        // drive.sysIdDynamic(SysIdRoutine.Direction.kForward));
        // autoChooser.addOption(
        // "Drive SysId (Dynamic Reverse)",
        // drive.sysIdDynamic(SysIdRoutine.Direction.kReverse));

        // autoChooser.addOption(
        // "Elevator SysId (Quasistatic Forward)",
        // elevator.sysIdQuasistatic(SysIdRoutine.Direction.kForward));
        // autoChooser.addOption(
        // "Elevator SysId (Quasistatic Reverse)",
        // elevator.sysIdQuasistatic(SysIdRoutine.Direction.kReverse));
        // autoChooser.addOption(
        // "Elevator SysId (Dynamic Forward)",
        // elevator.sysIdDynamic(SysIdRoutine.Direction.kForward));
        // autoChooser.addOption(
        // "Elevator SysId (Dynamic Reverse)",
        // elevator.sysIdDynamic(SysIdRoutine.Direction.kReverse));

        SmartDashboard.putData(
                "Test Command",
                new InstantCommand(
                        () -> {
                            System.out.println("Test Command");
                        }));
        // Configure the button bindings
        configureButtonBindings();
        // buttonBoard = new ButtonBoard(buttonBox1, buttonBox2, elevator, coralCone,
        // algaeAcquirer, climber);
        // buttonBoard.configureButtonBindings();

    }

    /**
     * Use this method to define your button->command mappings. Buttons can be
     * created by
     * instantiating a {@link GenericHID} or one of its subclasses ({@link
     * edu.wpi.first.wpilibj.Joystick} or {@link XboxController}), and then passing
     * it to a {@link
     * edu.wpi.first.wpilibj2.command.button.JoystickButton}.
     */
    private void configureButtonBindings() {
        // Default command, normal field-relative drive
        drive.setDefaultCommand(
                DriveCommands.joystickDrive(
                        drive,
                        () -> -driverController.getLeftY(),
                        () -> -driverController.getLeftX(),
                        () -> -driverController.getRightX()));

        driverController.axisGreaterThan(XboxController.Axis.kRightTrigger.value, 0).whileTrue(
                DriveCommands.strafe(drive, () -> -driverController.getRightTriggerAxis()));
        driverController.axisGreaterThan(XboxController.Axis.kLeftTrigger.value, 0).whileTrue(
                DriveCommands.strafe(drive, () -> driverController.getLeftTriggerAxis()));

        // Lock to 0° when A button is held
        // driverController
        //         .a()
        //         .whileTrue(
        //                 DriveCommands.joystickDriveAtAngle(
        //                         drive,
        //                         () -> -driverController.getLeftY(),
        //                         () -> -driverController.getLeftX(),
        //                         () -> new Rotation2d()));

        // Switch to X pattern when X button is pressed
        driverController.x().onTrue(Commands.runOnce(drive::stopWithX, drive));

        // Reset gyro to 0° when B button is pressed
        driverController
                .b()
                .onTrue(
                        Commands.runOnce(
                                () -> drive.setPose(
                                        new Pose2d(drive.getPose()
                                                .getTranslation(),
                                                new Rotation2d())),
                                drive)
                                .ignoringDisable(true));

        // driverController
        //         .leftBumper()
        //         .onTrue(
        //                 new InstantCommand(() -> {
        //                     elevator.manualUp();
        //                 }));

        // driverController
        //         .leftTrigger()
        //         .onTrue(
        //                 new InstantCommand(() -> {
        //                     elevator.manualDown();
        //                 }));

        driverController.rightBumper()
                .onTrue(new InstantCommand(() -> {
                    driverOverridePercentage = 0.3;
                }))
                .onFalse(new InstantCommand(() -> {
                    driverOverridePercentage = 1.0;
                }));
    }

    /**
     * Use this to pass the autonomous command to the main {@link Robot} class.
     *
     * @return the command to run in autonomous
     */
    public Command getAutonomousCommand() {
        // return new AutoAlignCommand(drive, Destination.REEF_2_LEFT);
        return autoChooser.get();
    }

    
    public void teleopInit() {
    }
}
