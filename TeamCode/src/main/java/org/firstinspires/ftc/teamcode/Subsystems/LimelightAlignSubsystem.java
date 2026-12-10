package org.firstinspires.ftc.teamcode.Subsystems;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.Position;
import org.firstinspires.ftc.teamcode.PIDController;

import java.util.ArrayList;
import java.util.List;

public class LimelightAlignSubsystem {

    public static int[] BLUE_TAGS = {39, 40, 43,44};
    public static int[] RED_TAGS = {31, 32, 35, 36};

    public static double ROT_KP = 0.02, ROT_KI = 0.0, ROT_KD = 0.001;
    public static double MAX_TURN = 0.5;
    public static double ROT_TOLERANCE_DEG = 2.0;
    public static double DRIVER_SCALE = 0.4;
    public static double TURN_SIGN = 1;

    private final DriveSubsystem drive;
    private final Limelight3A limelight;
    private final PIDController rotPid = new PIDController(ROT_KP, ROT_KI, ROT_KD, 0.2);

    private List<LLResultTypes.FiducialResult> tags = new ArrayList<>();
    private LLResultTypes.FiducialResult target = null;
    private boolean blueAlliance = true;

    public LimelightAlignSubsystem(HardwareMap hw, DriveSubsystem drive) {
        this.drive = drive;
        limelight = hw.get(Limelight3A.class, "limelight");
        limelight.pipelineSwitch(0);
        limelight.start();
    }

    public void setBlueAlliance(boolean blue) {
        blueAlliance = blue;
    }

    public void detectAlliance() {
        for (LLResultTypes.FiducialResult tag : tags) {
            if (contains(BLUE_TAGS, tag.getFiducialId())) { blueAlliance = true; return; }
            if (contains(RED_TAGS, tag.getFiducialId())) { blueAlliance = false; return; }
        }
    }

    public void update() {
        LLResult result = limelight.getLatestResult();
        tags = (result != null && result.isValid()) ? result.getFiducialResults() : new ArrayList<>();

        int[] myTags = blueAlliance ? BLUE_TAGS : RED_TAGS;
        target = null;
        for (LLResultTypes.FiducialResult tag : tags) {
            if (contains(myTags, tag.getFiducialId())
                    && (target == null || distance(tag) < distance(target))) {
                target = tag;
            }
        }
    }

    public boolean hasTarget() {
        return target != null;
    }

    public double getDesiredRotation() {
        if (!hasTarget()) return 0;
        Position p = target.getTargetPoseRobotSpace().getPosition();
        return Math.toDegrees(Math.atan2(p.x, p.z));
    }

    public boolean isAligned() {
        return hasTarget() && Math.abs(getDesiredRotation()) < ROT_TOLERANCE_DEG;
    }

    public void resetPid() {
        rotPid.reset();
    }

    public void align(double forward, double strafe, double manualTurn) {
        double turn = manualTurn * DRIVER_SCALE;
        if (hasTarget()) {
            turn = rotPid.calculate(getDesiredRotation()) * TURN_SIGN;
            turn = Math.max(-MAX_TURN, Math.min(MAX_TURN, turn));
        }
        drive.drive(forward * DRIVER_SCALE, strafe * DRIVER_SCALE, turn);
    }

    public void stopLimelight() {
        limelight.stop();
    }

    public void addTelemetry(Telemetry telemetry) {
        telemetry.addData("Alliance", blueAlliance ? "BLUE" : "RED");
        telemetry.addData("HasTarget", hasTarget());
        if (hasTarget()) {
            telemetry.addData("Target ID", target.getFiducialId());
            telemetry.addData("DesiredRotation", "%.1f°", getDesiredRotation());
            telemetry.addData("isAligned", isAligned());
        }
    }

    private static double distance(LLResultTypes.FiducialResult tag) {
        Position p = tag.getTargetPoseRobotSpace().getPosition();
        return Math.hypot(p.x, p.z);
    }

    private static boolean contains(int[] ids, int id) {
        for (int i : ids) if (i == id) return true;
        return false;
    }
}