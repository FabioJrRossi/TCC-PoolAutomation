package com.fabiojrrossi.clientsockettcc;

import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
// REMOVIDO: import android.widget.ToggleButton;
// ADICIONADO:
import com.google.android.material.button.MaterialButton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.fabiojrrossi.clientsockettcc.data.remote.WebSocketClient;
import com.fabiojrrossi.clientsockettcc.data.user.UserControlStatus;
import com.google.android.material.switchmaterial.SwitchMaterial;

import java.util.Locale;

public class FragHome extends Fragment {

    private SwitchMaterial swtAutoHeat;

    private TextView txtResponse;
    private TextView sensorOneEdt;
    private TextView sensorTwoEdt;
    private MaterialButton fallBtn;
    private MaterialButton filterBtn;
    private MaterialButton hydroBtn;
    private MaterialButton hotBtn;
    private Handler uiUpdateHandler = new Handler();
    private Runnable uiUpdateRunnable;
    private final int UI_UPDATE_DELAY = 1000;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fraghome_layout, container, false);

        fallBtn = view.findViewById(R.id.btnFall);
        filterBtn = view.findViewById(R.id.btnFilter);
        hydroBtn = view.findViewById(R.id.btnHydro);
        hotBtn = view.findViewById(R.id.btnHot);
        txtResponse = view.findViewById(R.id.txtResponse);
        sensorOneEdt = view.findViewById(R.id.tvSensorOne);
        sensorTwoEdt = view.findViewById(R.id.tvSensorTwo);
        swtAutoHeat = view.findViewById(R.id.swtAutoHeat);

        swtAutoHeat.setOnClickListener(v -> {
            stopUpdatingHomeUI();

            boolean newState = !UserControlStatus.getAutoHeat();
            UserControlStatus.setAutoHeat(newState);
            swtAutoHeat.setChecked(newState);

            String jsonCommand = "{\"autoHeat\":" + newState + "}";

            if ((WebSocketClient.getConnectionCloud() == 1) && (WebSocketClient.getBtnStatusCloud() == 1)) {
                WebSocketClient.socketCloudClient.sendCloudMessage(jsonCommand);
            }
            if (WebSocketClient.getBtnStatusLocal() == 1) {
                WebSocketClient.socketLocalClient.sendLocalMessage(jsonCommand);
            }

            releaseButtonHome();
        });

        fallBtn.setOnClickListener(v -> {
            stopUpdatingHomeUI();
            blockButtonHome();

            boolean newState = !UserControlStatus.getRelayFall();
            UserControlStatus.setRelayFall(newState);
            fallBtn.setChecked(newState);

            String jsonCommand = "{\"relayFall\":" + newState + "}";
            sendToServers(jsonCommand);

            txtResponse.setText(newState ? "Cascata ligada!" : "Cascata desligada!");

            releaseButtonHome();
        });

        filterBtn.setOnClickListener(v -> {
            stopUpdatingHomeUI();
            blockButtonHome();

            boolean newState = !UserControlStatus.getRelayFilter();
            UserControlStatus.setRelayFilter(newState);
            filterBtn.setChecked(newState);

            String jsonCommand = "{\"relayFilter\":" + newState + "}";
            sendToServers(jsonCommand);

            txtResponse.setText(newState ? "Filtro ligado!" : "Filtro desligado!");

            releaseButtonHome();
        });

        hydroBtn.setOnClickListener(v -> {
            stopUpdatingHomeUI();
            blockButtonHome();

            boolean newState = !UserControlStatus.getRelayHydro();
            UserControlStatus.setRelayHydro(newState);
            hydroBtn.setChecked(newState);

            String jsonCommand = "{\"relayHydro\":" + newState + "}";
            sendToServers(jsonCommand);

            txtResponse.setText(newState ? "Hidro ligada!" : "Hidro desligada!");

            releaseButtonHome();
        });

        hotBtn.setOnClickListener(v -> {
            if (UserControlStatus.getAutoHeat()) {
                hotBtn.setChecked(UserControlStatus.getRelayHot());
                txtResponse.setTextColor(Color.RED);
                txtResponse.setText("Desligue o Auto Aquecimento primeiro!");

                new Handler().postDelayed(() -> updateUiHome(), 2000);
                return;
            }

            stopUpdatingHomeUI();
            blockButtonHome();

            boolean newState = !UserControlStatus.getRelayHot();
            UserControlStatus.setRelayHot(newState);
            hotBtn.setChecked(newState);

            String jsonCommand = "{\"relayHot\":" + newState + "}";
            sendToServers(jsonCommand);

            txtResponse.setText(newState ? "Aquecimento ligado!" : "Aquecimento desligado!");

            releaseButtonHome();
        });

        return view;
    }

    private void sendToServers(String jsonCommand) {
        if ((WebSocketClient.getConnectionCloud() == 1) && (WebSocketClient.getBtnStatusCloud() == 1)) {
            WebSocketClient.socketCloudClient.sendCloudMessage(jsonCommand);
        }
        if (WebSocketClient.getBtnStatusLocal() == 1) {
            WebSocketClient.socketLocalClient.sendLocalMessage(jsonCommand);
        }
    }

    public void releaseButtonHome() {
        new CountDownTimer(1000, 500) {
            public void onTick(long millisUntilFinished) { }

            public void onFinish() {
                fallBtn.setEnabled(true);
                filterBtn.setEnabled(true);
                hydroBtn.setEnabled(true);
                hotBtn.setEnabled(true);
                txtResponse.setText(WebSocketClient.userMessage());
                startUpdatingHomeUI();
            }
        }.start();
    }

    public void blockButtonHome() {
        fallBtn.setEnabled(false);
        filterBtn.setEnabled(false);
        hydroBtn.setEnabled(false);
        hotBtn.setEnabled(false);
    }

    public void updateUiHome() {
        updateTeperature();
        updateResponse();

        fallBtn.setChecked(UserControlStatus.getRelayFall());
        filterBtn.setChecked(UserControlStatus.getRelayFilter());
        hydroBtn.setChecked(UserControlStatus.getRelayHydro());

        boolean isPumpOn = UserControlStatus.getRelayHot();
        hotBtn.setChecked(isPumpOn);

        boolean isAuto = UserControlStatus.getAutoHeat();
        swtAutoHeat.setChecked(isAuto);

        if (isAuto) {
            hotBtn.setText("Auto (" + (isPumpOn ? "ON" : "OFF") + ")");
            hotBtn.setAlpha(0.6f);
        } else {
            hotBtn.setText("Aquecimento");
            hotBtn.setAlpha(1.0f);
        }
    }

    private void updateResponse() {
        if ((WebSocketClient.getConnectionCloud() == 1) || (WebSocketClient.getConnectionLocal() == 1)) {
            txtResponse.setTextColor(Color.GREEN);
            txtResponse.setText(WebSocketClient.userMessage());
        } else {
            txtResponse.setTextColor(Color.RED);
            txtResponse.setText("Not Connected");
        }
    }

    private void updateTeperature() {
        Double senOne = UserControlStatus.getSensorOne();
        Double senTwo = UserControlStatus.getSensorTwo();

        if (senOne > 30) sensorOneEdt.setTextColor(Color.RED);
        else if (senOne < 20) sensorOneEdt.setTextColor(Color.BLUE);
        else sensorOneEdt.setTextColor(Color.BLACK);

        if (senTwo > 30) sensorTwoEdt.setTextColor(Color.RED);
        else if (senTwo < 20) sensorTwoEdt.setTextColor(Color.BLUE);
        else sensorTwoEdt.setTextColor(Color.BLACK);

        if (senOne != null) {
            sensorOneEdt.setText(String.format(Locale.getDefault(), "%.0f ºC", senOne));
        } else {
            sensorOneEdt.setText("-- ºC");
        }

        if (senTwo != null) {
            sensorTwoEdt.setText(String.format(Locale.getDefault(), "%.0f ºC", senTwo));
        } else {
            sensorTwoEdt.setText("-- ºC");
        }
    }

    private void startUpdatingHomeUI() {
        stopUpdatingHomeUI();
        uiUpdateRunnable = new Runnable() {
            @Override
            public void run() {
                updateUiHome();
                uiUpdateHandler.postDelayed(this, UI_UPDATE_DELAY);
            }
        };
        uiUpdateHandler.post(uiUpdateRunnable);
    }

    private void stopUpdatingHomeUI() {
        if (uiUpdateHandler != null && uiUpdateRunnable != null) {
            uiUpdateHandler.removeCallbacks(uiUpdateRunnable);
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        stopUpdatingHomeUI();
        Log.i("FragmentHome", "onPause");
    }

    @Override
    public void onResume() {
        super.onResume();
        startUpdatingHomeUI();
        Log.i("FragmentHome", "onResume");
    }

    @Override
    public void onAttach(@NonNull Context context) { super.onAttach(context); }
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) { super.onViewCreated(view, savedInstanceState); }
    @Override
    public void onStop() { super.onStop(); }
    public void onStart() { super.onStart(); }
}