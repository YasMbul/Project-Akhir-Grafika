package com.example.projectakhirgrafika.graphics;

import android.opengl.GLES20;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

/**
 * Renderer partikel percikan singkat saat pantulan atau penghapusan pasangan objek.
 */
public final class ParticleRenderer {
    private static final int MAX_PARTICLES = 96;
    private static final int PARTICLES_PER_BURST = 12;
    private static final float BURST_DURATION_SEC = 0.45f;

    private final float[] pos = new float[MAX_PARTICLES * 3];
    private final float[] vel = new float[MAX_PARTICLES * 3];
    private final float[] color = new float[MAX_PARTICLES * 3];
    private final float[] life = new float[MAX_PARTICLES];
    private final float[] drawScratch = new float[MAX_PARTICLES * 3];
    private final FloatBuffer glBuffer;
    private int nextSlot;

    public ParticleRenderer() {
        glBuffer = ByteBuffer.allocateDirect(MAX_PARTICLES * 3 * 4)
                .order(ByteOrder.nativeOrder())
                .asFloatBuffer();
    }

    public void clear() {
        for (int i = 0; i < MAX_PARTICLES; i++) {
            life[i] = 0.0f;
        }
        nextSlot = 0;
    }

    public void spawnBurst(float x, float y, float z, float r, float g, float b, float speedScale) {
        for (int i = 0; i < PARTICLES_PER_BURST; i++) {
            int idx = nextSlot;
            nextSlot = (nextSlot + 1) % MAX_PARTICLES;

            double theta = (2.0 * Math.PI * i) / PARTICLES_PER_BURST;
            double phi = ((i % 3) - 1) * 0.55;
            float cosPhi = (float) Math.cos(phi);
            float vx = (float) (cosPhi * Math.cos(theta)) * speedScale;
            float vy = (float) Math.sin(phi) * speedScale + 0.35f;
            float vz = (float) (cosPhi * Math.sin(theta)) * speedScale;

            int base = idx * 3;
            pos[base] = x;
            pos[base + 1] = y;
            pos[base + 2] = z;
            vel[base] = vx;
            vel[base + 1] = vy;
            vel[base + 2] = vz;
            color[base] = r;
            color[base + 1] = g;
            color[base + 2] = b;
            life[idx] = BURST_DURATION_SEC;
        }
    }

    public void updateAndDraw(float dt, int posHandle, int colorHandle, int pointSizeHandle) {
        int activeCount = 0;
        float avgR = 1.0f;
        float avgG = 1.0f;
        float avgB = 1.0f;

        for (int i = 0; i < MAX_PARTICLES; i++) {
            if (life[i] <= 0.0f) {
                continue;
            }
            life[i] -= dt;
            if (life[i] <= 0.0f) {
                continue;
            }
            int base = i * 3;
            pos[base] += vel[base] * dt;
            pos[base + 1] += vel[base + 1] * dt;
            pos[base + 2] += vel[base + 2] * dt;

            int dst = activeCount * 3;
            drawScratch[dst] = pos[base];
            drawScratch[dst + 1] = pos[base + 1];
            drawScratch[dst + 2] = pos[base + 2];
            avgR = color[base];
            avgG = color[base + 1];
            avgB = color[base + 2];
            activeCount++;
        }

        if (activeCount == 0) {
            return;
        }

        glBuffer.clear();
        glBuffer.put(drawScratch, 0, activeCount * 3).position(0);
        GLES20.glEnableVertexAttribArray(posHandle);
        GLES20.glVertexAttribPointer(posHandle, 3, GLES20.GL_FLOAT, false, 12, glBuffer);
        GLES20.glUniform4f(colorHandle, avgR, avgG, avgB, 0.9f);
        GLES20.glUniform1f(pointSizeHandle, 10.0f);
        GLES20.glDrawArrays(GLES20.GL_POINTS, 0, activeCount);
        GLES20.glDisableVertexAttribArray(posHandle);
    }
}
