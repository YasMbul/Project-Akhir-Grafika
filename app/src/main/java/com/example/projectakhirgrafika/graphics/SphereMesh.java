package com.example.projectakhirgrafika.graphics;

/**
 * Mesh UV-Sphere satuan (Tipe B) dengan smooth normals.
 */
public final class SphereMesh extends Mesh {
    private static final int STACKS = 18;
    private static final int SLICES = 24;

    public SphereMesh() {
        super(buildVertices(), buildIndices());
    }

    private static float[] buildVertices() {
        int count = (STACKS + 1) * (SLICES + 1);
        float[] vertices = new float[count * 6];
        int idx = 0;

        for (int i = 0; i <= STACKS; i++) {
            double phi = Math.PI * i / STACKS;
            float sinPhi = (float) Math.sin(phi);
            float cosPhi = (float) Math.cos(phi);

            for (int j = 0; j <= SLICES; j++) {
                double theta = 2.0 * Math.PI * j / SLICES;
                float x = (float) (sinPhi * Math.cos(theta));
                float y = cosPhi;
                float z = (float) (sinPhi * Math.sin(theta));

                vertices[idx++] = x;
                vertices[idx++] = y;
                vertices[idx++] = z;
                vertices[idx++] = x;
                vertices[idx++] = y;
                vertices[idx++] = z;
            }
        }
        return vertices;
    }

    private static short[] buildIndices() {
        short[] indices = new short[STACKS * SLICES * 6];
        int idx = 0;
        int rowStride = SLICES + 1;

        for (int i = 0; i < STACKS; i++) {
            for (int j = 0; j < SLICES; j++) {
                short a = (short) (i * rowStride + j);
                short b = (short) ((i + 1) * rowStride + j);
                short c = (short) ((i + 1) * rowStride + j + 1);
                short d = (short) (i * rowStride + j + 1);

                indices[idx++] = a;
                indices[idx++] = b;
                indices[idx++] = d;
                indices[idx++] = b;
                indices[idx++] = c;
                indices[idx++] = d;
            }
        }
        return indices;
    }
}
