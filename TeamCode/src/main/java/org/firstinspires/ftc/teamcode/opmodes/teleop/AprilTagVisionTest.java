package org.firstinspires.ftc.teamcode.opmodes.teleop;

import android.util.Size;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;

import java.util.List;

/**
 * SWERVO 26256 | AprilTag Camera Diagnostic
 * FTC SDK 11.1.0
 *
 * Purpose:
 * - Verify webcam connection
 * - Detect individual AprilTags
 * - Display camera-relative measurements
 *
 * This program does not control motors or servos.
 */

@TeleOp(name = "SWERVO AprilTag Vision Test", group = "Vision")
public class AprilTagVisionTest extends LinearOpMode {

    // Diagnostic settings
    private static final String WEBCAM_NAME = "Webcam 1";
    private static final double CENTER_TOLERANCE_DEG = 2.0;
    private static final int MAX_TAGS_TO_DISPLAY = 4;

    @Override
    public void runOpMode() {

        VisionPortal visionPortal = null;

        try {

            // 1. Initialize the webcam
            WebcamName webcam = hardwareMap.get(
                    WebcamName.class, WEBCAM_NAME);

            // 2. Initialize the AprilTag processor
            AprilTagProcessor aprilTag =
                    AprilTagProcessor.easyCreateWithDefaults();

            // 3. Connect the camera to VisionPortal
            visionPortal = new VisionPortal.Builder()
                    .setCamera(webcam)
                    .setCameraResolution(new Size(640, 480))
                    .addProcessor(aprilTag)
                    .build();

            // 4. Display camera status during INIT
            while (!isStarted() && !isStopRequested()) {

                telemetry.addLine("SWERVO APRILTAG | INITIALIZING");
                telemetry.addData("Webcam", WEBCAM_NAME);
                telemetry.addData("Camera state",
                        visionPortal.getCameraState());

                if (visionPortal.getCameraState()
                        != VisionPortal.CameraState.STREAMING) {

                    telemetry.addLine("WAIT: Camera is not streaming yet.");

                } else {

                    telemetry.addLine("SUCCESS: Camera is streaming.");
                    telemetry.addLine("Ready to start AprilTag detection.");
                }

                telemetry.addLine("VISION ONLY - No motor movement.");
                telemetry.update();

                sleep(150);
            }

            if (isStopRequested()) {
                return;
            }

            // 5. Main detection loop
            while (opModeIsActive()) {

                boolean cameraReady =
                        visionPortal.getCameraState()
                        == VisionPortal.CameraState.STREAMING;

                telemetry.addLine("SWERVO APRILTAG | RUNNING");
                telemetry.addData("Camera state",
                        visionPortal.getCameraState());
                telemetry.addData("Webcam", WEBCAM_NAME);

                if (!cameraReady) {

                    telemetry.addLine("WARNING: CAMERA NOT STREAMING.");
                    telemetry.addLine("Check USB and robot configuration.");

                } else {

                    // Retrieve all detected AprilTags
                    List<AprilTagDetection> detections =
                            aprilTag.getDetections();

                    telemetry.addData("Tags detected", detections.size());

                    if (detections.isEmpty()) {

                        telemetry.addLine("NO APRILTAGS DETECTED.");
                        telemetry.addLine("Check visibility and lighting.");
                    }

                    int displayed = 0;

                    // 6. Process each detected AprilTag
                    for (AprilTagDetection detection : detections) {

                        if (displayed >= MAX_TAGS_TO_DISPLAY) {

                            telemetry.addLine("More tags found than displayed.");
                            break;
                        }

                        displayed++;

                        telemetry.addLine("------------------------------");
                        telemetry.addData("Tag ID", detection.id);

                        // Display image coordinates
                        if (detection.center != null) {

                            telemetry.addData(
                                    "Image center (px)",
                                    "%.0f, %.0f",
                                    detection.center.x,
                                    detection.center.y
                            );
                        }

                        // Check whether pose information is available
                        if (detection.metadata == null
                                || detection.ftcPose == null) {

                            telemetry.addLine("Tag ID recognized.");
                            telemetry.addLine("Pose metadata unavailable.");

                            continue;
                        }

                        // 7. Display camera-relative measurements
                        telemetry.addData("Tag name",
                                detection.metadata.name);

                        telemetry.addData("Range", "%.1f in",
                                detection.ftcPose.range);

                        telemetry.addData("Bearing", "%.1f deg",
                                detection.ftcPose.bearing);

                        telemetry.addData("Elevation", "%.1f deg",
                                detection.ftcPose.elevation);

                        telemetry.addData("X", "%.1f in",
                                detection.ftcPose.x);

                        telemetry.addData("Y", "%.1f in",
                                detection.ftcPose.y);

                        telemetry.addData("Z", "%.1f in",
                                detection.ftcPose.z);

                        telemetry.addData("Yaw", "%.1f deg",
                                detection.ftcPose.yaw);

                        telemetry.addData("Pitch", "%.1f deg",
                                detection.ftcPose.pitch);

                        telemetry.addData("Roll", "%.1f deg",
                                detection.ftcPose.roll);

                        telemetry.addData("Image alignment",
                                alignmentLabel(detection.ftcPose.bearing));
                    }
                }

                telemetry.addLine("------------------------------");
                telemetry.addLine("SDK 11.1: INDIVIDUAL TAGS ONLY.");

                telemetry.update();
                sleep(100);
            }

        } catch (RuntimeException error) {

            // 8. Display errors on the Driver Station
            while (!isStopRequested()) {

                telemetry.addLine("ERROR: APRILTAG VISION FAILURE.");

                telemetry.addData("Expected webcam", WEBCAM_NAME);

                telemetry.addData("Reason",
                        error.getMessage() == null
                                ? error.getClass().getSimpleName()
                                : error.getMessage());

                telemetry.addLine("Check webcam name and USB connection.");

                telemetry.update();
                sleep(250);
            }

        } finally {

            // 9. Release the webcam when the program stops
            if (visionPortal != null) {
                visionPortal.close();
            }
        }
    }

    // Determine the tag's direction relative to the camera
    private static String alignmentLabel(double bearingDegrees) {

        if (Math.abs(bearingDegrees) <= CENTER_TOLERANCE_DEG) {
            return "TAG CENTERED";
        }

        return bearingDegrees > 0.0 ? "TAG LEFT" : "TAG RIGHT";
    }
}