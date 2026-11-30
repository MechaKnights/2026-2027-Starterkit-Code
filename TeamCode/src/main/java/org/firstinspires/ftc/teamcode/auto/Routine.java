package org.firstinspires.ftc.teamcode.auto;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** A named, ordered list of steps: one autonomous program on the Driver Station. */
public final class Routine {
    public final String name;
    public final List<Step> steps;

    public Routine(String name, Step... steps) {
        this.name = name;
        this.steps = Collections.unmodifiableList(
                new ArrayList<>(Arrays.asList(steps == null ? new Step[0] : steps)));
    }
}
