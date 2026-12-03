package com.example.projectakhirgrafika.graphics;

import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.Matrix;
import com.example.projectakhirgrafika.engine.PhysicsEngine;
import com.example.projectakhirgrafika.model.ObjectType;
import com.example.projectakhirgrafika.model.SimObject;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.List;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

/**
 * Renderer OpenGL ES 2.0 untuk arena 3D, objek Tipe A/B dengan shading Phong, dan loop PhysicsEngine.
 */
public final class ArenaRenderer implements GLSurfaceView.Renderer {
    private static final float CAM_X = 0.0f;
    private static final float CAM_Y = 1.6f;
    private static final float CAM_Z = 6.2f;
    private static final float LIGHT_X = 3.5f;
    private static final float LIGHT_Y = 4.5f;
    private static final float LIGHT_Z = 5.0f;

    private final PhysicsEngine physicsEngine;
    private final CameraController cameraController = new CameraController();
    private final TrailBuffer trailBuffer = new TrailBuffer();
    private final ParticleRenderer particleRenderer = new ParticleRenderer();

    private final float[] viewMatrix = new float[16];
    private final float[] projMatrix = new float[16];
    private final float[] vpMatrix = new float[16];
    private final float[] invVpMatrix = new float[16];
    private final float[] modelMatrix = new float[16];
    private final float[] mvpMatrix = new float[16];
    private final float[] invModelMatrix = new float[16];
    private final float[] normalMatrix = new float[16];

    private int litProgram;
    private int litPosHandle;
    private int litNormHandle;
    private int litMvpHandle;
    private int litModelHandle;
    private int litNormalMatHandle;
    private int litLightPosHandle;
    private int litViewPosHandle;
    private int litColorHandle;

    private int simpleProgram;
    private int simplePosHandle;
    private int simpleMvpHandle;
    private int simpleColorHandle;
    private int simplePointSizeHandle;

    private int skyProgram;
    private int skyPosHandle;
    private int skyTimeHandle;
    private int skyInvVpHandle;
    private FloatBuffer skyQuadBuffer;

    private PyramidMesh pyramidMesh;
    private SphereMesh sphereMesh;
    private ArenaBoundsMesh boundsMesh;
    private int viewportWidth = 1;
    private int viewportHeight = 1;
    private float elapsedSec;
    private long lastFrameNanos;

    public ArenaRenderer(PhysicsEngine physicsEngine) {
        this.physicsEngine = physicsEngine;
    }

    @Override
    public void onSurfaceCreated(GL10 gl, EGLConfig config) {
        GLES20.glClearColor(0.059f, 0.090f, 0.165f, 1.0f);
        GLES20.glEnable(GLES20.GL_DEPTH_TEST);

        litProgram = ShaderHelper.createLitProgram();
        litPosHandle = GLES20.glGetAttribLocation(litProgram, "aPosition");
        litNormHandle = GLES20.glGetAttribLocation(litProgram, "aNormal");
        litMvpHandle = GLES20.glGetUniformLocation(litProgram, "uMvpMatrix");
        litModelHandle = GLES20.glGetUniformLocation(litProgram, "uModelMatrix");
        litNormalMatHandle = GLES20.glGetUniformLocation(litProgram, "uNormalMatrix");
        litLightPosHandle = GLES20.glGetUniformLocation(litProgram, "uLightPos");
        litViewPosHandle = GLES20.glGetUniformLocation(litProgram, "uViewPos");
        litColorHandle = GLES20.glGetUniformLocation(litProgram, "uColor");

        simpleProgram = ShaderHelper.createSimpleProgram();
        simplePosHandle = GLES20.glGetAttribLocation(simpleProgram, "aPosition");
        simpleMvpHandle = GLES20.glGetUniformLocation(simpleProgram, "uMvpMatrix");
        simpleColorHandle = GLES20.glGetUniformLocation(simpleProgram, "uColor");
        simplePointSizeHandle = GLES20.glGetUniformLocation(simpleProgram, "uPointSize");

        skyProgram = ShaderHelper.createSkyProgram();
        skyPosHandle = GLES20.glGetAttribLocation(skyProgram, "aPosition");
        skyTimeHandle = GLES20.glGetUniformLocation(skyProgram, "uTime");
        skyInvVpHandle = GLES20.glGetUniformLocation(skyProgram, "uInvViewProjMatrix");
        float[] skyQuad = {-1f, -1f, 1f, -1f, -1f, 1f, 1f, 1f};
        skyQuadBuffer = ByteBuffer.allocateDirect(skyQuad.length * 4)
                .order(ByteOrder.nativeOrder())
                .asFloatBuffer();
        skyQuadBuffer.put(skyQuad).position(0);

        pyramidMesh = new PyramidMesh();
        sphereMesh = new SphereMesh();
        boundsMesh = new ArenaBoundsMesh();

        cameraController.applyViewMatrix(viewMatrix);
        lastFrameNanos = System.nanoTime();
    }

    public CameraController getCameraController() {
        return cameraController;
    }

    public void spawnBounceParticles(float x, float y, float z, float r, float g, float b) {
        particleRenderer.spawnBurst(x, y, z, r, g, b, 1.8f);
    }

    public void spawnEliminateParticles(float x, float y, float z, float r, float g, float b) {
        particleRenderer.spawnBurst(x, y, z, r, g, b, 2.8f);
    }

    public void resetVisualEffects() {
        trailBuffer.clear();
        particleRenderer.clear();
    }

    @Override
    public void onSurfaceChanged(GL10 gl, int width, int height) {
        viewportWidth = Math.max(width, 1);
        viewportHeight = Math.max(height, 1);
        GLES20.glViewport(0, 0, viewportWidth, viewportHeight);
        float ratio = (float) viewportWidth / viewportHeight;
        Matrix.perspectiveM(projMatrix, 0, 45.0f, ratio, 0.5f, 50.0f);
    }

    @Override
    public void onDrawFrame(GL10 gl) {
        long now = System.nanoTime();
        float dt = (now - lastFrameNanos) * 1e-9f;
        lastFrameNanos = now;
        elapsedSec += Math.min(Math.max(dt, 0.0f), 0.05f);

        physicsEngine.step(dt);
        if (!physicsEngine.getState().paused && !physicsEngine.getState().finished) {
            trailBuffer.record(physicsEngine.getObjects());
        }

        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT | GLES20.GL_DEPTH_BUFFER_BIT);
        cameraController.applyViewMatrix(viewMatrix);
        Matrix.multiplyMM(vpMatrix, 0, projMatrix, 0, viewMatrix, 0);

        drawSkyBackground();
        drawArenaBounds();
        drawTrailsAndParticles(dt);
        drawObjects();
    }

    private void drawSkyBackground() {
        GLES20.glDisable(GLES20.GL_DEPTH_TEST);
        GLES20.glDepthMask(false);
        GLES20.glUseProgram(skyProgram);
        Matrix.invertM(invVpMatrix, 0, vpMatrix, 0);
        GLES20.glUniform1f(skyTimeHandle, elapsedSec);
        GLES20.glUniformMatrix4fv(skyInvVpHandle, 1, false, invVpMatrix, 0);
        skyQuadBuffer.position(0);
        GLES20.glEnableVertexAttribArray(skyPosHandle);
        GLES20.glVertexAttribPointer(skyPosHandle, 2, GLES20.GL_FLOAT, false, 8, skyQuadBuffer);
        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4);
        GLES20.glDisableVertexAttribArray(skyPosHandle);
        GLES20.glDepthMask(true);
        GLES20.glEnable(GLES20.GL_DEPTH_TEST);
    }

    private void drawTrailsAndParticles(float dt) {
        GLES20.glUseProgram(simpleProgram);
        GLES20.glUniformMatrix4fv(simpleMvpHandle, 1, false, vpMatrix, 0);
        GLES20.glUniform1f(simplePointSizeHandle, 1.0f);
        trailBuffer.draw(simplePosHandle, simpleColorHandle, physicsEngine.getObjects());
        particleRenderer.updateAndDraw(dt, simplePosHandle, simpleColorHandle, simplePointSizeHandle);
    }

    private void drawArenaBounds() {
        GLES20.glUseProgram(simpleProgram);
        Matrix.setIdentityM(modelMatrix, 0);
        Matrix.scaleM(modelMatrix, 0,
                PhysicsEngine.ARENA_HALF_X,
                PhysicsEngine.ARENA_HALF_Y,
                PhysicsEngine.ARENA_HALF_Z);
        Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0);

        GLES20.glUniformMatrix4fv(simpleMvpHandle, 1, false, mvpMatrix, 0);
        GLES20.glUniform4f(simpleColorHandle, 0.35f, 0.45f, 0.62f, 1.0f);
        GLES20.glUniform1f(simplePointSizeHandle, 1.0f);
        boundsMesh.draw(simplePosHandle);
    }

    private void drawObjects() {
        GLES20.glUseProgram(litProgram);
        GLES20.glUniform3f(litLightPosHandle, LIGHT_X, LIGHT_Y, LIGHT_Z);
        GLES20.glUniform3f(litViewPosHandle,
                cameraController.getEyeX(), cameraController.getEyeY(), cameraController.getEyeZ());

        List<SimObject> objects = physicsEngine.getObjects();
        for (int i = 0; i < objects.size(); i++) {
            SimObject obj = objects.get(i);
            if (!obj.active) {
                continue;
            }
            Matrix.setIdentityM(modelMatrix, 0);
            Matrix.translateM(modelMatrix, 0, obj.position.x, obj.position.y, obj.position.z);
            Matrix.rotateM(modelMatrix, 0, obj.rotationDeg.x, 1f, 0f, 0f);
            Matrix.rotateM(modelMatrix, 0, obj.rotationDeg.y, 0f, 1f, 0f);
            Matrix.rotateM(modelMatrix, 0, obj.rotationDeg.z, 0f, 0f, 1f);
            Matrix.scaleM(modelMatrix, 0, obj.radius, obj.radius, obj.radius);

            Matrix.invertM(invModelMatrix, 0, modelMatrix, 0);
            Matrix.transposeM(normalMatrix, 0, invModelMatrix, 0);
            Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0);

            GLES20.glUniformMatrix4fv(litMvpHandle, 1, false, mvpMatrix, 0);
            GLES20.glUniformMatrix4fv(litModelHandle, 1, false, modelMatrix, 0);
            GLES20.glUniformMatrix4fv(litNormalMatHandle, 1, false, normalMatrix, 0);
            GLES20.glUniform4fv(litColorHandle, 1, obj.colorRgba, 0);

            if (obj.type == ObjectType.TYPE_A_PYRAMID) {
                pyramidMesh.draw(litPosHandle, litNormHandle);
            } else {
                sphereMesh.draw(litPosHandle, litNormHandle);
            }
        }
    }
}
