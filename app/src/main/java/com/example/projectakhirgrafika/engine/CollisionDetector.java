package com.example.projectakhirgrafika.engine;

import com.example.projectakhirgrafika.model.ObjectType;
import com.example.projectakhirgrafika.model.SimObject;
import com.example.projectakhirgrafika.model.SimulationState;
import java.util.List;

/**
 * Deteksi dan resolusi tumbukan bounding-sphere antar-objek aktif.
 */
public final class CollisionDetector {

    public void resolve(List<SimObject> objects, SimulationState state, SimulationListener listener) {
        int count = objects.size();
        for (int i = 0; i < count; i++) {
            SimObject a = objects.get(i);
            if (!a.active) {
                continue;
            }
            for (int j = i + 1; j < count; j++) {
                SimObject b = objects.get(j);
                if (!b.active) {
                    continue;
                }
                if (resolvePair(a, b, state, listener) && !a.active) {
                    break;
                }
            }
        }
    }

    private boolean resolvePair(
            SimObject a, SimObject b, SimulationState state, SimulationListener listener) {
        float dx = b.position.x - a.position.x;
        float dy = b.position.y - a.position.y;
        float dz = b.position.z - a.position.z;
        float minDist = a.radius + b.radius;
        float distSq = dx * dx + dy * dy + dz * dz;
        if (distSq > minDist * minDist) {
            return false;
        }

        float midX = (a.position.x + b.position.x) * 0.5f;
        float midY = (a.position.y + b.position.y) * 0.5f;
        float midZ = (a.position.z + b.position.z) * 0.5f;

        if (a.type == b.type) {
            a.active = false;
            b.active = false;
            if (a.type == ObjectType.TYPE_A_PYRAMID) {
                state.scoreA = 1;
            } else {
                state.scoreB = 1;
            }
            if (listener != null) {
                listener.onPairEliminated(
                        a.type, midX, midY, midZ,
                        a.colorRgba[0], a.colorRgba[1], a.colorRgba[2]);
                listener.onScoreChanged(state.scoreA, state.scoreB);
            }
            return true;
        }

        float dist = (float) Math.sqrt(distSq);
        float nx;
        float ny;
        float nz;
        if (dist < 1e-5f) {
            nx = 1.0f;
            ny = 0.0f;
            nz = 0.0f;
        } else {
            float invDist = 1.0f / dist;
            nx = dx * invDist;
            ny = dy * invDist;
            nz = dz * invDist;
        }

        // Pisahkan overlap secara simetris agar objek berbeda jenis tidak saling menempel.
        float overlap = minDist - dist;
        if (overlap > 0.0f) {
            float half = overlap * 0.5f;
            a.position.x -= nx * half;
            a.position.y -= ny * half;
            a.position.z -= nz * half;
            b.position.x += nx * half;
            b.position.y += ny * half;
            b.position.z += nz * half;
        }

        float rvx = b.velocity.x - a.velocity.x;
        float rvy = b.velocity.y - a.velocity.y;
        float rvz = b.velocity.z - a.velocity.z;
        float velAlongNormal = rvx * nx + rvy * ny + rvz * nz;
        if (velAlongNormal < 0.0f) {
            a.velocity.x += velAlongNormal * nx;
            a.velocity.y += velAlongNormal * ny;
            a.velocity.z += velAlongNormal * nz;
            b.velocity.x -= velAlongNormal * nx;
            b.velocity.y -= velAlongNormal * ny;
            b.velocity.z -= velAlongNormal * nz;
            if (listener != null) {
                listener.onBounce(midX, midY, midZ, 1.0f, 0.95f, 0.65f);
            }
        }
        return true;
    }
}
