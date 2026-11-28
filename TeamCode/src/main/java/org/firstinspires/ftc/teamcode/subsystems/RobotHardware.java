package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

/**
 * SWERVO 26256 - Robot Hardware
 * Central hardware configuration.
 *
 * Intake, shooter and Pinpoint integration pending.
 */
public class RobotHardware {

    // Drive motor configuration names
    public static final String FL_MOTOR = "frontLeft";
    public static final String FR_MOTOR = "frontRight";
    public static final String BL_MOTOR = "backLeft";
    public static final String BR_MOTOR = "backRight";

    // Compatibility with previous naming conventions
    public static final String FLmotor = FL_MOTOR;
    public static final String FRmotor = FR_MOTOR;
    public static final String BLmotor = BL_MOTOR;
    public static final String BRmotor = BR_MOTOR;

    // Additional hardware configuration names
    public static final String PINPOINT = "pinpoint";
    public static final String PINPOINT_NAME = PINPOINT;
    public static final String INTAKE = "intake";
    public static final String INTAKE_NAME = INTAKE;
    public static final String WEBCAM_NAME = "Webcam 1";

    // Drive motor references
    public DcMotorEx frontLeft;
    public DcMotorEx frontRight;
    public DcMotorEx backLeft;
    public DcMotorEx backRight;

    // Subsystems
    public MecanumDrive driveSubsystem;

    /**
     * Initialize robot hardware.
     */
    public void init(HardwareMap ahwMap) {

        frontLeft = ahwMap.get(DcMotorEx.class, FL_MOTOR);
        frontRight = ahwMap.get(DcMotorEx.class, FR_MOTOR);
        backLeft = ahwMap.get(DcMotorEx.class, BL_MOTOR);
        backRight = ahwMap.get(DcMotorEx.class, BR_MOTOR);

        // Initialize the drivetrain subsystem
        driveSubsystem = new MecanumDrive();
        driveSubsystem.init(ahwMap);
    }
}