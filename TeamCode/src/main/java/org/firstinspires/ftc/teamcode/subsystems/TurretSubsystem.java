package org.firstinspires.ftc.teamcode.subsystems;

import com.acmerobotics.dashboard.config.Config;
import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;
import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.internal.system.AppUtil;
import org.firstinspires.ftc.teamcode.configurables.TurretConfig;
import org.firstinspires.ftc.teamcode.robot.Alliance;
import org.json.JSONObject;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.Locale;
import java.util.Scanner;

import static com.pedropathing.ivy.commands.Commands.infinite;

@Config
@Configurable
public class TurretSubsystem {

    public enum TelemetryLevel {
        NONE,
        MATCH,
        DEBUG
    }

    public enum Mode {
        AUTO_AIM,
        LOCK_FORWARD,
        MANUAL
    }

    public enum TargetGoal {
        BOTTOM,
        TOP
    }

    private CRServo turretServo;
    private DcMotor turretEncoder;
    private Telemetry telemetry;
    private Follower follower;
    private DrivetrainSubsystem drivetrain;

    private Mode mode = Mode.AUTO_AIM;
    private TargetGoal currentGoal = TargetGoal.BOTTOM;
    private Alliance alliance = Alliance.RED;
    private boolean isOpModeActive = false;

    private double manualTargetAngleDeg = 0.0;
    private double lastError = 0.0;
    private long lastTimeNano = System.nanoTime();
    private double currentDistanceInches = 0.0;
    private double currentTargetAngleDeg = 0.0;
    private double currentServoPower = 0.0;

    // Offset pentru unghiul salvat in lastLocation.json (0 = zero fizic al encoderului)
    private double turretAngleOffsetDeg = 0.0;

    // ---- lastLocation.json ----
    private static final String LOCATION_FILE_NAME = "lastLocation.json";
    private static final String LOCATION_TMP_NAME = "lastLocation.tmp";
    private static final String LOCATION_BAK_NAME = "lastLocation.bak";

    public static volatile String lastLocationStatus = "N/A";
    public static volatile String lastLocationError = "N/A";
    public static volatile String lastFileAlliance = "N/A";
    public static volatile String lastFileAuto = "N/A";

    // Stare pentru diagnostic (telemetrie)
    private static final Object LOCATION_IO_LOCK = new Object();
    public static volatile boolean writerThreadStarted = false;
    public static volatile boolean writerThreadAlive = false;
    public static volatile boolean firstSyncSaveAttempted = false;
    public static volatile boolean firstSyncSaveOk = false;

    public static String getLocationFilePath() {
        return new File(AppUtil.ROOT_FOLDER, "FIRST/" + LOCATION_FILE_NAME).getAbsolutePath();
    }

    public static String getLocationFolderPath() {
        return new File(AppUtil.ROOT_FOLDER, "FIRST").getAbsolutePath();
    }

    public static boolean isLocationFolderExists() {
        return new File(AppUtil.ROOT_FOLDER, "FIRST").isDirectory();
    }

    public static boolean isLocationFileExists() {
        return new File(AppUtil.ROOT_FOLDER, "FIRST/" + LOCATION_FILE_NAME).isFile();
    }

    /**
     * O linie de telemetrie: exista folderul, exista fisierul, starea thread-ului de scriere,
     * prima scriere sincrona si eroarea exacta.
     */
    public static String getLocationDiagnostics() {
        File firstDir = new File(AppUtil.ROOT_FOLDER, "FIRST");
        File mainFile = new File(firstDir, LOCATION_FILE_NAME);
        File tmpFile = new File(firstDir, LOCATION_TMP_NAME);
        File bakFile = new File(firstDir, LOCATION_BAK_NAME);
        String folderState;
        if (!firstDir.isDirectory()) {
            folderState = "NU";
        } else if (firstDir.canWrite()) {
            folderState = "DA (scriere OK)";
        } else {
            folderState = "DA (FARA SCRIERE)";
        }
        String fileState = mainFile.isFile() ? ("DA (" + mainFile.length() + " B)") : "NU";
        String writerState = writerThreadAlive ? "activ" : (writerThreadStarted ? "oprit" : "nepornit");
        String syncState = firstSyncSaveAttempted ? (firstSyncSaveOk ? "OK" : "ESUATA") : "NEAPELATA";
        return "folder=" + folderState
                + ", fisier=" + fileState
                + ", tmp=" + (tmpFile.exists() ? "DA" : "NU")
                + ", bak=" + (bakFile.exists() ? "DA" : "NU")
                + ", writer=" + writerState
                + ", prima scriere=" + syncState
                + ", eroare=" + lastLocationError;
    }

    private final Object locationLock = new Object();
    private double pendingX = 0.0;
    private double pendingY = 0.0;
    private double pendingHeadingDeg = 0.0;
    private double pendingTurretAngleDeg = 0.0;
    private String pendingAlliance = "NONE";
    private String pendingAuto = "N/A";
    private boolean pendingInitialized = false;
    private boolean pendingDirty = false;
    private boolean locationWriterStarted = false;
    private boolean firstSaveDone = false;
    private String currentAutoName = "N/A";

    // Ultimele valori scrise in fisier (pentru telemetrie)
    private volatile double savedX = 0.0;
    private volatile double savedY = 0.0;
    private volatile double savedHeadingDeg = 0.0;
    private volatile double savedTurretAngleDeg = 0.0;
    private volatile String savedAlliance = "NONE";
    private volatile String savedAuto = "N/A";
    private volatile long savedWriteCount = 0;

    public TurretSubsystem(HardwareMap hardwareMap) {
        this(hardwareMap, null, null);
    }

    public TurretSubsystem(HardwareMap hardwareMap, Telemetry telemetry, Follower follower) {
        this.telemetry = telemetry;
        this.follower = follower;

        turretServo = hardwareMap.get(CRServo.class, "turretServo");
        turretEncoder = hardwareMap.get(DcMotor.class, "encoderTurrela");
        turretEncoder.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        turretEncoder.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
    }

    public void setFollower(Follower follower) {
        this.follower = follower;
    }

    public void setDrivetrain(DrivetrainSubsystem drivetrain) {
        this.drivetrain = drivetrain;
    }

    public void setAlliance(Alliance alliance) {
        this.alliance = alliance;
    }

    public Alliance getAlliance() {
        return alliance;
    }

    public void setMode(Mode mode) {
        this.mode = mode;
    }

    public Mode getMode() {
        return mode;
    }

    public void setOpModeActive(boolean active) {
        this.isOpModeActive = active;
    }

    public boolean isOpModeActive() {
        return isOpModeActive;
    }

    public TargetGoal getCurrentGoal() {
        return currentGoal;
    }

    public double getCurrentDistanceInches() {
        return currentDistanceInches;
    }

    public double getCurrentTargetAngleDeg() {
        return currentTargetAngleDeg;
    }

    public double getTurretAngleDeg() {
        double ticks = turretEncoder.getCurrentPosition() * (TurretConfig.INVERT_ENCODER ? -1.0 : 1.0);
        return (ticks * 360.0) / TurretConfig.TICKS_PER_TURRET_REV + turretAngleOffsetDeg;
    }

    public void setTurretAngleOffsetDeg(double offsetDeg) {
        this.turretAngleOffsetDeg = offsetDeg;
    }

    public double getTurretAngleOffsetDeg() {
        return turretAngleOffsetDeg;
    }

    public double getSavedX() { return savedX; }
    public double getSavedY() { return savedY; }
    public double getSavedHeadingDeg() { return savedHeadingDeg; }
    public double getSavedTurretAngleDeg() { return savedTurretAngleDeg; }
    public String getSavedAlliance() { return savedAlliance; }
    public String getSavedAuto() { return savedAuto; }
    public long getSavedWriteCount() { return savedWriteCount; }

    /**
     * Adevărat când turela e aproape de unghiul țintă curent.
     * Folosit înainte de a trage, ca bila să nu plece cât timp turela se rotește.
     */
    public boolean isAimed(double toleranceDeg) {
        return Math.abs(currentTargetAngleDeg - getTurretAngleDeg()) <= toleranceDeg;
    }

    public void setManualTargetAngleDeg(double angleDeg) {
        this.manualTargetAngleDeg = Math.max(TurretConfig.MIN_LIMIT_DEG,
                                    Math.min(TurretConfig.MAX_LIMIT_DEG, angleDeg));
    }

    public void adjustManualAngle(double deltaDeg) {
        setManualTargetAngleDeg(manualTargetAngleDeg + deltaDeg);
    }

    public boolean resetEncoder() {
        turretEncoder.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        turretEncoder.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        // Resetarea manuala anuleaza si offsetul venit din lastLocation.json
        turretAngleOffsetDeg = 0.0;
        return true;
    }

    /**
     * Salveaza continuu pozitia robotului si unghiul turelei in lastLocation.json.
     * Bucla auto nu asteapta scrierea: doar publica ultimul snapshot, iar un thread
     * de fundal scrie fisierul (cu coalescere: daca bucla e mai rapida decat discul,
     * se scrie doar ultimul snapshot).
     */
    public Command transferLocation(String autoName) {
        this.currentAutoName = autoName;
        return infinite(() -> {
            // Prima scriere se face sincron, o singura data, ca fisierul sa existe sigur
            // inca de la inceputul auto-ului (chiar daca bucla se opreste brusc).
            try {
                if (!firstSaveDone) {
                    firstSaveDone = true;
                    boolean ok = saveLastLocationNow();
                    firstSyncSaveAttempted = true;
                    firstSyncSaveOk = ok;
                }

                Pose pose = (drivetrain != null) ? drivetrain.getPose() : Pose.zero();
                double x = pose.x();
                double y = pose.y();
                double headingDeg = normalizeDeg(Math.toDegrees(pose.heading()));
                double turretDeg = getTurretAngleDeg();
                String allianceName = alliance.name();

                synchronized (locationLock) {
                    boolean changed = !pendingInitialized
                            || Math.abs(x - pendingX) > 1e-4
                            || Math.abs(y - pendingY) > 1e-4
                            || Math.abs(headingDeg - pendingHeadingDeg) > 1e-3
                            || Math.abs(turretDeg - pendingTurretAngleDeg) > 1e-3
                            || !allianceName.equals(pendingAlliance)
                            || !autoName.equals(pendingAuto);
                    if (!changed) return;

                    pendingX = x;
                    pendingY = y;
                    pendingHeadingDeg = headingDeg;
                    pendingTurretAngleDeg = turretDeg;
                    pendingAlliance = allianceName;
                    pendingAuto = autoName;
                    pendingInitialized = true;
                    pendingDirty = true;

                    ensureLocationWriterStartedLocked();
                    locationLock.notifyAll();
                }
            } catch (Throwable t) {
                // Nu lasa o eroare de salvare sa opreasca auto-ul
                lastLocationError = "transferLocation: " + t.getClass().getSimpleName() + ": " + t.getMessage();
                lastLocationStatus = "EROARE SALVARE (" + autoName + ")";
            }
        });
    }

    private void ensureLocationWriterStartedLocked() {
        if (locationWriterStarted) return;
        locationWriterStarted = true;
        writerThreadStarted = true;
        Thread writer = new Thread(this::locationWriterLoop, "lastLocation-Writer");
        writer.setDaemon(true);
        writer.start();
    }

    private void locationWriterLoop() {
        writerThreadAlive = true;
        while (true) {
            double x, y, headingDeg, turretDeg;
            String allianceName, autoName;
            synchronized (locationLock) {
                while (!pendingDirty) {
                    try {
                        locationLock.wait();
                    } catch (InterruptedException e) {
                        writerThreadAlive = false;
                        return;
                    }
                }
                x = pendingX;
                y = pendingY;
                headingDeg = pendingHeadingDeg;
                // Acelasi getter ca telemetria din auto (getTurretAngleDeg), citit exact la scriere
                turretDeg = getTurretAngleDeg();
                allianceName = pendingAlliance;
                autoName = pendingAuto;
                pendingDirty = false;
            }

            // Scrierea se face in afara lock-ului: bucla auto nu este blocata
            boolean ok;
            try {
                ok = writeLocationFile(x, y, headingDeg, turretDeg, allianceName, autoName);
            } catch (Throwable t) {
                ok = false;
                lastLocationError = "writer: " + t.getClass().getSimpleName() + ": " + t.getMessage();
            }
            if (ok) {
                savedX = x;
                savedY = y;
                savedHeadingDeg = headingDeg;
                savedTurretAngleDeg = turretDeg;
                savedAlliance = allianceName;
                savedAuto = autoName;
                savedWriteCount++;
                lastLocationStatus = "SALVAT (" + autoName + ")";
            } else {
                lastLocationStatus = "EROARE SCRIERE (" + autoName + ")";
            }
        }
    }

    /**
     * Scriere fortata, sincrona, pe threadul principal. Se apeleaza la sfarsitul auto-ului.
     */
    public boolean saveLastLocationNow() {
        boolean ok;
        double x, y, headingDeg, turretDeg;
        try {
            Pose pose = (drivetrain != null) ? drivetrain.getPose() : Pose.zero();
            x = pose.x();
            y = pose.y();
            headingDeg = normalizeDeg(Math.toDegrees(pose.heading()));
            turretDeg = getTurretAngleDeg();
        } catch (Throwable t) {
            lastLocationError = "citire pozitie: " + t.getClass().getSimpleName() + ": " + t.getMessage();
            lastLocationStatus = "EROARE CITIRE POZITIE (" + currentAutoName + ")";
            return false;
        }
        try {
            ok = writeLocationFile(x, y, headingDeg, turretDeg, alliance.name(), currentAutoName);
        } catch (Throwable t) {
            lastLocationError = "saveLastLocationNow: " + t.getClass().getSimpleName() + ": " + t.getMessage();
            ok = false;
        }
        if (ok) {
            savedX = x;
            savedY = y;
            savedHeadingDeg = headingDeg;
            savedTurretAngleDeg = turretDeg;
            savedAlliance = alliance.name();
            savedAuto = currentAutoName;
            savedWriteCount++;
            lastLocationStatus = "SALVAT FORTAT (" + currentAutoName + ")";
        } else {
            lastLocationStatus = "EROARE SCRIERE FORTATA (" + currentAutoName + ")";
        }
        return ok;
    }

    private static double normalizeDeg(double deg) {
        double d = deg % 360.0;
        if (d < 0) d += 360.0;
        return d;
    }

    // Scriere atomica: .tmp -> .json, cu .bak pentru recuperare (la fel ca shooter_coefficients.json)
    private static boolean writeLocationFile(double x, double y, double headingDeg, double turretDeg,
                                             String allianceName, String autoName) {
        // Un singur scriitor la un moment dat: thread-ul de fundal si salvarea fortata
        // nu trebuie sa lucreze niciodata in acelasi timp pe aceleasi fisiere .tmp/.json/.bak.
        synchronized (LOCATION_IO_LOCK) {
            lastLocationError = "N/A";
            try {
                JSONObject json = new JSONObject();
                json.put("alliance", allianceName);
                json.put("auto", autoName);
                json.put("lastX", x);
                json.put("lastY", y);
                json.put("lastHeading", headingDeg);
                json.put("lastTurretAngle", turretDeg);

                File firstDir = new File(AppUtil.ROOT_FOLDER, "FIRST");
                if (!firstDir.exists()) {
                    if (!firstDir.mkdirs() && !firstDir.isDirectory()) {
                        lastLocationError = "nu pot crea folderul " + firstDir.getAbsolutePath();
                        return false;
                    }
                }
                if (!firstDir.canWrite()) {
                    lastLocationError = "folder fara drept de scriere: " + firstDir.getAbsolutePath();
                    return false;
                }

                File tmpFile = new File(firstDir, LOCATION_TMP_NAME);
                File finalFile = new File(firstDir, LOCATION_FILE_NAME);
                File bakFile = new File(firstDir, LOCATION_BAK_NAME);

                PrintWriter writer = new PrintWriter(new FileWriter(tmpFile, false));
                writer.println(json.toString(2));
                writer.flush();
                boolean error = writer.checkError();
                writer.close();

                if (error) {
                    if (tmpFile.exists()) tmpFile.delete();
                    lastLocationError = "scriere fisier temporar esuata (checkError)";
                    return false;
                }

                if (finalFile.exists()) {
                    if (bakFile.exists()) bakFile.delete();
                    finalFile.renameTo(bakFile);
                }

                boolean renamed = tmpFile.renameTo(finalFile);
                if (!renamed) {
                    if (finalFile.exists()) {
                        finalFile.delete();
                    }
                    renamed = tmpFile.renameTo(finalFile);
                }

                if (renamed) {
                    if (bakFile.exists()) bakFile.delete();
                    lastLocationError = "N/A";
                    return true;
                } else {
                    if (bakFile.exists()) {
                        bakFile.renameTo(finalFile);
                    }
                    lastLocationError = "redenumire tmp -> json esuata (tmp exista=" + tmpFile.exists()
                            + ", folder scriere=" + firstDir.canWrite() + ")";
                    return false;
                }
            } catch (Throwable e) {
                lastLocationError = e.getClass().getSimpleName() + ": " + e.getMessage();
                return false;
            }
        }
    }

    /**
     * Incarca lastLocation.json in TurretConfig.FILE_*.
     * Daca fisierul lipseste, e corupt sau alianta nu corespunde, FILE_* raman pe
     * valorile de siguranta ale aliantei alese si metoda returneaza false.
     */
    public static boolean loadLastLocationFromJson(Alliance selectedAlliance) {
        applySafetyFileLocation(selectedAlliance);
        lastLocationStatus = "FISIER NEGASIT (valori de siguranta)";
        lastLocationError = "N/A";
        lastFileAlliance = "N/A";
        lastFileAuto = "N/A";

        try {
            File firstDir = new File(AppUtil.ROOT_FOLDER, "FIRST");
            File mainFile = new File(firstDir, LOCATION_FILE_NAME);
            File bakFile = new File(firstDir, LOCATION_BAK_NAME);

            boolean isRecovered = false;
            if (!mainFile.exists() && bakFile.exists()) {
                boolean restored = bakFile.renameTo(mainFile);
                if (restored) {
                    isRecovered = true;
                }
            }

            if (!mainFile.exists()) {
                lastLocationStatus = "FISIER NEGASIT: " + mainFile.getAbsolutePath()
                        + " (valori de siguranta)";
                lastLocationError = "fisierul nu exista; folder exista=" + firstDir.exists()
                        + ", bak exista=" + bakFile.exists();
                return false;
            }

            Scanner scanner = new Scanner(new FileReader(mainFile));
            StringBuilder builder = new StringBuilder();
            while (scanner.hasNextLine()) {
                builder.append(scanner.nextLine());
            }
            scanner.close();

            JSONObject json = new JSONObject(builder.toString());

            String fileAlliance = json.optString("alliance", "NONE").toUpperCase(Locale.US);
            String fileAuto = json.optString("auto", "N/A");
            lastFileAlliance = fileAlliance;
            lastFileAuto = fileAuto;

            if (!fileAlliance.equals(selectedAlliance.name())) {
                lastLocationStatus = String.format(Locale.US,
                        "ALIANTA NU SE POTRIVESTE (fisier=%s, ales=%s) - folosesc valorile de siguranta",
                        fileAlliance, selectedAlliance.name());
                return false;
            }

            double x = json.getDouble("lastX");
            double y = json.getDouble("lastY");
            double headingDeg = json.getDouble("lastHeading");
            double turretDeg = json.getDouble("lastTurretAngle");

            if (!Double.isFinite(x) || !Double.isFinite(y)
                    || !Double.isFinite(headingDeg) || !Double.isFinite(turretDeg)) {
                lastLocationStatus = "VALORI NEFINITE IN FISIER (valori de siguranta)";
                return false;
            }

            TurretConfig.FILE_START_X = x;
            TurretConfig.FILE_START_Y = y;
            TurretConfig.FILE_START_HEADING_DEG = headingDeg;
            TurretConfig.FILE_START_TURRET_ANGLE_DEG = turretDeg;
            lastLocationStatus = (isRecovered ? "FISIER RECUPERAT DIN BACKUP " : "FISIER OK ")
                    + "(" + fileAuto + ")";
            return true;
        } catch (Exception e) {
            lastLocationStatus = "EROARE CITIRE FISIER: " + getLocationFilePath()
                    + " (valori de siguranta)";
            lastLocationError = e.getClass().getSimpleName() + ": " + e.getMessage();
            return false;
        }
    }

    private static void applySafetyFileLocation(Alliance selectedAlliance) {
        if (selectedAlliance == Alliance.BLUE) {
            TurretConfig.FILE_START_X = TurretConfig.BLUE_START_X;
            TurretConfig.FILE_START_Y = TurretConfig.BLUE_START_Y;
            TurretConfig.FILE_START_HEADING_DEG = TurretConfig.BLUE_START_HEADING_DEG;
        } else {
            TurretConfig.FILE_START_X = TurretConfig.RED_START_X;
            TurretConfig.FILE_START_Y = TurretConfig.RED_START_Y;
            TurretConfig.FILE_START_HEADING_DEG = TurretConfig.RED_START_HEADING_DEG;
        }
        TurretConfig.FILE_START_TURRET_ANGLE_DEG = 0.0;
    }

    public Command periodic() {
        return infinite(() -> {
            long currentTimeNano = System.nanoTime();
            double dt = (currentTimeNano - lastTimeNano) / 1e9;
            if (dt <= 0) dt = 0.001;
            lastTimeNano = currentTimeNano;

            // Pauza de siguranță la Init (Fără mișcare în faza de pregătire)
            if (!isOpModeActive && !TurretConfig.ENABLED_IN_INIT) {
                turretServo.setPower(0.0);
                lastError = 0.0;
                return;
            }

            // Preluare pozitie robot de la Pedro Pathing / Localizer Fallback
            Pose robotPose = (drivetrain != null)
                    ? drivetrain.getPose()
                    : ((follower != null && follower.localizer != null) ? follower.localizer.pose() : Pose.zero());

            // Calcul pozitie turela cu decalajul de -10 cm (-3.937 inchi)
            double offsetInches = TurretConfig.TURRET_OFFSET_Y_CM / 2.54;
            double turretX = robotPose.x() + offsetInches * Math.cos(robotPose.heading());
            double turretY = robotPose.y() + offsetInches * Math.sin(robotPose.heading());

            // Selecție dinamică coș (Sus vs. Jos) cu histerezis
            double robotY = robotPose.y();
            if (currentGoal == TargetGoal.BOTTOM && robotY > (TurretConfig.MIDLINE_Y + TurretConfig.HYSTERESIS_MARGIN)) {
                currentGoal = TargetGoal.TOP;
            } else if (currentGoal == TargetGoal.TOP && robotY < (TurretConfig.MIDLINE_Y - TurretConfig.HYSTERESIS_MARGIN)) {
                currentGoal = TargetGoal.BOTTOM;
            }

            // Determinare coordonate țintă pe teren
            double goalX = (alliance == Alliance.RED)
                    ? (currentGoal == TargetGoal.BOTTOM ? TurretConfig.RED_GOAL_BOTTOM_X : TurretConfig.RED_GOAL_TOP_X)
                    : (currentGoal == TargetGoal.BOTTOM ? TurretConfig.BLUE_GOAL_BOTTOM_X : TurretConfig.BLUE_GOAL_TOP_X);

            double goalY = (alliance == Alliance.RED)
                    ? (currentGoal == TargetGoal.BOTTOM ? TurretConfig.RED_GOAL_BOTTOM_Y : TurretConfig.RED_GOAL_TOP_Y)
                    : (currentGoal == TargetGoal.BOTTOM ? TurretConfig.BLUE_GOAL_BOTTOM_Y : TurretConfig.BLUE_GOAL_TOP_Y);

            // Calcul distanta pana la tinta
            currentDistanceInches = Math.hypot(goalX - turretX, goalY - turretY);

            // Calcul unghi dorit al turelei
            double targetAngleDeg = 0.0;
            switch (mode) {
                case AUTO_AIM:
                    double angleToGoalRad = Math.atan2(goalY - turretY, goalX - turretX);
                    double robotHeadingRad = robotPose.heading();
                    double relativeAngleRad = angleToGoalRad - robotHeadingRad;
                    targetAngleDeg = Math.toDegrees(relativeAngleRad);
                    break;
                case LOCK_FORWARD:
                    targetAngleDeg = 0.0;
                    break;
                case MANUAL:
                    targetAngleDeg = manualTargetAngleDeg;
                    break;
            }

            double currentAngleDeg = getTurretAngleDeg();

            // Smart Cable Unwinding bazat pe limitele configurate (MIN_LIMIT_DEG / MAX_LIMIT_DEG)
            double delta = Math.IEEEremainder(targetAngleDeg - currentAngleDeg, 360.0);
            double candidateAngleDeg = currentAngleDeg + delta;

            if (candidateAngleDeg > TurretConfig.MAX_LIMIT_DEG) {
                if (candidateAngleDeg - 360.0 >= TurretConfig.MIN_LIMIT_DEG) {
                    targetAngleDeg = candidateAngleDeg - 360.0;
                } else {
                    targetAngleDeg = TurretConfig.MAX_LIMIT_DEG;
                }
            } else if (candidateAngleDeg < TurretConfig.MIN_LIMIT_DEG) {
                if (candidateAngleDeg + 360.0 <= TurretConfig.MAX_LIMIT_DEG) {
                    targetAngleDeg = candidateAngleDeg + 360.0;
                } else {
                    targetAngleDeg = TurretConfig.MIN_LIMIT_DEG;
                }
            } else {
                targetAngleDeg = candidateAngleDeg;
            }

            currentTargetAngleDeg = targetAngleDeg;

            // Calcul Controller PD pentru Axon CRServo
            double error = targetAngleDeg - currentAngleDeg;
            double derivative = (error - lastError) / dt;
            lastError = error;

            double power = 0.0;
            if (Math.abs(error) > TurretConfig.TOLERANCE_DEG) {
                power = TurretConfig.P_GAIN * error + TurretConfig.D_GAIN * derivative;
                power = Math.max(-1.0, Math.min(1.0, power));
            }

            if (TurretConfig.INVERT_SERVO) {
                power = -power;
            }

            currentServoPower = power;
            turretServo.setPower(power);
        });
    }

    public void printTelemetry(Telemetry telemetry, TelemetryLevel level) {
        if (telemetry == null || level == TelemetryLevel.NONE) return;

        telemetry.addData("Turret Mode", mode);
        telemetry.addData("Turret Target Goal", currentGoal);

        if (level == TelemetryLevel.DEBUG) {
            telemetry.addData("Turret Alliance", alliance);
            telemetry.addData("Turret Target Angle", String.format(java.util.Locale.US, "%.1f deg", currentTargetAngleDeg));
            telemetry.addData("Turret Current Angle", String.format(java.util.Locale.US, "%.1f deg", getTurretAngleDeg()));
            telemetry.addData("Turret Raw Ticks", turretEncoder.getCurrentPosition());
            telemetry.addData("Turret Servo Power", String.format(java.util.Locale.US, "%.2f", currentServoPower));
            telemetry.addData("Turret Distance to Goal", String.format(java.util.Locale.US, "%.1f in", currentDistanceInches));
            telemetry.addData("Turret Angle Offset", String.format(java.util.Locale.US, "%.1f deg", turretAngleOffsetDeg));
            telemetry.addData("Last Location Status", lastLocationStatus);
            telemetry.addData("Last Location Folder/File", getLocationDiagnostics());
        }
    }
}
