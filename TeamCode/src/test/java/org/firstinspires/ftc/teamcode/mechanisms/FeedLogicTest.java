package org.firstinspires.ftc.teamcode.mechanisms;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class FeedLogicTest {

    @Test
    public void feedsOnlyWhenRequestedAndAtSpeed() {
        assertTrue(FeedLogic.shouldFeed(true, 1210, 1200));
        assertFalse(FeedLogic.shouldFeed(true, 1200, 1200));
        assertFalse(FeedLogic.shouldFeed(true, 900, 1200));
        assertFalse(FeedLogic.shouldFeed(false, 1300, 1200));
    }

    @Test
    public void intakePowerCombinesCollectingAndAssist() {
        assertEquals(0, FeedLogic.intakePower(false, false, 1, 0.5), 0);
        assertEquals(1, FeedLogic.intakePower(true, false, 1, 0.5), 0);
        assertEquals(0.5, FeedLogic.intakePower(false, true, 1, 0.5), 0);
        assertEquals(1, FeedLogic.intakePower(true, true, 1, 0.5), 0);
        assertEquals(0.5, FeedLogic.intakePower(true, true, 0.3, 0.5), 0);
    }
}
