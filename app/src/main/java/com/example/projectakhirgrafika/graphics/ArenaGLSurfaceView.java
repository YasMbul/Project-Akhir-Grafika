package com.example.projectakhirgrafika.graphics;

import android.content.Context;
import android.opengl.GLSurfaceView;
import android.util.AttributeSet;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import com.example.projectakhirgrafika.engine.PhysicsEngine;

/**
 * GLSurfaceView untuk arena simulasi 3D dengan dukungan gesture orbit dan pinch-zoom kamera.
 */
public final class ArenaGLSurfaceView extends GLSurfaceView {
    private static final float ORBIT_SENSITIVITY = 0.35f;

    private final PhysicsEngine physicsEngine;
    private final ArenaRenderer renderer;
    private final GestureDetector gestureDetector;
    private final ScaleGestureDetector scaleDetector;

    public ArenaGLSurfaceView(Context context) {
        this(context, null);
    }

    public ArenaGLSurfaceView(Context context, AttributeSet attrs) {
        super(context, attrs);
        setEGLContextClientVersion(2);
        physicsEngine = new PhysicsEngine();
        renderer = new ArenaRenderer(physicsEngine);
        setRenderer(renderer);
        setRenderMode(GLSurfaceView.RENDERMODE_CONTINUOUSLY);

        gestureDetector = new GestureDetector(context, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onScroll(MotionEvent e1, MotionEvent e2, float distanceX, float distanceY) {
                float dAz = -distanceX * ORBIT_SENSITIVITY;
                float dEl = distanceY * ORBIT_SENSITIVITY;
                queueEvent(() -> renderer.getCameraController().orbit(dAz, dEl));
                return true;
            }
        });

        scaleDetector = new ScaleGestureDetector(context, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
            @Override
            public boolean onScale(ScaleGestureDetector detector) {
                float factor = detector.getScaleFactor();
                queueEvent(() -> renderer.getCameraController().zoom(factor));
                return true;
            }
        });
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        scaleDetector.onTouchEvent(event);
        gestureDetector.onTouchEvent(event);
        return true;
    }

    public PhysicsEngine getPhysicsEngine() {
        return physicsEngine;
    }

    public ArenaRenderer getRenderer() {
        return renderer;
    }
}
