package com.example.projectakhirgrafika.graphics;

/**
 * Mesh piramida segiempat satuan (Tipe A) dengan normal per-face untuk shading tegas.
 */
public final class PyramidMesh extends Mesh {

    public PyramidMesh() {
        super(buildVertices(), null);
    }

    private static float[] buildVertices() {
        float topY = 0.95f;
        float baseY = -0.65f;
        float h = 0.75f;

        float[] apex = {0f, topY, 0f};
        float[] fl = {-h, baseY, h};
        float[] fr = {h, baseY, h};
        float[] br = {h, baseY, -h};
        float[] bl = {-h, baseY, -h};

        float[] out = new float[18 * 6];
        int idx = 0;
        idx = addTriangle(out, idx, apex, fl, fr);
        idx = addTriangle(out, idx, apex, fr, br);
        idx = addTriangle(out, idx, apex, br, bl);
        idx = addTriangle(out, idx, apex, bl, fl);
        idx = addTriangle(out, idx, fl, bl, br);
        addTriangle(out, idx, fl, br, fr);
        return out;
    }

    private static int addTriangle(float[] out, int offset, float[] a, float[] b, float[] c) {
        float ux = b[0] - a[0];
        float uy = b[1] - a[1];
        float uz = b[2] - a[2];
        float vx = c[0] - a[0];
        float vy = c[1] - a[1];
        float vz = c[2] - a[2];

        float nx = uy * vz - uz * vy;
        float ny = uz * vx - ux * vz;
        float nz = ux * vy - uy * vx;
        float len = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (len > 1e-6f) {
            nx /= len;
            ny /= len;
            nz /= len;
        }

        offset = putVertex(out, offset, a, nx, ny, nz);
        offset = putVertex(out, offset, b, nx, ny, nz);
        return putVertex(out, offset, c, nx, ny, nz);
    }

    private static int putVertex(float[] out, int offset, float[] p, float nx, float ny, float nz) {
        out[offset++] = p[0];
        out[offset++] = p[1];
        out[offset++] = p[2];
        out[offset++] = nx;
        out[offset++] = ny;
        out[offset++] = nz;
        return offset;
    }
}
