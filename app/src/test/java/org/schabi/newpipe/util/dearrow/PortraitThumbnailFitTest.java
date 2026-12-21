package org.schabi.newpipe.util.dearrow;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class PortraitThumbnailFitTest {
    @Test
    public void tallImageIsPortrait() {
        assertTrue(PortraitThumbnailFit.isPortrait(1080, 1920));
    }

    @Test
    public void onePixelTallerIsPortrait() {
        assertTrue(PortraitThumbnailFit.isPortrait(359, 360));
    }

    @Test
    public void wideImageIsNotPortrait() {
        assertFalse(PortraitThumbnailFit.isPortrait(1280, 720));
    }

    @Test
    public void fourByThreeIsNotPortrait() {
        // hqdefault.jpg: 480x360 with letterbox bars baked in
        assertFalse(PortraitThumbnailFit.isPortrait(480, 360));
    }

    @Test
    public void squareIsNotPortrait() {
        assertFalse(PortraitThumbnailFit.isPortrait(500, 500));
    }

    @Test
    public void noIntrinsicSizeIsNotPortrait() {
        // ColorDrawable and friends report -1 for both dimensions
        assertFalse(PortraitThumbnailFit.isPortrait(-1, -1));
        assertFalse(PortraitThumbnailFit.isPortrait(-1, 100));
        assertFalse(PortraitThumbnailFit.isPortrait(0, 100));
    }
}
