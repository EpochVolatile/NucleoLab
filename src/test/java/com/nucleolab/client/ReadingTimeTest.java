package com.nucleolab.client;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ReadingTimeTest {
    @Test void threeBannersSurviveAReadingSessionLongerThanTheirTimeout() {
        for(int i=0;i<3;i++){
            var timer = new ReadingTime();
            int visible = i*500;
            assertEquals(visible, timer.update(visible,false));
            timer.update(1100,true);
            assertEquals(visible, timer.update(10200,true));
            assertEquals(visible, timer.update(10900,false));
            assertEquals(visible+700, timer.update(11600,false));
        }
    }
}
