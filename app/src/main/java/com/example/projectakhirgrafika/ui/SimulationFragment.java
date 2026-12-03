package com.example.projectakhirgrafika.ui;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.projectakhirgrafika.R;
import com.example.projectakhirgrafika.databinding.FragmentSimulationBinding;
import com.example.projectakhirgrafika.engine.PhysicsEngine;
import com.example.projectakhirgrafika.engine.SimulationListener;
import com.example.projectakhirgrafika.feedback.FeedbackManager;
import com.example.projectakhirgrafika.graphics.ArenaRenderer;
import com.example.projectakhirgrafika.model.ObjectType;

/**
 * Layar simulasi 3D dengan panel HUD skor, status selesai, kontrol simulasi, dan feedback.
 */
public class SimulationFragment extends Fragment {
    private FragmentSimulationBinding binding;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private FeedbackManager feedbackManager;
    private boolean isPaused;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentSimulationBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        feedbackManager = new FeedbackManager(requireContext());

        PhysicsEngine engine = binding.glArenaView.getPhysicsEngine();
        ArenaRenderer renderer = binding.glArenaView.getRenderer();

        updateScoreTexts(engine.getState().scoreA, engine.getState().scoreB);
        binding.tvStatusSelesai.setVisibility(engine.getState().finished ? View.VISIBLE : View.GONE);

        engine.setListener(new SimulationListener() {
            @Override
            public void onScoreChanged(int scoreA, int scoreB) {
                mainHandler.post(() -> {
                    if (binding != null && isAdded()) {
                        updateScoreTexts(scoreA, scoreB);
                    }
                });
            }

            @Override
            public void onFinished() {
                mainHandler.post(() -> {
                    if (binding != null && isAdded()) {
                        binding.tvStatusSelesai.setVisibility(View.VISIBLE);
                    }
                });
            }

            @Override
            public void onBounce(float x, float y, float z, float r, float g, float b) {
                renderer.spawnBounceParticles(x, y, z, r, g, b);
                mainHandler.post(() -> {
                    if (feedbackManager != null && isAdded()) {
                        feedbackManager.playBounce();
                    }
                });
            }

            @Override
            public void onPairEliminated(ObjectType type, float x, float y, float z, float r, float g, float b) {
                renderer.spawnEliminateParticles(x, y, z, r, g, b);
                mainHandler.post(() -> {
                    if (feedbackManager != null && isAdded()) {
                        feedbackManager.playPairEliminated();
                    }
                });
            }
        });

        binding.btnPlayPause.setOnClickListener(v -> {
            isPaused = !isPaused;
            binding.btnPlayPause.setText(isPaused ? R.string.label_play : R.string.label_pause);
            final boolean pausedTarget = isPaused;
            binding.glArenaView.queueEvent(() -> engine.setPaused(pausedTarget));
        });

        binding.btnReset.setOnClickListener(v -> {
            isPaused = false;
            binding.btnPlayPause.setText(R.string.label_pause);
            binding.tvStatusSelesai.setVisibility(View.GONE);
            binding.glArenaView.queueEvent(() -> {
                engine.reset();
                renderer.resetVisualEffects();
            });
        });

        binding.btnResetCamera.setOnClickListener(v ->
                binding.glArenaView.queueEvent(() -> renderer.getCameraController().reset())
        );

        binding.sliderSpeed.addOnChangeListener((slider, value, fromUser) ->
                binding.glArenaView.queueEvent(() -> engine.setSpeedMultiplier(value))
        );
    }

    private void updateScoreTexts(int scoreA, int scoreB) {
        binding.tvScoreA.setText(getString(R.string.score_a_format, scoreA));
        binding.tvScoreB.setText(getString(R.string.score_b_format, scoreB));
    }

    @Override
    public void onResume() {
        super.onResume();
        if (binding != null) {
            binding.glArenaView.onResume();
        }
    }

    @Override
    public void onPause() {
        if (binding != null) {
            binding.glArenaView.onPause();
        }
        super.onPause();
    }

    @Override
    public void onDestroyView() {
        if (binding != null) {
            binding.glArenaView.getPhysicsEngine().setListener(null);
        }
        mainHandler.removeCallbacksAndMessages(null);
        if (feedbackManager != null) {
            feedbackManager.release();
            feedbackManager = null;
        }
        binding = null;
        super.onDestroyView();
    }
}
