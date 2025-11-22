package com.fabiojrrossi.clientsockettcc;

import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.method.ScrollingMovementMethod;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.TextView;

import android.os.Handler; // <-- LOG SENSOR

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.fabiojrrossi.clientsockettcc.data.remote.WebSocketClient;
import com.fabiojrrossi.clientsockettcc.data.user.UserControlStatus;

import java.util.Locale; // <-- LOG SENSOR

public class FragConfig extends Fragment {

    private Switch swtCloud;
    private Switch swtLocal;
    private EditText edtConnectionMsg;
    private TextView txtLogTemp;
    private Context context;
    private Handler sensorLogHandler = new Handler();
    private Runnable sensorLogRunnable;
    private final int SENSOR_LOG_UPDATE_DELAY = 1000;


    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragconfig_layout, container, false);

        edtConnectionMsg = view.findViewById(R.id.edtConnectionMsg);
        txtLogTemp = view.findViewById(R.id.txtLogTemp);
        txtLogTemp.setMovementMethod(new ScrollingMovementMethod());

        swtCloud = view.findViewById(R.id.swtCloud);
        swtCloud.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    if (WebSocketClient.getConnectionCloud() == 0){
                        Log.d("FragConfig", "Iniciando tentativa de conexão com a nuvem...");
                        WebSocketClient.socketCloudClient.connectionNodeServer();
                    }
                    WebSocketClient.setBtnStatusCloud(1);
                    updateUiConfig();
                    swtLocal.setChecked(false);
                } else {
                    Log.d("FragConfig", "Fechando conexão com a nuvem...");
                    WebSocketClient.socketCloudClient.closeCloudConnection();
                    updateUiConfig();
                    WebSocketClient.setBtnStatusCloud(0);
                }
            }
        });

        swtLocal = (Switch) view.findViewById(R.id.swtLocal);
        swtLocal.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    Log.d("FragConfig", "Iniciando conexão local persistente...");
                    WebSocketClient.socketLocalClient.connectionLocalServer();
                    WebSocketClient.setBtnStatusLocal(1);
                    updateUiConfig();
                    swtCloud.setChecked(false);
                } else {
                    Log.d("FragConfig", "Fechando conexão local...");
                    WebSocketClient.socketLocalClient.closeLocalConnection();
                    WebSocketClient.setBtnStatusLocal(0);
                    updateUiConfig();
                }
            }
        });
        return view;
    }

    private void updateUiConfig() {
        new CountDownTimer(1000, 500) {
            public void onTick(long millisUntilFinished) {
                if ((WebSocketClient.getConnectionCloud() == 0) && (WebSocketClient.getConnectionLocal() == 0))
                    edtConnectionMsg.setText("Conectando...");
                else
                    edtConnectionMsg.setText("Desconectando...");
            }

            public void onFinish() {
                if ((WebSocketClient.getConnectionCloud() == 1) || (WebSocketClient.getConnectionLocal() == 1)) {
                    edtConnectionMsg.setTextColor(Color.GREEN);
                    edtConnectionMsg.setText(WebSocketClient.userMessage());
                } else {
                    edtConnectionMsg.setTextColor(Color.RED);
                    if(WebSocketClient.getBtnStatusCloud() == 0 && WebSocketClient.getBtnStatusLocal() == 0) {
                        edtConnectionMsg.setText("Not Connected");
                    } else {
                        edtConnectionMsg.setText("Connection Failed");
                    }
                }
            }
        }.start();
    }

    @Override
    public void onPause() {
        super.onPause();
        Log.i("FragmentConfig", "onPause");
        stopUpdatingSensorLog();
    }

    @Override
    public void onResume() {
        super.onResume();
        updateUiConfig();
        startUpdatingSensorLog();
        Log.i("FragmentConfig", "onResume");
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        this.context = context;

        Log.i("FragmentConfig", "onAttach");
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Log.i("FragmentConfig", "onViewCreated");
    }

    @Override
    public void onStop() {
        Log.i("FragmentConfig", "onStop");
        super.onStop();
    }

    public void onStart() {
        Log.i("FragmentConfig", "onStart");
        super.onStart();
    }

    private void refreshSensorLogView() {
        txtLogTemp.setText("");

        Double[] s1_history = UserControlStatus.getLogTempOneHistory();
        Double[] s2_history = UserControlStatus.getLogTempTwoHistory();

        for (int j = 0; j < s1_history.length; j++) {
            Double s1_val = s1_history[j];
            Double s2_val = s2_history[j];

            String s1_str = String.format(Locale.getDefault(), "%.0f ºC", (s1_val != null) ? s1_val : 0.0);
            String s2_str = String.format(Locale.getDefault(), "%.0f ºC", (s2_val != null) ? s2_val : 0.0);

            String aux = "Sensor One: " + s1_str + "   Sensor Two: " + s2_str;

            if (!s1_str.equals("0.00") || !s2_str.equals("0.00")) {
                txtLogTemp.append(aux);
                txtLogTemp.append("\n");
            }
        }
    }

    private void startUpdatingSensorLog() {
        sensorLogRunnable = new Runnable() {
            @Override
            public void run() {
                refreshSensorLogView();
                sensorLogHandler.postDelayed(this, SENSOR_LOG_UPDATE_DELAY);
            }
        };
        sensorLogHandler.post(sensorLogRunnable);
    }

    private void stopUpdatingSensorLog() {
        if (sensorLogHandler != null && sensorLogRunnable != null) {
            sensorLogHandler.removeCallbacks(sensorLogRunnable);
        }
    }


}
