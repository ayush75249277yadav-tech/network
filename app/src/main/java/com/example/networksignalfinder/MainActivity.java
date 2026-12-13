
package com.example.networksignalfinder;

import android.Manifest;
import android.app.Activity;
import android.os.Bundle;
import android.content.pm.PackageManager;
import android.telephony.PhoneStateListener;
import android.telephony.SignalStrength;
import android.telephony.TelephonyManager;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.graphics.Color;
import android.view.Gravity;

public class MainActivity extends Activity {

    TextView signalText, statusText, networkText;
    TelephonyManager telephonyManager;

    PhoneStateListener listener = new PhoneStateListener() {
        @Override
        public void onSignalStrengthsChanged(SignalStrength signal) {
            super.onSignalStrengthsChanged(signal);

            int dbm = -1;

            if (android.os.Build.VERSION.SDK_INT >= 29) {
                for (android.telephony.CellSignalStrength cell :
                        signal.getCellSignalStrengths()) {
                    int value = cell.getDbm();
                    if (value < 0 && (dbm == -1 || value > dbm)) {
                        dbm = value;
                    }
                }
            } else {
                int asu = signal.getGsmSignalStrength();
                if (asu >= 0 && asu <= 31) {
                    dbm = -113 + (2 * asu);
                }
            }

            if (dbm < 0) {
                signalText.setText(dbm + " dBm");
                if (dbm >= -70) {
                    statusText.setText("Excellent Signal");
                } else if (dbm >= -85) {
                    statusText.setText("Good Signal");
                } else if (dbm >= -100) {
                    statusText.setText("Weak Signal");
                } else {
                    statusText.setText("Very Weak Signal");
                }
            } else {
                signalText.setText("Signal unavailable");
                statusText.setText("Check network or permissions");
            }

            showNetworkType();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(25, 25, 25, 25);
        layout.setBackgroundColor(Color.WHITE);

        TextView title = new TextView(this);
        title.setText("Network Signal Finder");
        title.setTextSize(25);
        title.setTextColor(Color.BLACK);

        signalText = new TextView(this);
        signalText.setText("Waiting for signal...");
        signalText.setTextSize(34);
        signalText.setTextColor(Color.BLUE);

        statusText = new TextView(this);
        statusText.setText("Checking signal...");
        statusText.setTextSize(20);
        statusText.setTextColor(Color.DKGRAY);

        networkText = new TextView(this);
        networkText.setText("Network: Checking...");
        networkText.setTextSize(18);
        networkText.setTextColor(Color.BLACK);

        layout.addView(title);
        layout.addView(signalText);
        layout.addView(statusText);
        layout.addView(networkText);
        TextView devText = new TextView(this);
devText.setText("Developed by Ayush Yadav Nagra");
devText.setTextSize(16);
devText.setTextColor(Color.DKGRAY);
devText.setPadding(0, 40, 0, 0);
layout.addView(devText);
        

        setContentView(layout);

        telephonyManager =
                (TelephonyManager) getSystemService(TELEPHONY_SERVICE);

        checkPermission();
    }

    private void checkPermission() {
        if (checkSelfPermission(Manifest.permission.READ_PHONE_STATE)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                    new String[]{Manifest.permission.READ_PHONE_STATE}, 100);
        } else {
            startSignalMonitor();
        }
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);

        if (requestCode == 100 && results.length > 0
                && results[0] == PackageManager.PERMISSION_GRANTED) {
            startSignalMonitor();
        } else {
            statusText.setText("Phone permission required");
        }
    }

    private void startSignalMonitor() {
        if (telephonyManager != null) {
            telephonyManager.listen(listener,
                    PhoneStateListener.LISTEN_SIGNAL_STRENGTHS);
        }
    }

    private void showNetworkType() {
        try {
            int type = telephonyManager.getDataNetworkType();
            String name;

            switch (type) {
                case TelephonyManager.NETWORK_TYPE_LTE:
                    name = "4G LTE";
                    break;
                case TelephonyManager.NETWORK_TYPE_NR:
                    name = "5G";
                    break;
                case TelephonyManager.NETWORK_TYPE_HSPA:
                case TelephonyManager.NETWORK_TYPE_HSPAP:
                    name = "3G";
                    break;
                case TelephonyManager.NETWORK_TYPE_EDGE:
                    name = "2G EDGE";
                    break;
                default:
                    name = "Network type: " + type;
            }

            networkText.setText("Network: " + name);
        } catch (SecurityException e) {
            networkText.setText("Network: Permission needed");
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (telephonyManager != null) {
            telephonyManager.listen(listener,
                    PhoneStateListener.LISTEN_NONE);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (telephonyManager != null &&
                checkSelfPermission(Manifest.permission.READ_PHONE_STATE)
                        == PackageManager.PERMISSION_GRANTED) {
            startSignalMonitor();
        }
    }
}
