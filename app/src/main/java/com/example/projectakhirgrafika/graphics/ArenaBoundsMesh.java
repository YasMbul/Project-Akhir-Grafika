package com.example.projectakhirgrafika.graphics;

import android.opengl.GLES20;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

/**
 * Wireframe kotak pembatas arena [-1, 1]^3 yang diskalakan sesuai ukuran arena.
 */
public final class ArenaBoundsMesh {
    private static final float[] LINE_VERTICES = {
            // 4 rusuk bawah
            -1f, -1f, -1f,  1f, -1f, -1f,
             1f, -1f, -1f,  1f, -1f,  1f,
             1f, -1f,  1f, -1f, -1f,  1f,
            -1f, -1f,  1f, -1f, -1f, -1f,
            // 4 rusuk atas
            -1f,  1f, -1f,  1f,  1f, -1f,
             1f,  1f, -1f,  1f,  1f,  1f,
             1f,  1f,  1f, -1f,  1f,  1f,
            -1f,  1f,  1f, -1f,  1f, -1f,
            // 4 rusuk vertikal
            -1f, -1f, -1f, -1f,  1f, -1f,
             1f, -1f, -1f,  1f,  1f, -1f,
             1f, -1f,  1f,  1f,  1f,  1f,
            -1f, -1f,  1f, -1f,  1f,  1f
    };

    private final FloatBuffer vertexBuffer;
    private final int vertexCount = LINE_VERTICES.length / 3;

    public ArenaBoundsMesh() {
        vertexBuffer = ByteBuffer.allocateDirect(LINE_VERTICES.length * 4)
                .order(ByteOrder.nativeOrder())
                .asFloatBuffer();
        vertexBuffer.put(LINE_VERTICES).position(0);
    }

    public void draw(int positionHandle) {
        vertexBuffer.position(0);
        GLES20.glEnableVertexAttribArray(positionHandle);
        GLES20.glVertexAttribPointer(positionHandle, 3, GLES20.GL_FLOAT, false, 12, vertexBuffer);
        GLES20.glDrawArrays(GLES20.GL_LINES, 0, vertexCount);
        GLES20.glDisableVertexAttribArray(positionHandle);
    }
}
