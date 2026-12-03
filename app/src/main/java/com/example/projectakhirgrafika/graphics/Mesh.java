package com.example.projectakhirgrafika.graphics;

import android.opengl.GLES20;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.ShortBuffer;

/**
 * Holder buffer vertex (posisi + normal interleaved) dan index opsional untuk mesh 3D.
 */
public class Mesh {
    private static final int FLOATS_PER_VERTEX = 6;
    private static final int STRIDE_BYTES = FLOATS_PER_VERTEX * 4;

    private final FloatBuffer vertexBuffer;
    private final ShortBuffer indexBuffer;
    private final int vertexCount;
    private final int indexCount;

    public Mesh(float[] vertices, short[] indices) {
        this.vertexCount = vertices.length / FLOATS_PER_VERTEX;
        this.vertexBuffer = ByteBuffer.allocateDirect(vertices.length * 4)
                .order(ByteOrder.nativeOrder())
                .asFloatBuffer();
        this.vertexBuffer.put(vertices).position(0);

        if (indices != null && indices.length > 0) {
            this.indexCount = indices.length;
            this.indexBuffer = ByteBuffer.allocateDirect(indices.length * 2)
                    .order(ByteOrder.nativeOrder())
                    .asShortBuffer();
            this.indexBuffer.put(indices).position(0);
        } else {
            this.indexCount = 0;
            this.indexBuffer = null;
        }
    }

    public void draw(int positionHandle, int normalHandle) {
        if (vertexCount <= 0) {
            return;
        }
        vertexBuffer.position(0);
        GLES20.glEnableVertexAttribArray(positionHandle);
        GLES20.glVertexAttribPointer(positionHandle, 3, GLES20.GL_FLOAT, false, STRIDE_BYTES, vertexBuffer);

        if (normalHandle >= 0) {
            vertexBuffer.position(3);
            GLES20.glEnableVertexAttribArray(normalHandle);
            GLES20.glVertexAttribPointer(normalHandle, 3, GLES20.GL_FLOAT, false, STRIDE_BYTES, vertexBuffer);
        }

        if (indexBuffer != null && indexCount > 0) {
            indexBuffer.position(0);
            GLES20.glDrawElements(GLES20.GL_TRIANGLES, indexCount, GLES20.GL_UNSIGNED_SHORT, indexBuffer);
        } else {
            GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, vertexCount);
        }

        GLES20.glDisableVertexAttribArray(positionHandle);
        if (normalHandle >= 0) {
            GLES20.glDisableVertexAttribArray(normalHandle);
        }
    }
}
