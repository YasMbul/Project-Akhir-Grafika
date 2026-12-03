package com.example.projectakhirgrafika.model;

/**
 * Snapshot state global simulasi untuk sinkronisasi antara engine dan HUD.
 */
public final class SimulationState {
    public int scoreA;
    public int scoreB;
    public boolean finished;
    public boolean paused;
    public float speedMultiplier = 1.0f;

    public void reset() {
        scoreA = 0;
        scoreB = 0;
        finished = false;
        paused = false;
    }
}
