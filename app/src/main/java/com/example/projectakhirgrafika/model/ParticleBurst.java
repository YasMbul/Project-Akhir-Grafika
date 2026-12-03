package com.example.projectakhirgrafika.model;

/**
 * Data efek ledakan partikel singkat saat pantulan atau penghapusan pasangan objek.
 */
public final class ParticleBurst {
    public final Vector3 position = new Vector3();
    public final float[] colorRgba = new float[4];
    public float ageSec;
    public float durationSec;
    public boolean active;
}
