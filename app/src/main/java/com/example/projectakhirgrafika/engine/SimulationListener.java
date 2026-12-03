package com.example.projectakhirgrafika.engine;

import com.example.projectakhirgrafika.model.ObjectType;

/**
 * Callback event dari PhysicsEngine menuju UI HUD dan FeedbackManager.
 */
public interface SimulationListener {
    void onScoreChanged(int scoreA, int scoreB);

    void onFinished();

    void onBounce(float x, float y, float z, float r, float g, float b);

    void onPairEliminated(ObjectType type, float x, float y, float z, float r, float g, float b);
}
