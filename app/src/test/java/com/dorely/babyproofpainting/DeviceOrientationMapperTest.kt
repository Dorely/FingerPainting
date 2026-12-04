package com.dorely.babyproofpainting

import org.junit.Assert.assertEquals
import org.junit.Test

class DeviceOrientationMapperTest {

    @Test
    fun snapsAllFourCardinalOrientationsWithHysteresis() {
        // Starts upright at 0°; 55° stays snapped to 0° because 45 + 15 = 60°
        assertEquals(0, DeviceOrientationMapper.snapDeviceOrientation(55, currentSnappedDegrees = 0))
        // Past 60° switches cleanly to 90°
        assertEquals(90, DeviceOrientationMapper.snapDeviceOrientation(65, currentSnappedDegrees = 0))
        // 270° (landscape CCW, top left) snaps to 270°
        assertEquals(270, DeviceOrientationMapper.snapDeviceOrientation(270, currentSnappedDegrees = 0))
        // 180° (upside down) snaps to 180°
        assertEquals(180, DeviceOrientationMapper.snapDeviceOrientation(182, currentSnappedDegrees = 90))
        // Unknown orientation keeps current angle
        assertEquals(
            270,
            DeviceOrientationMapper.snapDeviceOrientation(
                DeviceOrientationMapper.ORIENTATION_UNKNOWN,
                currentSnappedDegrees = 270,
            ),
        )
    }

    @Test
    fun computesUprightViewRotationForLockedPortraitAndRotatedTablets() {
        // Locked portrait phone (windowRotation = 0):
        assertEquals(0, DeviceOrientationMapper.computeUprightViewRotation(0, windowRotationDegrees = 0))
        assertEquals(90, DeviceOrientationMapper.computeUprightViewRotation(270, windowRotationDegrees = 0))
        assertEquals(180, DeviceOrientationMapper.computeUprightViewRotation(180, windowRotationDegrees = 0))
        assertEquals(270, DeviceOrientationMapper.computeUprightViewRotation(90, windowRotationDegrees = 0))

        // Tablet where Android rotated the display 90° CCW (windowRotation = 90, sensor = 270):
        assertEquals(0, DeviceOrientationMapper.computeUprightViewRotation(270, windowRotationDegrees = 90))
        // Tablet where Android rotated the display 90° CW (windowRotation = 270, sensor = 90):
        assertEquals(0, DeviceOrientationMapper.computeUprightViewRotation(90, windowRotationDegrees = 270))
    }

    @Test
    fun picksShortestRotationPathAcrossZeroBoundary() {
        assertEquals(-90f, DeviceOrientationMapper.shortestRotationTarget(0f, 270), 0.001f)
        assertEquals(0f, DeviceOrientationMapper.shortestRotationTarget(-90f, 0), 0.001f)
        assertEquals(90f, DeviceOrientationMapper.shortestRotationTarget(0f, 90), 0.001f)
        assertEquals(360f, DeviceOrientationMapper.shortestRotationTarget(270f, 0), 0.001f)
    }

    @Test
    fun locksPortraitOnlyOnPhonesAndAllowsFullScreenTablets() {
        assertEquals(true, DeviceOrientationMapper.shouldLockPortrait(360))
        assertEquals(true, DeviceOrientationMapper.shouldLockPortrait(411))
        assertEquals(true, DeviceOrientationMapper.shouldLockPortrait(599))
        assertEquals(false, DeviceOrientationMapper.shouldLockPortrait(600))
        assertEquals(false, DeviceOrientationMapper.shouldLockPortrait(800))
    }
}
