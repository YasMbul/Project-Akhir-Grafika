package com.example.projectakhirgrafika.engine;

import com.example.projectakhirgrafika.model.ObjectType;
import com.example.projectakhirgrafika.model.SimObject;
import com.example.projectakhirgrafika.model.SimulationState;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Engine simulasi gerak 3D, pantulan dinding arena, dan aturan tumbukan.
 */
public final class PhysicsEngine {
    public static final float ARENA_HALF_X = 2.6f;
    public static final float ARENA_HALF_Y = 1.8f;
    public static final float ARENA_HALF_Z = 1.1f;
    public static final float MAX_DT_SEC = 0.05f;

    private static final float PYRAMID_RADIUS = 0.36f;
    private static final float SPHERE_RADIUS = 0.34f;

    private final List<SimObject> objects = new ArrayList<>(4);
    private final List<SimObject> unmodifiableObjects = Collections.unmodifiableList(objects);
    private final SimulationState state = new SimulationState();
    private final CollisionDetector collisionDetector = new CollisionDetector();
    private SimulationListener listener;

    public PhysicsEngine() {
        reset();
    }

    public void setListener(SimulationListener listener) {
        this.listener = listener;
    }

    public List<SimObject> getObjects() {
        return unmodifiableObjects;
    }

    public SimulationState getState() {
        return state;
    }

    public void setPaused(boolean paused) {
        state.paused = paused;
    }

    public void setSpeedMultiplier(float multiplier) {
        state.speedMultiplier = Math.max(0.25f, Math.min(multiplier, 3.0f));
    }

    public void reset() {
        objects.clear();
        state.reset();

        SimObject a1 = new SimObject("A1", ObjectType.TYPE_A_PYRAMID, PYRAMID_RADIUS, 0.145f, 0.388f, 0.922f, 1.0f);
        a1.position.set(-1.6f, 0.9f, 0.35f);
        a1.velocity.set(1.45f, -0.95f, -0.55f);
        a1.rotationSpeedDeg.set(45f, 70f, 30f);

        SimObject a2 = new SimObject("A2", ObjectType.TYPE_A_PYRAMID, PYRAMID_RADIUS, 0.863f, 0.149f, 0.149f, 1.0f);
        a2.position.set(1.6f, -0.8f, -0.35f);
        a2.velocity.set(-1.35f, 1.05f, 0.50f);
        a2.rotationSpeedDeg.set(-55f, 60f, -40f);

        SimObject b1 = new SimObject("B1", ObjectType.TYPE_B_SPHERE, SPHERE_RADIUS, 0.863f, 0.149f, 0.149f, 1.0f);
        b1.position.set(1.5f, 0.95f, 0.30f);
        b1.velocity.set(-1.25f, -1.10f, -0.45f);
        b1.rotationSpeedDeg.set(35f, -50f, 45f);

        SimObject b2 = new SimObject("B2", ObjectType.TYPE_B_SPHERE, SPHERE_RADIUS, 0.145f, 0.388f, 0.922f, 1.0f);
        b2.position.set(-1.5f, -0.95f, -0.30f);
        b2.velocity.set(1.30f, 1.00f, 0.60f);
        b2.rotationSpeedDeg.set(-40f, 55f, -35f);

        objects.add(a1);
        objects.add(a2);
        objects.add(b1);
        objects.add(b2);

        if (listener != null) {
            listener.onScoreChanged(state.scoreA, state.scoreB);
        }
    }

    public void step(float rawDeltaSec) {
        if (state.paused || state.finished || rawDeltaSec <= 0.0f) {
            return;
        }
        float dt = Math.min(rawDeltaSec, MAX_DT_SEC) * state.speedMultiplier;

        for (int i = 0; i < objects.size(); i++) {
            SimObject obj = objects.get(i);
            if (!obj.active) {
                continue;
            }
            obj.position.addScaled(obj.velocity, dt);
            obj.rotationDeg.addScaled(obj.rotationSpeedDeg, dt);
            clampAndBounceWalls(obj);
        }

        collisionDetector.resolve(objects, state, listener);

        if (!state.finished && countActiveObjects() == 0) {
            state.finished = true;
            if (listener != null) {
                listener.onFinished();
            }
        }
    }

    private int countActiveObjects() {
        int active = 0;
        for (int i = 0; i < objects.size(); i++) {
            if (objects.get(i).active) {
                active++;
            }
        }
        return active;
    }

    private void clampAndBounceWalls(SimObject obj) {
        float maxX = ARENA_HALF_X - obj.radius;
        if (obj.position.x > maxX) {
            obj.position.x = maxX;
            if (obj.velocity.x > 0.0f) obj.velocity.x = -obj.velocity.x;
        } else if (obj.position.x < -maxX) {
            obj.position.x = -maxX;
            if (obj.velocity.x < 0.0f) obj.velocity.x = -obj.velocity.x;
        }

        float maxY = ARENA_HALF_Y - obj.radius;
        if (obj.position.y > maxY) {
            obj.position.y = maxY;
            if (obj.velocity.y > 0.0f) obj.velocity.y = -obj.velocity.y;
        } else if (obj.position.y < -maxY) {
            obj.position.y = -maxY;
            if (obj.velocity.y < 0.0f) obj.velocity.y = -obj.velocity.y;
        }

        float maxZ = ARENA_HALF_Z - obj.radius;
        if (obj.position.z > maxZ) {
            obj.position.z = maxZ;
            if (obj.velocity.z > 0.0f) obj.velocity.z = -obj.velocity.z;
        } else if (obj.position.z < -maxZ) {
            obj.position.z = -maxZ;
            if (obj.velocity.z < 0.0f) obj.velocity.z = -obj.velocity.z;
        }
    }
}
