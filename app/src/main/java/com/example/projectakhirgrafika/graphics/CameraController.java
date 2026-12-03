package com.example.projectakhirgrafika.graphics;

import android.opengl.Matrix;

/**
 * Pengontrol kamera orbit 3D (azimuth, elevasi, zoom) di sekitar pusat arena.
 */
public final class CameraController {
    private static final float DEFAULT_AZIMUTH_DEG = 0.0f;
    private static final float DEFAULT_ELEVATION_DEG = 16.0f;
    private static final float DEFAULT_DISTANCE = 6.4f;

    private static final float MIN_ELEVATION_DEG = -75.0f;
    private static final float MAX_ELEVATION_DEG = 75.0f;
    private static final float MIN_DISTANCE = 3.5f;
    private static final float MAX_DISTANCE = 12.0f;

    private float azimuthDeg = DEFAULT_AZIMUTH_DEG;
    private float elevationDeg = DEFAULT_ELEVATION_DEG;
    private float distance = DEFAULT_DISTANCE;
    private float eyeX;
    private float eyeY;
    private float eyeZ;

    public CameraController() {
        updateEyePosition();
    }

    public void orbit(float deltaAzimuthDeg, float deltaElevationDeg) {
        azimuthDeg += deltaAzimuthDeg;
        elevationDeg = clamp(elevationDeg + deltaElevationDeg, MIN_ELEVATION_DEG, MAX_ELEVATION_DEG);
        updateEyePosition();
    }

    public void zoom(float scaleFactor) {
        if (scaleFactor <= 0.01f) {
            return;
        }
        distance = clamp(distance / scaleFactor, MIN_DISTANCE, MAX_DISTANCE);
        updateEyePosition();
    }

    public void reset() {
        azimuthDeg = DEFAULT_AZIMUTH_DEG;
        elevationDeg = DEFAULT_ELEVATION_DEG;
        distance = DEFAULT_DISTANCE;
        updateEyePosition();
    }

    public void applyViewMatrix(float[] viewMatrix) {
        Matrix.setLookAtM(viewMatrix, 0, eyeX, eyeY, eyeZ, 0f, 0f, 0f, 0f, 1f, 0f);
    }

    public float getEyeX() {
        return eyeX;
    }

    public float getEyeY() {
        return eyeY;
    }

    public float getEyeZ() {
        return eyeZ;
    }

    private void updateEyePosition() {
        double azRad = Math.toRadians(azimuthDeg);
        double elRad = Math.toRadians(elevationDeg);
        double cosEl = Math.cos(elRad);
        eyeX = (float) (distance * cosEl * Math.sin(azRad));
        eyeY = (float) (distance * Math.sin(elRad));
        eyeZ = (float) (distance * cosEl * Math.cos(azRad));
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(value, max));
    }
}
