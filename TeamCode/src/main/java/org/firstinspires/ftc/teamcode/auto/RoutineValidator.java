package org.firstinspires.ftc.teamcode.auto;

import org.firstinspires.ftc.teamcode.settings.Kit;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/*
 * Checks routines for mistakes before the robot moves, so a typo shows up as a message at INIT
 * and not as a surprise in the middle of a match. Every message names the routine and the step.
 */
public final class RoutineValidator {
    private RoutineValidator() { }

    /** Problems in every routine, plus problems across routines such as a repeated name. */
    public static List<String> validateAll(Kit kit, List<Routine> routines) {
        List<String> problems = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (Routine routine : routines) {
            String key = routine.name == null ? "" : routine.name.trim().toLowerCase(Locale.US);
            if (!key.isEmpty() && !seen.add(key)) {
                problems.add("Two routines are both named \"" + routine.name.trim()
                        + "\". Give each routine its own name.");
            }
            problems.addAll(validate(kit, routine));
        }
        return problems;
    }

    /** Problems in one routine. An empty list means it is safe to run. */
    public static List<String> validate(Kit kit, Routine routine) {
        List<String> problems = new ArrayList<>();
        if (routine.name == null || routine.name.trim().isEmpty()) {
            problems.add("A routine has no name. Write routine(\"Some name\", ...).");
        }
        String label = "Routine \"" + (routine.name == null ? "" : routine.name.trim()) + "\"";
        if (routine.steps.isEmpty()) {
            problems.add(label + " has no steps.");
        }
        for (int i = 0; i < routine.steps.size(); i++) {
            Step step = routine.steps.get(i);
            String where = label + ", step " + (i + 1);
            if (step == null) {
                problems.add(where + " is empty. Check for a missing step between two commas.");
                continue;
            }
            where += " " + step.describe() + ": ";
            if (Double.isNaN(step.amount) || Double.isInfinite(step.amount)) {
                problems.add(where + "the number is not valid.");
            }
            if (step.type == Step.Type.STRAFE && kit == Kit.TANK) {
                problems.add(where + "the 2-motor kit cannot strafe. Use turn() and drive().");
            }
            if ((step.type == Step.Type.LAUNCH || step.type == Step.Type.WAIT) && step.amount < 0) {
                problems.add(where + "seconds cannot be negative.");
            }
            if (step.hasSpeed()) {
                double speed = step.speedOr(0);
                if (!step.isMove()) {
                    problems.add(where + ".speed() only works on drive(), turn() and strafe().");
                } else if (!(speed > 0 && speed <= 1)) {
                    problems.add(where + "speed must be more than 0 and at most 1.");
                }
            }
        }
        return problems;
    }
}
