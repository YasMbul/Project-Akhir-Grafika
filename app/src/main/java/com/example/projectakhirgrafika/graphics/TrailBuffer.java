package com.example.projectakhirgrafika.graphics;

import android.opengl.GLES20;
import com.example.projectakhirgrafika.model.SimObject;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.List;

/**
 * Ring buffer jejak lintasan 3D per objek tanpa alokasi heap di loop render.
 */
public final class TrailBuffer {
    private static final int MAX_OBJECTS = 4;
    private static final int MAX_POINTS = 28;
    private static final float MIN_STEP_SQ = 0.004f;

    private final float[][] ringPoints = new float[MAX_OBJECTS][MAX_POINTS * 3];
    private final int[] headIndex = new int[MAX_OBJECTS];
    private final int[] pointCount = new int[MAX_OBJECTS];
    private final float[] orderedScratch = new float[MAX_POINTS * 3];
    private final FloatBuffer glBuffer;

    public TrailBuffer() {
        glBuffer = ByteBuffer.allocateDirect(MAX_POINTS * 3 * 4)
                .order(ByteOrder.nativeOrder())
                .asFloatBuffer();
    }

    public void clear() {
        for (int i = 0; i < MAX_OBJECTS; i++) {
            headIndex[i] = 0;
            pointCount[i] = 0;
        }
    }

    public void record(List<SimObject> objects) {
        int n = Math.min(objects.size(), MAX_OBJECTS);
        for (int i = 0; i < n; i++) {
            SimObject obj = objects.get(i);
            if (!obj.active) {
                continue;
            }
            float x = obj.position.x;
            float y = obj.position.y;
            float z = obj.position.z;

            int count = pointCount[i];
            if (count > 0) {
                int lastIdx = ((headIndex[i] - 1 + MAX_POINTS) % MAX_POINTS) * 3;
                float dx = x - ringPoints[i][lastIdx];
                float dy = y - ringPoints[i][lastIdx + 1];
                float dz = z - ringPoints[i][lastIdx + 2];
                if (dx * dx + dy * dy + dz * dz < MIN_STEP_SQ) {
                    continue;
                }
            }

            int writeIdx = headIndex[i] * 3;
            ringPoints[i][writeIdx] = x;
            ringPoints[i][writeIdx + 1] = y;
            ringPoints[i][writeIdx + 2] = z;
            headIndex[i] = (headIndex[i] + 1) % MAX_POINTS;
            if (count < MAX_POINTS) {
                pointCount[i] = count + 1;
            }
        }
    }

    public void draw(int posHandle, int colorHandle, List<SimObject> objects) {
        int n = Math.min(objects.size(), MAX_OBJECTS);
        GLES20.glEnableVertexAttribArray(posHandle);
        for (int i = 0; i < n; i++) {
            SimObject obj = objects.get(i);
            int count = pointCount[i];
            if (!obj.active || count < 2) {
                continue;
            }

            int start = (headIndex[i] - count + MAX_POINTS) % MAX_POINTS;
            for (int p = 0; p < count; p++) {
                int src = ((start + p) % MAX_POINTS) * 3;
                int dst = p * 3;
                orderedScratch[dst] = ringPoints[i][src];
                orderedScratch[dst + 1] = ringPoints[i][src + 1];
                orderedScratch[dst + 2] = ringPoints[i][src + 2];
            }

            glBuffer.clear();
            glBuffer.put(orderedScratch, 0, count * 3).position(0);
            GLES20.glVertexAttribPointer(posHandle, 3, GLES20.GL_FLOAT, false, 12, glBuffer);
            GLES20.glUniform4f(colorHandle,
                    obj.colorRgba[0], obj.colorRgba[1], obj.colorRgba[2], 0.55f);
            GLES20.glDrawArrays(GLES20.GL_LINE_STRIP, 0, count);
        }
        GLES20.glDisableVertexAttribArray(posHandle);
    }
}
