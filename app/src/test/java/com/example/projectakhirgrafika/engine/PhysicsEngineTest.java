package com.example.projectakhirgrafika.engine;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.projectakhirgrafika.model.ObjectType;
import com.example.projectakhirgrafika.model.SimObject;
import org.junit.Test;

public class PhysicsEngineTest {

    @Test
    public void wallBounce_reversesVelocityAndClampsInsideArena() {
        PhysicsEngine engine = new PhysicsEngine();
        SimObject a1 = engine.getObjects().get(0);
        // Nonaktifkan objek lain agar tidak bertabrakan selama uji dinding.
        for (int i = 1; i < engine.getObjects().size(); i++) {
            engine.getObjects().get(i).active = false;
        }
        a1.position.set(PhysicsEngine.ARENA_HALF_X - a1.radius - 0.01f, 0f, 0f);
        a1.velocity.set(2.0f, 0f, 0f);

        engine.step(0.05f);

        assertTrue(a1.velocity.x < 0f);
        assertTrue(a1.position.x <= PhysicsEngine.ARENA_HALF_X - a1.radius + 1e-5f);
    }

    @Test
    public void sameTypeCollision_setsScoreToOneAndDeactivatesPair() {
        PhysicsEngine engine = new PhysicsEngine();
        SimObject a1 = engine.getObjects().get(0);
        SimObject a2 = engine.getObjects().get(1);
        SimObject b1 = engine.getObjects().get(2);
        b1.position.set(2.0f, 1.4f, 0f);
        b1.velocity.set(0f, 0f, 0f);
        engine.getObjects().get(3).active = false;

        a1.position.set(-0.2f, 0f, 0f);
        a1.velocity.set(1.0f, 0f, 0f);
        a2.position.set(0.2f, 0f, 0f);
        a2.velocity.set(-1.0f, 0f, 0f);

        engine.step(0.02f);

        assertFalse(a1.active);
        assertFalse(a2.active);
        assertEquals(1, engine.getState().scoreA);
        assertEquals(0, engine.getState().scoreB);
        assertFalse(engine.getState().finished);
    }

    @Test
    public void differentTypeCollision_bouncesWithoutChangingScore() {
        PhysicsEngine engine = new PhysicsEngine();
        SimObject a1 = engine.getObjects().get(0); // TYPE_A_PYRAMID
        SimObject b1 = engine.getObjects().get(2); // TYPE_B_SPHERE
        engine.getObjects().get(1).active = false;
        engine.getObjects().get(3).active = false;

        a1.position.set(-0.25f, 0f, 0f);
        a1.velocity.set(1.5f, 0f, 0f);
        b1.position.set(0.25f, 0f, 0f);
        b1.velocity.set(-1.5f, 0f, 0f);

        final boolean[] bounced = {false};
        engine.setListener(new SimulationListener() {
            @Override
            public void onScoreChanged(int scoreA, int scoreB) {
            }

            @Override
            public void onFinished() {
            }

            @Override
            public void onBounce(float x, float y, float z, float r, float g, float b) {
                bounced[0] = true;
            }

            @Override
            public void onPairEliminated(ObjectType type, float x, float y, float z, float r, float g, float b) {
            }
        });

        engine.step(0.02f);

        assertTrue(bounced[0]);
        assertTrue(a1.active);
        assertTrue(b1.active);
        assertTrue(a1.velocity.x < 0f);
        assertTrue(b1.velocity.x > 0f);
        assertEquals(0, engine.getState().scoreA);
        assertEquals(0, engine.getState().scoreB);
    }

    @Test
    public void allObjectsEliminated_triggersFinishedAndResetRestoresAll() {
        PhysicsEngine engine = new PhysicsEngine();
        final int[] finishCalls = {0};
        engine.setListener(new SimulationListener() {
            @Override
            public void onScoreChanged(int scoreA, int scoreB) {
            }

            @Override
            public void onFinished() {
                finishCalls[0]++;
            }

            @Override
            public void onBounce(float x, float y, float z, float r, float g, float b) {
            }

            @Override
            public void onPairEliminated(ObjectType type, float x, float y, float z, float r, float g, float b) {
            }
        });

        SimObject a1 = engine.getObjects().get(0);
        SimObject a2 = engine.getObjects().get(1);
        SimObject b1 = engine.getObjects().get(2);
        SimObject b2 = engine.getObjects().get(3);

        a1.position.set(-1.0f, 0f, 0f);
        a1.velocity.set(1.0f, 0f, 0f);
        a2.position.set(-0.6f, 0f, 0f);
        a2.velocity.set(-1.0f, 0f, 0f);

        b1.position.set(0.6f, 0f, 0f);
        b1.velocity.set(1.0f, 0f, 0f);
        b2.position.set(1.0f, 0f, 0f);
        b2.velocity.set(-1.0f, 0f, 0f);

        engine.step(0.02f);

        assertEquals(1, engine.getState().scoreA);
        assertEquals(1, engine.getState().scoreB);
        assertTrue(engine.getState().finished);
        assertEquals(1, finishCalls[0]);

        engine.reset();

        assertEquals(0, engine.getState().scoreA);
        assertEquals(0, engine.getState().scoreB);
        assertFalse(engine.getState().finished);
        for (SimObject obj : engine.getObjects()) {
            assertTrue(obj.active);
        }
    }
}
