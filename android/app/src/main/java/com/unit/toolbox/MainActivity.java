package com.unit.toolbox;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.Settings;
import android.text.method.ScrollingMovementMethod;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class MainActivity extends Activity {
    private static final Pattern ANSI = Pattern.compile("\u001B\\[[;\\d]*[A-Za-z]");

    private EditText workDir, args;
    private TextView log;
    private ScrollView scroll;
    private Button runBtn;
    private volatile Process proc;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        int p = (int) (12 * getResources().getDisplayMetrics().density);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(p, p * 2, p, p);

        TextView t1 = new TextView(this);
        t1.setText("Working folder");
        workDir = new EditText(this);
        workDir.setSingleLine(true);
        workDir.setText(new File(Environment.getExternalStorageDirectory(), "UNIT").getAbsolutePath());

        TextView t2 = new TextView(this);
        t2.setText("Arguments (after \"unit\")");
        args = new EditText(this);
        args.setHint("--help   |   unpack game.BIN   |   exp mdl file.bin");
        args.setText("--help");

        LinearLayout row = new LinearLayout(this);
        runBtn = new Button(this);
        runBtn.setText("Run");
        Button stop = new Button(this);
        stop.setText("Stop");
        Button clear = new Button(this);
        clear.setText("Clear");
        row.addView(runBtn);
        row.addView(stop);
        row.addView(clear);

        log = new TextView(this);
        log.setTypeface(Typeface.MONOSPACE);
        log.setTextSize(11);
        log.setTextIsSelectable(true);
        scroll = new ScrollView(this);
        scroll.addView(log);

        root.addView(t1);
        root.addView(workDir);
        root.addView(t2);
        root.addView(args);
        root.addView(row);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1f));
        setContentView(root);

        runBtn.setOnClickListener(v -> run());
        stop.setOnClickListener(v -> { if (proc != null) proc.destroy(); });
        clear.setOnClickListener(v -> log.setText(""));

        requestStorage();
    }

    private void requestStorage() {
        if (Build.VERSION.SDK_INT >= 30) {
            if (!Environment.isExternalStorageManager()) {
                Intent i = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                        Uri.parse("package:" + getPackageName()));
                startActivity(i);
            }
        } else if (checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE}, 1);
        }
    }

    private void append(String s) {
        runOnUiThread(() -> {
            log.append(s);
            scroll.post(() -> scroll.fullScroll(View.FOCUS_DOWN));
        });
    }

    /** Splits a command line, honouring "double" and 'single' quotes. */
    private static List<String> tokenize(String s) {
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        char q = 0;
        boolean has = false;
        for (char c : s.toCharArray()) {
            if (q != 0) {
                if (c == q) q = 0; else cur.append(c);
            } else if (c == '"' || c == '\'') {
                q = c; has = true;
            } else if (Character.isWhitespace(c)) {
                if (cur.length() > 0 || has) { out.add(cur.toString()); cur.setLength(0); has = false; }
            } else cur.append(c);
        }
        if (cur.length() > 0 || has) out.add(cur.toString());
        return out;
    }

    private void run() {
        File bin = new File(getApplicationInfo().nativeLibraryDir, "libunit.so");
        if (!bin.exists()) { append("libunit.so not found: " + bin + "\n"); return; }

        File dir = new File(workDir.getText().toString().trim());
        if (!dir.exists() && !dir.mkdirs()) {
            append("Cannot create folder: " + dir + "\n(grant 'All files access' first)\n");
            requestStorage();
            return;
        }

        List<String> cmd = new ArrayList<>();
        cmd.add(bin.getAbsolutePath());
        cmd.addAll(tokenize(args.getText().toString()));

        runBtn.setEnabled(false);
        append("\n$ unit " + args.getText() + "\n");

        new Thread(() -> {
            try {
                ProcessBuilder pb = new ProcessBuilder(cmd);
                pb.directory(dir);
                pb.redirectErrorStream(true);
                pb.environment().put("HOME", getFilesDir().getAbsolutePath());
                pb.environment().put("XDG_CONFIG_HOME", getFilesDir().getAbsolutePath());
                proc = pb.start();
                try (BufferedReader r = new BufferedReader(new InputStreamReader(proc.getInputStream()))) {
                    String line;
                    while ((line = r.readLine()) != null) {
                        append(ANSI.matcher(line).replaceAll("") + "\n");
                    }
                }
                append("[exit " + proc.waitFor() + "]\n");
            } catch (Exception e) {
                append("Error: " + e + "\n");
            } finally {
                proc = null;
                runOnUiThread(() -> runBtn.setEnabled(true));
            }
        }).start();
    }
}
