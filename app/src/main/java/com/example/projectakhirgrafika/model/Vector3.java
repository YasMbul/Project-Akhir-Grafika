package com.example.projectakhirgrafika.model;

/**
 * Vektor 3D mutable untuk menghindari alokasi objek berulang di loop fisika/render.
 */
public final class Vector3 {
    public float x;
    public float y;
    public float z;

    public Vector3() {
    }

    public Vector3(float x, float y, float z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public void set(float x, float y, float z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public void set(Vector3 other) {
        this.x = other.x;
        this.y = other.y;
        this.z = other.z;
    }

    public void addScaled(Vector3 v, float scale) {
        this.x += v.x * scale;
        this.y += v.y * scale;
        this.z += v.z * scale;
    }

    public float dot(Vector3 other) {
        return x * other.x + y * other.y + z * other.z;
    }

    public float lengthSquared() {
        return x * x + y * y + z * z;
    }

    public float length() {
        return (float) Math.sqrt(lengthSquared());
    }

    public boolean normalize() {
        float len = length();
        if (len < 1e-6f) {
            return false;
        }
        float inv = 1.0f / len;
        x *= inv;
        y *= inv;
        z *= inv;
        return true;
    }
}
