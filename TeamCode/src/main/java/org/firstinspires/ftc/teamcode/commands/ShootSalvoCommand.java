package org.firstinspires.ftc.teamcode.commands;

import com.pedropathing.ivy.Command;
import org.firstinspires.ftc.teamcode.Robot;
import org.firstinspires.ftc.teamcode.configurables.ShooterConfig;

import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.commands.Commands.waitUntil;
import static com.pedropathing.ivy.groups.Groups.race;
import static com.pedropathing.ivy.groups.Groups.sequential;

public class ShootSalvoCommand {

    private static Command activeSalvoCommand = null;

    /**
     * Construiește comanda completă de lansare în salvă:
     * 1. Spin-up: Pornește flywheel-ul, asigură opritorul blocat, oprește intake + transfer.
     * 2. Așteptare: Așteaptă până RPM-ul ajunge în toleranță SAU expiră timpul de accelerare (MAX_SPINUP_WAIT_MS).
     * 3. Salvă: Deschide opritorul și pornește simultan intake + transfer.
     * 4. Menținere: Alimentează timp de SALVO_DURATION_MS.
     * 5. Auto-oprire: Oprește automat secvența la final.
     */
    public static Command getSalvoCommand(Robot robot) {
        return sequential(
                instant(() -> {
                    robot.shooter.turnOn();
                    robot.intake.blockStopper();
                    robot.intake.stop();
                }),
                race(
                        waitUntil(() -> robot.shooter.isAtTargetRPM(ShooterConfig.RPM_TOLERANCE_RPM)),
                        waitMs(ShooterConfig.MAX_SPINUP_WAIT_MS)
                ),
                instant(() -> {
                    robot.intake.openStopper();
                    robot.intake.on();
                }),
                waitMs(ShooterConfig.SALVO_DURATION_MS),
                instant(() -> stopSalvo(robot))
        );
    }

    /**
     * Alternare (Toggle) de pe controller:
     * - Dacă o salvă este în desfășurare, o oprește instant.
     * - Dacă nicio salvă nu rulează, pornește secvența completă.
     */
    public static void toggleSalvo(Robot robot) {
        if (isSalvoRunning()) {
            stopSalvo(robot);
        } else {
            activeSalvoCommand = getSalvoCommand(robot);
            activeSalvoCommand.schedule();
        }
    }

    /**
     * Oprește imediat secvența de salvă (anulează comanda activă),
     * oprește motoarele flywheel, intake + transfer și închide opritorul.
     */
    public static void stopSalvo(Robot robot) {
        if (activeSalvoCommand != null) {
            activeSalvoCommand.cancel();
            activeSalvoCommand = null;
        }
        robot.shooter.turnOff();
        robot.intake.stop();
        robot.intake.blockStopper();
    }

    /**
     * Verifică dacă o comandă de salvă este în curs de execuție.
     */
    public static boolean isSalvoRunning() {
        return activeSalvoCommand != null && activeSalvoCommand.isScheduled();
    }
}
