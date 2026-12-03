package com.example.projectakhirgrafika.model;

/**
 * State sebuah objek 3D di arena simulasi.
 */
public final class SimObject {
    public final String id;
    public final ObjectType type;
    public final Vector3 position = new Vector3();
    public final Vector3 velocity = new Vector3();
    public final Vector3 rotationDeg = new Vector3();
    public final Vector3 rotationSpeedDeg = new Vector3();
    public final float[] colorRgba = new float[4];
    public final float radius;
    public boolean active = true;

    public SimObject(String id, ObjectType type, float radius, float r, float g, float b, float a) {
        this.id = id;
        this.type = type;
        this.radius = radius;
        this.colorRgba[0] = r;
        this.colorRgba[1] = g;
        this.colorRgba[2] = b;
        this.colorRgba[3] = a;
    }
}
