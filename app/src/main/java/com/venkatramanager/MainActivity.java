package com.venkatramanager;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.Settings;
import android.view.Gravity;
import android.view.MotionEvent;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.MediaController;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class MainActivity extends Activity {

    String[][] tools = {
        {"Copy","Cut","Paste","Delete","Rename",
         "New Folder","New File","Select All","Share","Properties"},
        {"Search","Sort Name","Sort Date","Sort Size","Hidden Files",
         "List View","Grid View","Refresh","Recent","Bookmark"},
        {"Zip","Extract","Send Bluetooth","Send WhatsApp","Open With",
         "Print","Shortcut","Move To","Copy To","Send To"},
        {"Photos","Videos","Music","PDF","Documents",
         "Downloads","Camera","Screenshots","APK","All Files"},
        {"Internal Storage","SD Card","Pen Drive","FTP","Network",
         "This PC","Storage Size","Clean Junk","Big Files","Duplicate","Send Hotspot","Receive WiFi"},
        {"Recycle Bin","Restore","Empty Bin","History","Favorites",
         "Pinned","Back","Forward","Up Folder","Home"},
        {"File Size","File Date","File Type","Folder Size","Count Files",
         "Checksum","Permission","Owner","Path Copy","Details"},
        {"Text Editor","Code Editor","Photo Editor","Video Cut","Voice",
         "Audio Cut","PDF Tool","QR Code","Scanner","Notes"},
        {"Play Video","Play Music","Pause","Next","Previous",
         "Volume","Brightness","Rotate","Full Screen","Subtitles"},
        {"Settings","Theme","Language","About","Help",
         "Update","Backup","Restore App","Exit","Version"}
    };
    String[] title = {
        "File","Search","Zip / Send","Media","Storage",
        "Recycle / Recent","Properties","Editor","Player","Settings"
    };

    File cur;
    boolean inFolder = false, inViewer = false;
    MediaPlayer player;
    VideoView castView;
    File castFile;
    boolean castServerOn = false;
    boolean castReceiverOn = false;
    String tvIp;
    TextView cursorView;
    float curX, curY;
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        askPermission();
        startCastTcp();
                String sp = getIntent()
            .getStringExtra("shortcutPath");
        if (sp != null && new File(sp).exists()) {
            File sf = new File(sp);
            if (sf.isDirectory()) {
                                open(sf);
            } else openFile(sf);
                } else if (getIntent().getData() != null) {
            showHome();
            try {
                java.io.InputStream in =
                    getContentResolver().openInputStream(
                        getIntent().getData());
                File tmp = new File(getCacheDir(),
                    "archive.zip");
                java.io.FileOutputStream out =
                    new java.io.FileOutputStream(tmp);
                byte[] buf = new byte[8192];
                int len;
                while ((len = in.read(buf)) > 0)
                    out.write(buf, 0, len);
                in.close(); out.close();
                archiveViewer(tmp);
            } catch (Exception e) {
                toast("Zip open ஆகல");
            }
        } else showHome();
    }

    void askPermission() {
        if (Build.VERSION.SDK_INT >= 30 &&
            !Environment.isExternalStorageManager()) {
            try {
                startActivity(new Intent(
                    Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                    Uri.parse("package:" + getPackageName())));
            } catch (Exception e) { }
        }
                
    }

    void showHome() {
        inFolder = false; inViewer = false;
        FrameLayout root = new FrameLayout(this);
        ImageView img = new ImageView(this);
        img.setImageResource(R.drawable.home);
        img.setScaleType(ImageView.ScaleType.FIT_XY);
        root.addView(img, new FrameLayout.LayoutParams(-1, -1));

        int W = getResources().getDisplayMetrics().widthPixels;
        int H = getResources().getDisplayMetrics().heightPixels;
        SharedPreferences sp = getSharedPreferences("pos", 0);

        for (int zone = 0; zone < 10; zone++) {
            final int z = zone;
                        if (z == 0 || z == 1 || z == 2 ||
                z == 5 || z == 6 || z == 9) continue;
            ImageButton btn = new ImageButton(this);
            btn.setImageBitmap(heartBitmap());
            btn.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            btn.setBackgroundColor(0x00000000);
            int defX = (zone % 2 == 0) ? W/5 : W*3/4;
            int defY = H/10 + (zone/2) * H/5;
            FrameLayout.LayoutParams lp =
                new FrameLayout.LayoutParams(150, 150);
            lp.leftMargin = sp.getInt("x"+z, defX);
            lp.topMargin = sp.getInt("y"+z, defY);
            btn.setLayoutParams(lp);
            btn.setOnTouchListener(new android.view.View
                    .OnTouchListener() {
                float dx, dy, sx, sy;
                boolean moved;
                public boolean onTouch(android.view.View v,
                                       MotionEvent e) {
                    FrameLayout.LayoutParams p =
                        (FrameLayout.LayoutParams)
                        v.getLayoutParams();
                    if (e.getAction() == MotionEvent.ACTION_DOWN) {
                        dx = e.getRawX() - p.leftMargin;
                        dy = e.getRawY() - p.topMargin;
                        sx = e.getRawX(); sy = e.getRawY();
                        moved = false;
                    } else if (e.getAction() ==
                               MotionEvent.ACTION_MOVE) {
                        if (Math.abs(e.getRawX()-sx) > 25 ||
                            Math.abs(e.getRawY()-sy) > 25)
                            moved = true;
                        if (moved) {
                            p.leftMargin = (int)(e.getRawX()-dx);
                            p.topMargin = (int)(e.getRawY()-dy);
                            v.setLayoutParams(p);
                        }
                    } else if (e.getAction() ==
                               MotionEvent.ACTION_UP) {
                        if (moved) {
                            sp.edit()
                              .putInt("x"+z, p.leftMargin)
                              .putInt("y"+z, p.topMargin)
                              .apply(); showHome();
                        } else showTools(z);
                    }
                    return true;
                }
            });
            root.addView(btn);
                        btn.setTag(z);
            btn.setFocusable(true);
            btn.setOnClickListener(v ->
                showTools((Integer) v.getTag()));
            btn.setOnFocusChangeListener((v, has) -> {
                v.setScaleX(has ? 1.3f : 1f);
                v.setScaleY(has ? 1.3f : 1f);
            });
            if (z == 4)
                btn.post(() -> btn.requestFocus());
           TextView lab = new TextView(this);
lab.setText(title[z]);
lab.setTextColor(0xFFFFFFFF);
lab.setTextSize(14);
lab.setGravity(Gravity.CENTER);
lab.setShadowLayer(5, 2, 2, 0xFF000000);
FrameLayout.LayoutParams llp =
    new FrameLayout.LayoutParams(220, 60);
llp.leftMargin = lp.leftMargin - 35;
llp.topMargin = lp.topMargin + 145;
root.addView(lab, llp);    
        }
        
        Button back = new Button(this);
        back.setText("⬅");
        back.setTextSize(18);
        back.setBackgroundColor(0x00000000);
        back.setTextColor(0xFFFFFFFF);
        back.setOnClickListener(v -> finish());
        FrameLayout.LayoutParams lp =
            new FrameLayout.LayoutParams(130, 130);
        lp.gravity = Gravity.TOP | Gravity.START;
        lp.setMargins(20, 20, 0, 0);
        root.addView(back, lp);
        setContentView(root);
    }

    void showTools(int zone) {
                java.util.List<String> nm =
            new java.util.ArrayList<>();
        java.util.List<Integer> idx =
            new java.util.ArrayList<>();
        for (int k = 0; k < tools[zone].length; k++) {
                boolean ok =
                zone == 3 ||
                (zone == 4 && k != 3 && k != 4 && k != 5) ||
                (zone == 7 && k != 3 && k != 5) ||
                (zone == 5 && k == 9) ||
                (zone == 9 && (k == 8 || k == 9)) ||
                (zone == 8 && k == 0);
            if (!ok) continue;    
            nm.add(tools[zone][k]);
            idx.add(k);
        }
        String[] names =
            nm.toArray(new String[0]);
               android.app.AlertDialog dlg =
            new AlertDialog.Builder(this)
            .setTitle(title[zone])
            .setItems(names, (d, i) ->
                tool(zone, idx.get(i)))
            .create();
                        
        dlg.show();
        dlg.getWindow().setBackgroundDrawable(
            new android.graphics.drawable
            .ColorDrawable(0x00000000));
        dlg.getWindow().setDimAmount(0f);
    }

    void tool(int zone, int i) {
        File sd = Environment.getExternalStorageDirectory();
        if (zone == 3) {
            String[] p = {"DCIM","Movies","Music","Documents",
                "Documents","Download","DCIM/Camera",
                "Pictures/Screenshots","Download",""};
            open(new File(sd, p[i]));
        }
        else if (zone == 4) storage(i);
        else if (zone == 7) editorTool(i);
        else if (zone == 5 && i == 9) showHome();
        else if (zone == 9 && i == 8) finish();
        else if (zone == 9 && i == 9) toast("VenkatraManager 1.0");
        else if (zone == 8 && i == 0) allVideos();
        else toast(tools[zone][i] + " - அடுத்து வரும்");
    }
    void allVideos() {
    toast("🎬 Video தேடுறேன்...");
    new Thread(() -> {
        List<File> out = new ArrayList<>();
             findVideos(Environment.getExternalStorageDirectory(), out);
File[] ext = getExternalFilesDirs(null);
 if (ext != null) for (File e : ext) {
    if (e == null) continue;
    File r = e;
    while (r.getParentFile() != null &&
           !r.getParentFile().getName().equals("Android"))
        r = r.getParentFile();
    if (!r.getPath().contains("emulated"))
        findVideos(r, out);
}
        runOnUiThread(() -> {
            toast("🎬 " + out.size() + " video");
            showFiles("🎬 All Videos", out);
        });
    }).start();
}
void findVideos(File d, List<File> out) {
    File[] a = d.listFiles();
    if (a == null) return;
    for (File f : a) {
        if (f.isDirectory()) {
            if (!f.getName().startsWith("."))
                findVideos(f, out);
        } else {
            String n = f.getName().toLowerCase();
            if (n.endsWith(".mp4") || n.endsWith(".mkv") ||
                n.endsWith(".3gp") || n.endsWith(".avi") ||
                n.endsWith(".webm")) out.add(f);
        }
    }
}
        void storage(int i) {
        File sd = Environment.getExternalStorageDirectory();
        if (i == 10) { toast("File long press panni 9 Send Hotspot azhuthunga"); open(sd); return; }
        if (i == 11) { receiveWifi(); return; }
        try {
            if (i == 0) open(sd);
            else if (i == 1 || i == 2) {
                File[] s = new File("/storage").listFiles();
                List<File> ext = new ArrayList<>();
                if (s != null) for (File f : s)
                    if (f.isDirectory() &&
                        !f.getName().equals("emulated") &&
                        !f.getName().equals("self")) ext.add(f);
                if (ext.isEmpty())
                    toast(i == 1 ? "SD Card இல்ல" : "Pen Drive இல்ல");
                else if (ext.size() == 1) open(ext.get(0));
                else {
                    String[] n = new String[ext.size()];
                    for (int k = 0; k < ext.size(); k++)
                        n[k] = ext.get(k).getName();
                    new AlertDialog.Builder(this)
                        .setTitle("Select")
                        .setItems(n, (d, k) -> open(ext.get(k)))
                        .show();
                }
            }
            else if (i == 3 || i == 4 || i == 5) {
                String ip = "WiFi connect பண்ணுங்க";
                java.util.Enumeration<java.net.NetworkInterface>
                    en = java.net.NetworkInterface
                         .getNetworkInterfaces();
                while (en.hasMoreElements()) {
                    java.util.Enumeration<java.net.InetAddress>
                        ad = en.nextElement().getInetAddresses();
                    while (ad.hasMoreElements()) {
                        java.net.InetAddress a = ad.nextElement();
                        if (!a.isLoopbackAddress() &&
                            a instanceof java.net.Inet4Address)
                            ip = a.getHostAddress();
                    }
                }
                new AlertDialog.Builder(this)
                    .setTitle(tools[4][i])
                    .setMessage("Phone IP: " + ip +
                        "\n\nPC-ல இத type பண்ணுங்க:\nftp://" + ip +
                        ":2121\n\nFTP server அடுத்து வரும்")
                    .setPositiveButton("OK", null).show();
            }
            else if (i == 6) {
                long total = sd.getTotalSpace()/1024/1024;
                long free = sd.getFreeSpace()/1024/1024;
                new AlertDialog.Builder(this)
                    .setTitle("Storage Size")
                    .setMessage("Total: " + total + " MB\n" +
                        "Used: " + (total-free) + " MB\n" +
                        "Free: " + free + " MB")
                    .setPositiveButton("OK", null).show();
            }
            else if (i == 7) {
                toast("Clean பண்றேன்...");
                new Thread(() -> {
                    int[] c = {0};
                    clean(sd, 0, c);
                    runOnUiThread(() ->
                        toast("✅ " + c[0] + " junk file delete"));
                }).start();
            }
            else if (i == 8) {
                toast("Big Files தேடுறேன்...");
                new Thread(() -> {
                    List<File> big = new ArrayList<>();
                    scanBig(sd, 0, big);
                    Collections.sort(big, (a, b) ->
                        Long.compare(b.length(), a.length()));
                    runOnUiThread(() -> showFiles("Big Files", big));
                }).start();
            }
            else if (i == 9) {
                toast("Duplicate தேடுறேன்...");
                new Thread(() -> {
                    List<File> all = new ArrayList<>();
                    scanBig(sd, 0, all);
                    List<File> dup = new ArrayList<>();
                    for (int a = 0; a < all.size(); a++)
                        for (int b = a+1; b < all.size(); b++)
                            if (all.get(a).getName().equals(
                                    all.get(b).getName()) &&
                                all.get(a).length() ==
                                    all.get(b).length())
                                dup.add(all.get(b));
                    runOnUiThread(() ->
                        showFiles("Duplicate", dup));
                }).start();
            }
        } catch (Exception e) {
            toast("Error: " + e.getMessage());
        }
    }

    void clean(File d, int depth, int[] c) {
        if (depth > 3) return;
        File[] s = d.listFiles();
        if (s == null) return;
        for (File f : s) {
            String n = f.getName().toLowerCase();
            if (f.isDirectory()) clean(f, depth+1, c);
            else if (n.endsWith(".tmp") || n.endsWith(".log") ||
                     n.endsWith(".cache")) {
                if (f.delete()) c[0]++;
            }
        }
    }

    void scanBig(File d, int depth, List<File> out) {
        if (depth > 4 || out.size() > 2000) return;
        File[] s = d.listFiles();
        if (s == null) return;
        for (File f : s) {
            if (f.isDirectory()) scanBig(f, depth+1, out);
            else if (f.length() > 1024*1024) out.add(f);
        }
    }
void showFiles(String title, java.util.List<File> list) {
    android.widget.LinearLayout root =
        new android.widget.LinearLayout(this);
    root.setOrientation(1);
    root.setBackgroundColor(0xFF000000);
    android.widget.TextView t =
        new android.widget.TextView(this);
     t.setText(title + " (" + list.size() + ")");
    t.setTextColor(0xFFFFFFFF);
    t.setTextSize(20);
    t.setPadding(30, 30, 30, 30);
    root.addView(t);
    android.widget.ListView lv =
        new android.widget.ListView(this);
    lv.setAdapter(new android.widget.ArrayAdapter<File>(
        this, 0, list) {
        public android.view.View getView(int pos,
            android.view.View cv,
            android.view.ViewGroup p) {
            File f = list.get(pos);
            android.widget.LinearLayout row =
                new android.widget.LinearLayout(
                    MainActivity.this);
            row.setOrientation(0);
            row.setPadding(10, 10, 10, 10);
            android.widget.ImageView iv =
                new android.widget.ImageView(
                    MainActivity.this);
            iv.setLayoutParams(
                new android.widget.LinearLayout
                .LayoutParams(240, 160));
            iv.setScaleType(android.widget.ImageView
             .ScaleType.CENTER_CROP);
            iv.setImageBitmap(thumb(f));
            row.addView(iv);
            android.widget.TextView tv =
                new android.widget.TextView(
                    MainActivity.this);
            tv.setText(f.getName());
            tv.setTextColor(0xFFFFFFFF);
            tv.setPadding(20, 20, 20, 20);
            row.addView(tv);
            return row;
        }
    });
    lv.setOnItemClickListener((a, v, pos, id) ->
        openFile(list.get(pos)));
    lv.setOnItemLongClickListener((a, v, pos, id) -> {
        fileOptions(list.get(pos));
        return true;
    });
    root.addView(lv);
    setContentView(root);
}
        void editorTool(int i) {
        if (i == 0 || i == 1 || i == 9) textEditor(i);
        else if (i == 2) photoEditor();
        else if (i == 4) voiceRecord();
        else if (i == 6) pdfTool();
        else if (i == 7) qrTool();
        else if (i == 8) scannerTool();
        else toast("🛠️ இது அடுத்த bundle-ல வரும்");
    }

    void textEditor(int type) {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        EditText name = new EditText(this);
        name.setText(type == 9 ? "Note.txt" :
                     type == 1 ? "Code.java" : "New.txt");
        EditText body = new EditText(this);
        body.setGravity(android.view.Gravity.TOP);
        body.setHint("இங்க எழுதுங்க...");
        Button save = new Button(this);
        save.setText("💾 Save");
        save.setOnClickListener(v -> {
            try {
                File f = new File(cur != null ? cur :
                    android.os.Environment
                    .getExternalStorageDirectory(),
                    name.getText().toString());
                java.io.FileWriter w = new java.io.FileWriter(f);
                w.write(body.getText().toString());
                w.close();
                toast("✅ Save ஆச்சு: " + f.getName());
            } catch (Exception e) {
                toast("Save ஆகல: " + e.getMessage());
            }
        });
        root.addView(name);
        root.addView(body, new LinearLayout.LayoutParams(
            -1, 0, 1));
        root.addView(save);
        setContentView(root);
    }
     
            void textEditor(File f) {
        float[] fontSize = {8f};
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        LinearLayout topRow = new LinearLayout(this);
        EditText name = new EditText(this);
        name.setText(f.getName());
        name.setTextSize(13);
        name.setPadding(8, 4, 8, 4);
        name.setMinHeight(0);
        Button bMinus = new Button(this); bMinus.setText("A-");
        Button bPlus = new Button(this); bPlus.setText("A+");
        Button save = new Button(this); save.setText("💾");
        Button bMenu = new Button(this); bMenu.setText("⋮");
        bMenu.setTextSize(16);
        topRow.addView(name, new LinearLayout.LayoutParams(0, -2, 1));
        topRow.addView(bMinus);
        topRow.addView(bPlus);
        topRow.addView(save);
        topRow.addView(bMenu);
        LinearLayout tools = new LinearLayout(this);
        tools.setOrientation(LinearLayout.VERTICAL);
        tools.setVisibility(android.view.View.GONE);
        LinearLayout findRow = new LinearLayout(this);
        EditText find = new EditText(this);
        find.setHint("Find");
        find.setTextSize(12);
        find.setPadding(8, 4, 8, 4);
        find.setMinHeight(0);
        EditText repl = new EditText(this);
        repl.setHint("Replace");
        repl.setTextSize(12);
        repl.setPadding(8, 4, 8, 4);
        repl.setMinHeight(0);
        findRow.addView(find, new LinearLayout.LayoutParams(0, -2, 1));
        findRow.addView(repl, new LinearLayout.LayoutParams(0, -2, 1));
        LinearLayout btnRow = new LinearLayout(this);
        Button bFind = new Button(this); bFind.setText("f >");
        Button bPrev = new Button(this); bPrev.setText("<");
        Button bRep = new Button(this); bRep.setText("Replace");
        Button bAll = new Button(this); bAll.setText("Replace All");
        bFind.setTextSize(12); bPrev.setTextSize(12);
        bRep.setTextSize(12); bAll.setTextSize(12);
        btnRow.addView(bFind, new LinearLayout.LayoutParams(0, -2, 1));
        btnRow.addView(bPrev, new LinearLayout.LayoutParams(0, -2, 1));
        btnRow.addView(bRep, new LinearLayout.LayoutParams(0, -2, 1));
        btnRow.addView(bAll, new LinearLayout.LayoutParams(0, -2, 1));
        LinearLayout lineRow = new LinearLayout(this);
        EditText from = new EditText(this);
        from.setHint("From");
        from.setInputType(2);
        from.setTextSize(12);
        from.setPadding(8, 4, 8, 4);
        from.setMinHeight(0);
        EditText to = new EditText(this);
        to.setHint("To");
        to.setInputType(2);
        to.setTextSize(12);
        to.setPadding(8, 4, 8, 4);
        to.setMinHeight(0);
        Button bSel = new Button(this); bSel.setText("Select");
        Button bDel = new Button(this); bDel.setText("🗑 Delete");
        Button bLineRep = new Button(this); bLineRep.setText("Replace");
        bSel.setTextSize(12); bDel.setTextSize(12); bLineRep.setTextSize(12);
        lineRow.addView(from, new LinearLayout.LayoutParams(0, -2, 1));
        lineRow.addView(to, new LinearLayout.LayoutParams(0, -2, 1));
        lineRow.addView(bSel, new LinearLayout.LayoutParams(0, -2, 1));
        lineRow.addView(bLineRep, new LinearLayout.LayoutParams(0, -2, 1));
        tools.addView(findRow);
        tools.addView(btnRow);
        tools.addView(lineRow);
        bMenu.setOnClickListener(v ->
            tools.setVisibility(tools.getVisibility() == android.view.View.GONE
                ? android.view.View.VISIBLE : android.view.View.GONE));
        TextView nums = new TextView(this);
        nums.setTextSize(fontSize[0]);
        nums.setTypeface(android.graphics.Typeface.MONOSPACE);
        nums.setGravity(android.view.Gravity.TOP | android.view.Gravity.END);
        nums.setPadding(8, 8, 8, 8);
        nums.setIncludeFontPadding(false);
        nums.setLineSpacing(0, 1);
        nums.setTextColor(0xFF000000);
        nums.setBackgroundColor(0xFFE8C98A);
        EditText body = new EditText(this);
        body.setGravity(android.view.Gravity.TOP);
        body.setTextSize(fontSize[0]);
        body.setTypeface(android.graphics.Typeface.MONOSPACE);
        body.setHorizontallyScrolling(true);
        body.setPadding(8, 8, 8, 8);
        body.setIncludeFontPadding(false);
        body.setLineSpacing(0, 1);
        body.setTextColor(0xFF000000);
        body.setBackgroundColor(0xFFF6E3B4);
        try {
            byte[] b = new byte[(int) f.length()];
            java.io.FileInputStream in = new java.io.FileInputStream(f);
            in.read(b);
            in.close();
            body.setText(new String(b));
        } catch (Exception e) {
            toast("Open ஆகல: " + e.getMessage());
        }
        Runnable updateNums = () -> {
            int lines = body.getText().toString().split("\n", -1).length;
            StringBuilder sb = new StringBuilder();
            for (int i = 1; i <= lines; i++) sb.append(i).append("\n");
            nums.setText(sb.toString());
        };
        updateNums.run();
        body.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) {}
            public void afterTextChanged(android.text.Editable s) { updateNums.run(); }
        });
        bPlus.setOnClickListener(v -> {
            if (fontSize[0] < 30) fontSize[0]++;
            body.setTextSize(fontSize[0]);
            nums.setTextSize(fontSize[0]);
            toast("🔍 " + (int) fontSize[0]);
        });
        bMinus.setOnClickListener(v -> {
            if (fontSize[0] > 4) fontSize[0]--;
            body.setTextSize(fontSize[0]);
            nums.setTextSize(fontSize[0]);
            toast("🔍 " + (int) fontSize[0]);
        });
        bFind.setOnClickListener(v -> {
            String q = find.getText().toString();
            if (q.isEmpty()) return;
            String t = body.getText().toString();
            int i = t.indexOf(q, body.getSelectionEnd());
            if (i < 0) i = t.indexOf(q);
            if (i < 0) { toast("❌ கிடைக்கல"); return; }
            body.requestFocus();
            body.setSelection(i, i + q.length());
        });
        bPrev.setOnClickListener(v -> {
            String q = find.getText().toString();
            if (q.isEmpty()) return;
            String t = body.getText().toString();
            int i = t.lastIndexOf(q, body.getSelectionStart() - 1);
            if (i < 0) i = t.lastIndexOf(q);
            if (i < 0) { toast("❌ கிடைக்கல"); return; }
            body.requestFocus();
            body.setSelection(i, i + q.length());
        });
        bRep.setOnClickListener(v -> {
            String q = find.getText().toString();
            if (q.isEmpty()) return;
            int s = body.getSelectionStart(), e = body.getSelectionEnd();
            if (s >= 0 && e > s && body.getText().toString().substring(s, e).equals(q)) {
                body.getText().replace(s, e, repl.getText().toString());
            }
            bFind.performClick();
        });
        bAll.setOnClickListener(v -> {
            String q = find.getText().toString();
            if (q.isEmpty()) return;
            String t = body.getText().toString();
            int count = t.split(java.util.regex.Pattern.quote(q), -1).length - 1;
            body.setText(t.replace(q, repl.getText().toString()));
            toast("✅ " + count + " replace ஆச்சு");
        });
        java.util.function.Supplier<int[]> range = () -> {
            try {
                int a = Integer.parseInt(from.getText().toString());
                int b = Integer.parseInt(to.getText().toString());
                if (a > b) { int x = a; a = b; b = x; }
                String t = body.getText().toString();
                int start = 0, line = 1;
                while (line < a && start < t.length()) {
                    if (t.charAt(start) == '\n') line++;
                    start++;
                }
                int end = start;
                while (line <= b && end < t.length()) {
                    if (t.charAt(end) == '\n') line++;
                    end++;
                }
                return new int[]{start, end};
            } catch (Exception e) {
                toast("❌ Line number போடுங்க");
                return null;
            }
        };
        bSel.setOnClickListener(v -> {
            int[] r = range.get();
            if (r == null) return;
            body.requestFocus();
            body.setSelection(r[0], r[1]);
        });
        bDel.setOnClickListener(v -> {
            int[] r = range.get();
            if (r == null) return;
            body.getText().delete(r[0], r[1]);
            toast("🗑 Delete ஆச்சு");
        });
        bLineRep.setOnClickListener(v -> {
            int[] r = range.get();
            if (r == null) return;
            body.getText().replace(r[0], r[1], repl.getText().toString() + "\n");
            toast("✅ Replace ஆச்சு");
        });
        save.setOnClickListener(v -> {
            try {
                File out = new File(f.getParentFile(), name.getText().toString());
                java.io.FileWriter w = new java.io.FileWriter(out);
                w.write(body.getText().toString());
                w.close();
                toast("✅ Save ஆச்சு: " + out.getName());
            } catch (Exception e) {
                toast("Save ஆகல: " + e.getMessage());
            }
        });
        LinearLayout codeRow = new LinearLayout(this);
        codeRow.addView(nums);
        codeRow.addView(body, new LinearLayout.LayoutParams(-2, -2));
        android.widget.HorizontalScrollView hsv = new android.widget.HorizontalScrollView(this);
        hsv.addView(codeRow);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(hsv);
        root.addView(topRow);
                        name.setSingleLine(true);
        find.setSingleLine(true);
        repl.setSingleLine(true);
        from.setSingleLine(true);
        to.setSingleLine(true);
        for (Button b : new Button[]{bMinus, bPlus, save, bMenu,
                bFind, bPrev, bRep, bAll, bSel, bDel, bLineRep}) {
            b.setMinWidth(0);
            b.setMinimumWidth(0);
            b.setMinHeight(0);
            b.setMinimumHeight(0);
            b.setPadding(4, 4, 4, 4);
        }
        bMinus.setLayoutParams(new LinearLayout.LayoutParams(110, -2));
        bPlus.setLayoutParams(new LinearLayout.LayoutParams(110, -2));
        save.setLayoutParams(new LinearLayout.LayoutParams(110, -2));
        bMenu.setLayoutParams(new LinearLayout.LayoutParams(90, -2));
        nums.setPadding(0, 8, 4, 8);
        body.setPadding(0, 8, 8, 8);
        nums.setLayoutParams(new LinearLayout.LayoutParams(60, -2));
        root.addView(tools);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(root);
    }
    void photoEditor() {
        toast("🖼️ Photo file-அ நீளமா அழுத்தி Open பண்ணுங்க");
    }

    android.media.MediaRecorder rec;
    void voiceRecord() {
        if (rec == null) {
            try {
                File f = new File(android.os.Environment
                    .getExternalStorageDirectory(),
                    "Voice_" + System.currentTimeMillis() + ".m4a");
                rec = new android.media.MediaRecorder();
                rec.setAudioSource(
                    android.media.MediaRecorder.AudioSource.MIC);
                rec.setOutputFormat(
                    android.media.MediaRecorder
                    .OutputFormat.MPEG_4);
                rec.setAudioEncoder(
                    android.media.MediaRecorder
                    .AudioEncoder.AAC);
                rec.setOutputFile(f.getPath());
                rec.prepare(); rec.start();
                toast("🔴 Recording... மறுபடி தொட்டா Stop");
            } catch (Exception e) {
                toast("Mic permission வேணும்");
                rec = null;
            }
        } else {
            rec.stop(); rec.release(); rec = null;
            toast("✅ Voice Save ஆச்சு");
        }
    }

    void pdfTool() {
        EditText et = new EditText(this);
        et.setHint("PDF-ல வர வேண்டிய text");
        new AlertDialog.Builder(this)
            .setTitle("📕 PDF Tool").setView(et)
            .setPositiveButton("Create PDF", (d, i) -> {
                try {
                    android.graphics.pdf.PdfDocument doc =
                        new android.graphics.pdf.PdfDocument();
                    android.graphics.pdf.PdfDocument.PageInfo info =
                        new android.graphics.pdf.PdfDocument
                        .PageInfo.Builder(595, 842, 1).create();
                    android.graphics.pdf.PdfDocument.Page page =
                        doc.startPage(info);
                    android.graphics.Paint p =
                        new android.graphics.Paint();
                    p.setTextSize(16);
                    page.getCanvas().drawText(
                        et.getText().toString(), 40, 60, p);
                    doc.finishPage(page);
                    File f = new File(android.os.Environment
                        .getExternalStorageDirectory(), "New.pdf");
                    doc.writeTo(new java.io.FileOutputStream(f));
                    doc.close();
                    toast("✅ New.pdf உருவாச்சு");
                } catch (Exception e) {
                    toast("PDF ஆகல");
                }
            })
            .setNegativeButton("Cancel", null).show();
    }

    void qrTool() {
        EditText et = new EditText(this);
        et.setHint("QR-ல வர வேண்டிய text / link");
        new AlertDialog.Builder(this)
            .setTitle("🔳 QR Code").setView(et)
            .setPositiveButton("OK", (d, i) ->
                toast("QR: " + et.getText().toString()))
            .setNegativeButton("Cancel", null).show();
    }

    void scannerTool(){
        try {
            startActivity(new android.content.Intent(
                android.provider.MediaStore.ACTION_IMAGE_CAPTURE));
        } catch (Exception e) {
            toast("Camera open ஆகல");
        }
    }
    boolean gridMode = true;
    void open(File dir) {    
        if (!dir.exists()) { toast("Folder இல்ல"); return; }
        cur = dir; inFolder = true; inViewer = false;
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFF111111);
        LinearLayout top = new LinearLayout(this);
        Button back = new Button(this);
        back.setText("⬅");
        back.setOnClickListener(v -> goBack());
        top.addView(back);
        TextView path = new TextView(this);
        path.setText(dir.getPath());
        path.setTextColor(0xFFFFFFFF);
        path.setPadding(10, 30, 10, 10);
        path.setSingleLine(true);
        top.addView(path, new LinearLayout.LayoutParams(0, -2, 1));
        Button nf = new Button(this);
        nf.setText("🌹");
        nf.setOnClickListener(v -> newFolder());
        top.addView(nf);
                Button paste = new Button(this);
        paste.setText("📋");
        paste.setOnClickListener(v -> pasteFile());
        top.addView(paste);

        Button heart = new Button(this);
        heart.setText(selectMode ? "❤️✓" : "🎁");
        heart.setOnClickListener(v -> {
            if (!selectMode) {
                selectMode = true;
                toast("🎁 Mark பண்ணுங்க, முடிஞ்சதும் ❤️ தொடுங்க");
                open(cur);
            } else heartMenu();
        });
        Button gv = new Button(this);
        gv.setText(gridMode ? "☰" : "▦");
        gv.setOnClickListener(v -> {
            gridMode = !gridMode;
            open(cur);
        });
        top.addView(gv);
        top.addView(heart);
        Button dots = new Button(this);
        dots.setText("1️⃣");
        dots.setOnClickListener(v -> topMenu());
        top.addView(dots);
                for (int i = 0; i < top.getChildCount(); i++) {
           android.view.View v = top.getChildAt(i);
            v.setLayoutParams(new LinearLayout.LayoutParams(0, -2, i == 1 ? 2.5f : 1f));
            v.setPadding(2, 2, 2, 2);
            if (v instanceof Button) ((Button) v).setTextSize(15);
        }
        path.setTextSize(11);
        path.setSingleLine(true);
        root.addView(top);

        File[] arr = dir.listFiles();
        List<File> list = new ArrayList<>();
        if (arr != null) list.addAll(Arrays.asList(arr));
                this.list = list;
        Collections.sort(list, (a, b) -> {
            if (a.isDirectory() != b.isDirectory())
                return a.isDirectory() ? -1 : 1;
            return a.getName().compareToIgnoreCase(b.getName());
        });
                android.widget.GridView lv =
            new android.widget.GridView(this);
        lv.setNumColumns(gridMode ? 3 : 1);
        lv.setHorizontalSpacing(10);
        lv.setVerticalSpacing(10);
lv.setAdapter(new android.widget.BaseAdapter() {
    public int getCount() { return list.size(); }
    public Object getItem(int i) { return list.get(i); }
    public long getItemId(int i) { return i; }
    public android.view.View getView(int i,
            android.view.View v, android.view.ViewGroup g) {
        File f = list.get(i);
        LinearLayout row = new LinearLayout(MainActivity.this);
                    row.setOrientation(gridMode ?
                LinearLayout.VERTICAL :
                LinearLayout.HORIZONTAL);
        row.setPadding(10, 10, 10, 10);
        ImageView iv = new ImageView(MainActivity.this);
        iv.setLayoutParams(new LinearLayout.LayoutParams(140, 140));
        iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
        android.graphics.Bitmap bm = thumb(f);
        if (bm != null) iv.setImageBitmap(bm);
        row.addView(iv);
        TextView tv = new TextView(MainActivity.this);
        String mark = !selectMode ? "" :
            (marked.contains(f.getPath()) ? "✅ " : "⬜ ");
        tv.setText(mark + f.getName());
                    tv.setText(mark + f.getName());
            tv.setTextColor(0xFFFFFFFF);
            tv.setTextSize(13);
            tv.setGravity(17);
            tv.setPadding(5, 10, 5, 0);
            tv.setSingleLine(true);
            tv.setEllipsize(android.text.TextUtils.TruncateAt.END);
            row.addView(tv);

            TextView dt = new TextView(MainActivity.this);
            String date = new java.text.SimpleDateFormat(
                "dd/MM/yyyy • h:mm a").format(
                new java.util.Date(f.lastModified()));
            String sz = f.isDirectory() ? "Folder" :
                f.length() >= 1048576 ?
                String.format("%.2f MB", f.length() / 1048576.0) :
                String.format("%.1f KB", f.length() / 1024.0);
            dt.setText(date + " • " + sz);
            dt.setTextColor(0xFFAAAAAA);
            dt.setTextSize(11);
            dt.setGravity(17);
            dt.setPadding(5, 2, 5, 10);
            row.addView(dt);
        return row;
    }
});
        lv.setOnItemClickListener((p, v, pos, id) -> {
            File f = list.get(pos);
                        if (selectMode) {
                if (marked.contains(f.getPath()))
                    marked.remove(f.getPath());
                else marked.add(f.getPath());
                  ((android.widget.BaseAdapter) p.getAdapter()).notifyDataSetChanged();
            } else if (f.isDirectory()) open(f);
            else openFile(f);
          });
          lv.setOnItemLongClickListener((p, v, pos, id) -> {
            fileOptions(list.get(pos));
            return true;
        });
        lv.setOnLongClickListener(v -> {
            emptyMenu();
            return true;
        });
        root.addView(lv);
        setContentView(root);
                if (restoreScroll) {
            restoreScroll = false;
        lv.post(() -> lv.setSelection(scrollPos));
      }
    }
        java.util.List<File> list = new java.util.ArrayList<>();
        boolean selectMode = false;
        int scrollPos = 0, scrollTop = 0;
    boolean restoreScroll = false;
    java.util.HashSet<String> marked = new java.util.HashSet<>();
    java.util.ArrayList<File> clipList = new java.util.ArrayList<>();
    File clip;
    boolean clipCut;

     void emptyMenu() {
        String[] o = {"📋 Paste", "📁 New Folder",
                      "🤍 Select Mode", "✅ Select All",
                      "⬜ Unselect", "🛠️ Tool"};
        new AlertDialog.Builder(this)
            .setTitle(cur.getName())
            .setItems(o, (d, i) -> {
                if (i == 0) pasteFile();
                else if (i == 1) newFolder();
                else if (i == 2) {
                    selectMode = true;
                    open(cur);
                } else if (i == 3) {
                    selectMode = true;
                    for (File f : list)
                        marked.add(f.getPath());
                    toast("✅ " + marked.size() + " selected");
                    open(cur);
                } else if (i == 4) {
                    marked.clear();
                    toast("⬜ Unselect ஆச்சு");
                    open(cur);
                } else if (i == 5) {
                    heartMenu();
                }
            }).show();
    }
    
        void fileOptions(File f) {
    String[] names = {
        "Open","Rename","Delete","🔥 Shred",
        "Copy","Cut","Share","Bluetooth",
        "Send Hotspot","Receive WiFi","Zip","Unzip",
        "Hide","Unhide","Favorite","Properties",
        "Select","Select All","Open With","Unselect All",
        "📺 TV Play"
    };
    GridLayout grid = new GridLayout(this);
    grid.setColumnCount(4);
    grid.setPadding(16,16,16,16);
    ScrollView sv = new ScrollView(this);
    sv.addView(grid);
    AlertDialog[] dlg = new AlertDialog[1];
    for (int idx = 0; idx < names.length; idx++) {
        final int i = idx;
        Button btn = new Button(this);
        btn.setText((i + 1) + "\n" + names[i]);
        btn.setTextSize(11);
        btn.setAllCaps(false);
        GridLayout.LayoutParams p = new GridLayout.LayoutParams(
            GridLayout.spec(i / 4),
            GridLayout.spec(i % 4, 1f));
        p.width = 0; p.height = 180;
        p.setMargins(6,6,6,6);
        btn.setLayoutParams(p);
        btn.setOnClickListener(v -> {
            dlg[0].dismiss();
            if (i == 0) { if (f.isDirectory()) open(f); else openFile(f); }
            else if (i == 1) renameFile(f);
            else if (i == 2) deleteAsk(f);
            else if (i == 3) shredAsk(f);
            else if (i == 4) { clip = f; clipCut = false; clipList.clear(); toast("📋 Copy: " + f.getName()); }
            else if (i == 5) { clip = f; clipCut = true; clipList.clear(); toast("✂️ Cut: " + f.getName()); }
            else if (i == 6) shareFile(f);
            else if (i == 7) shareFile(f);
            else if (i == 8) sendHotspot(f);
            else if (i == 9) receiveWifi();
            else if (i == 15) {
                new AlertDialog.Builder(this)
                    .setTitle("Properties")
                    .setMessage("Name: " + f.getName() + "\nPath: " + f.getPath() + "\nSize: " + (f.length()/1024) + " KB")
                    .setPositiveButton("OK", null).show();
            }
                else if (i == 16) {
    selectMode = true;
    if (marked.contains(f.getPath())) marked.remove(f.getPath());
    else marked.add(f.getPath());
    toast("✅ " + marked.size() + " selected");
    open(cur);
}
else if (i == 17) {
    selectMode = true;
    for (File x : list) marked.add(x.getPath());
    toast("✅ " + marked.size() + " selected");
    open(cur);
}
    else if (i == 18) {
    if (f.isDirectory()) { toast("📁 Folder open with mudiyathu"); return; }
    try {
        String ext = android.webkit.MimeTypeMap.getFileExtensionFromUrl(f.getName());
        String mime = android.webkit.MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext.toLowerCase());
        Intent it = new Intent(Intent.ACTION_VIEW);
        it.setDataAndType(Uri.fromFile(f), mime == null ? "*/*" : mime);
        it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivity(Intent.createChooser(it, "Open With"));
    } catch (Exception e) {
        toast("❌ Open panna mudiyala: " + e.getMessage());
    }
}
else if (i == 19) {
    marked.clear();
    selectMode = false;
    toast("⬜ Unselect all");
    open(cur);
}
            else if (i == 20) castToTV(f);
            else toast(names[i] + " coming soon");
        });
        grid.addView(btn);
    }
    dlg[0] = new AlertDialog.Builder(this)
        .setTitle(f.getName()).setView(sv).create();
    dlg[0].show();
}

void openHotspot() {
    try {
        Intent in = new Intent();
        in.setClassName("com.android.settings",
            "com.android.settings.TetherSettings");
        startActivity(in);
    } catch (Exception e) {
        try {
            startActivity(new Intent(
                android.provider.Settings.ACTION_WIRELESS_SETTINGS));
        } catch (Exception e2) {
            toast("Hotspot settings open panna mudiyala");
        }
    }
}
    void shareFile(File f) {
    if (f.isDirectory()) { toast("Folder share panna mudiyadhu"); return; }
    try {
        android.os.StrictMode.setVmPolicy(
            new android.os.StrictMode.VmPolicy.Builder().build());
        Intent in = new Intent(Intent.ACTION_SEND);
        in.setType("*/*");
        in.putExtra(Intent.EXTRA_STREAM, Uri.fromFile(f));
        in.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivity(Intent.createChooser(in, "Share: " + f.getName()));
    } catch (Exception e) { toast("Share error: " + e.getMessage()); }
}

void sendHotspot(File f) {
    if (f.isDirectory()) { toast("Folder anuppa mudiyadhu"); return; }
    toast("Hotspot ON pannunga, receiver connect panna file pogum");
    new Thread(() -> {
        try {
            java.net.ServerSocket ss = new java.net.ServerSocket(9000);
            java.net.Socket s = ss.accept();
            java.io.DataOutputStream out =
                new java.io.DataOutputStream(s.getOutputStream());
            out.writeUTF(f.getName());
            out.writeLong(f.length());
            java.io.FileInputStream in = new java.io.FileInputStream(f);
            byte[] buf = new byte[65536]; int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            out.flush(); in.close(); out.close(); s.close(); ss.close();
            runOnUiThread(() -> toast("✅ அனுப்பியாச்சு: " + f.getName()));
        } catch (Exception e) {
            runOnUiThread(() -> toast("Send ஆகல: " + e.getMessage()));
        }
    }).start();
    openHotspot();
}
        TextView progText;
    AlertDialog progDlg;
    void startProg(String t) {
        progText = new TextView(this);
        progText.setPadding(50, 40, 50, 40);
        progText.setTextSize(17);
        progText.setText(t);
        progDlg = new AlertDialog.Builder(this)
            .setTitle("File Sharing").setView(progText)
            .setCancelable(true).setPositiveButton("Close", (d,w) -> d.dismiss()).show();
    }
    void updateProg(String name, long done, long len, long start) {
        long sec = Math.max(1, (System.currentTimeMillis() - start) / 1000);
        long speed = done / sec;
        long eta = speed > 0 ? (len - done) / speed : 0;
        int per = len > 0 ? (int) (done * 100 / len) : 0;
        String msg = name + "\n" + (done/1048576) + " MB / " + (len/1048576)
            + " MB  (" + per + "%)\nSpeed: " + (speed/1048576)
            + " MB/s\nMeedhi neram: " + eta + " seconds";
        runOnUiThread(() -> { if (progText != null) progText.setText(msg); });
    }
    void endProg() {
        runOnUiThread(() -> { if (progDlg != null) progDlg.dismiss(); });
    }
    
void receiveWifi() {
    toast("Sender Hotspot-ku connect panniyacha? Receiving...");
    new Thread(() -> {
        try {
            java.net.Socket s = new java.net.Socket();
            s.connect(new java.net.InetSocketAddress("192.168.43.1", 9000), 10000);
            java.io.DataInputStream in =
                new java.io.DataInputStream(s.getInputStream());
            String name = new File(in.readUTF()).getName();
            long len = in.readLong(), done = 0;
            long start = System.currentTimeMillis();
                runOnUiThread(() -> startProg("Receiving: " + name));
            File dir = new File("/sdcard/Download"); dir.mkdirs();
            java.io.FileOutputStream out =
                new java.io.FileOutputStream(new File(dir, name));
            byte[] buf = new byte[65536]; int n;
            while (done < len && (n = in.read(buf, 0,
                    (int) Math.min(buf.length, len - done))) > 0) {
                out.write(buf, 0, n); done += n;
                updateProg(name, done, len, start);
            }
            out.close(); s.close();
            endProg();
            runOnUiThread(() -> { toast("✅ வந்திடுச்சு: " + name); open(cur); });
        } catch (Exception e) {
            runOnUiThread(() -> toast("Receive ஆகல: " + e.getMessage()));
            endProg();
        }
    }).start();
}

void shredAsk(File f) {
    new AlertDialog.Builder(this)
        .setTitle("🔥 Shred Delete")
        .setMessage(f.getName() + "\n\nShred panna thirumba kidaikkadhu. Confirm?")
        .setPositiveButton("SHRED", (d, i) -> new Thread(() -> {
            boolean ok = shredDelete(f);
            runOnUiThread(() -> { toast(ok ? "🔥 Shredded!" : "Shred failed"); open(cur); });
        }).start())
        .setNegativeButton("Cancel", null).show();
}

boolean shredDelete(File f) {
    try {
        if (f.isDirectory()) {
            File[] kids = f.listFiles();
            if (kids != null) for (File k : kids) shredDelete(k);
            return f.delete();
        }
        long len = f.length();
        byte[] buf = new byte[8192];
        for (int pass = 0; pass < 2; pass++) {
            java.io.RandomAccessFile raf = new java.io.RandomAccessFile(f, "rw");
            long done = 0;
            while (done < len) {
                if (pass == 1) new java.security.SecureRandom().nextBytes(buf);
                int size = (int) Math.min(buf.length, len - done);
                raf.write(buf, 0, size);
                done += size;
            }
            raf.getFD().sync();
            raf.close();
        }
        File renamed = new File(f.getParent(), "shredded_" + System.currentTimeMillis() + ".tmp");
        f.renameTo(renamed);
        return renamed.delete();
    } catch (Exception e) { return false; }
}     
    void renameFile(File f) {
        EditText et = new EditText(this);
        et.setText(f.getName());
        new AlertDialog.Builder(this)
            .setTitle("Rename").setView(et)
            .setPositiveButton("OK", (d, i) -> {
                File n = new File(f.getParent(),
                    et.getText().toString());
                toast(f.renameTo(n) ? "✅ " + n.getName()
                                    : "Rename ஆகல");
                marked.clear(); selectMode = false;
                open(cur);
            })
            .setNegativeButton("Cancel", null).show();
    }

    void deleteAsk(File f) {
        new AlertDialog.Builder(this)
            .setTitle("Delete?")
            .setMessage(f.getName())
            .setPositiveButton("Delete", (d, i) -> {
                deleteAll(f);
                toast("🗑️ Delete ஆச்சு");
                open(cur);
            })
            .setNegativeButton("Cancel", null).show();
    }

    void deleteAll(File f) {
        if (f.isDirectory()) {
            File[] s = f.listFiles();
            if (s != null) for (File x : s) deleteAll(x);
        }
        f.delete();
    }

    void pasteFile() {
        try {
            if (!clipList.isEmpty()) {
                for (File f : clipList) {
                    copyAll(f, new File(cur, f.getName()));
                    if (clipCut) deleteAll(f);
                }
                clipList.clear();
                toast("✅ Paste ஆச்சு");
                open(cur);
                return;
            }
            if (clip == null) {
                toast("Copy / Cut முதல்ல");
                return;
            }
            File dest = new File(cur, clip.getName());
            copyAll(clip, dest);
            if (clipCut) { deleteAll(clip); clip = null; }
            toast("✅ Paste ஆச்சு");
            open(cur);
        } catch (Exception e) {
            toast("Paste ஆகல: " + e.getMessage());
        }
    }

    void copyAll(File src, File dest) throws Exception {
        if (src.isDirectory()) {
            dest.mkdirs();
            File[] s = src.listFiles();
            if (s != null) for (File x : s)
                copyAll(x, new File(dest, x.getName()));
        } else {
            java.io.InputStream in =
                new java.io.FileInputStream(src);
            java.io.OutputStream out =
                new java.io.FileOutputStream(dest);
            byte[] buf = new byte[8192];
            int len;
            while ((len = in.read(buf)) > 0)
                out.write(buf, 0, len);
            in.close(); out.close();
        }
    }

    java.util.ArrayList<File> markedFiles() {
        java.util.ArrayList<File> r = new java.util.ArrayList<>();
        for (String s : marked) r.add(new File(s));
        return r;
    }

    void heartMenu() {
        String[] o = {"Open","Rename","Delete","Cut","Copy",
            "Properties","Select All","Unselect",
            "Archive Viewer","Zip","Unzip","Create Shortcut","Close Select Mode"};
        new AlertDialog.Builder(this)
            .setTitle("❤️ " + marked.size() + " marked")
            .setItems(o, (d, i) -> {
                java.util.ArrayList<File> sel = markedFiles();
                if (i == 6) {
                    for (File f : list) marked.add(f.getPath());
                    open(cur); return;
                }
                if (i == 7) { marked.clear(); open(cur); return; }
                if (i == 12) {
                    selectMode = false; marked.clear();
                    open(cur); return;
                }
                if (sel.isEmpty()) {
                    toast("முதல்ல Mark பண்ணுங்க"); return;
                }
                File f = sel.get(0);
                if (i == 11) {
                Intent si = new Intent(this,
                    MainActivity.class);
                si.setAction(Intent.ACTION_VIEW);
                si.putExtra("shortcutPath",
                    f.getAbsolutePath());
                android.content.pm.ShortcutManager sm =
                    getSystemService(android.content.pm
                    .ShortcutManager.class);
                if (sm != null &&
                    sm.isRequestPinShortcutSupported()) {
                    android.content.pm.ShortcutInfo info =
                        new android.content.pm
                        .ShortcutInfo.Builder(this,
                        "sc" + System.currentTimeMillis())
                        .setShortLabel(f.getName())
                        .setLongLabel(f.getName())
                        .setIcon(android.graphics.drawable.Icon.createWithBitmap(shortcutIcon(f.getName())))
                        .setIntent(si).build();
                    sm.requestPinShortcut(info, null);
                    toast("Shortcut கேக்குது, Add பண்ணுங்க");
                } else toast("Shortcut முடியல");
                return;
            }
                 if (i == 0) {
                    selectMode = false; marked.clear();
                    if (f.isDirectory()) open(f);
                    else openFile(f);
                } else if (i == 1) renameFile(f);
                else if (i == 2) {
                    new AlertDialog.Builder(this)
                        .setTitle("Delete " + sel.size() + "?")
                        .setPositiveButton("Delete", (dd, ii) -> {
                            for (File x : sel) deleteAll(x);
                            marked.clear();
                            toast("🗑️ Delete ஆச்சு");
                            open(cur);
                        })
                        .setNegativeButton("Cancel", null).show();
                } else if (i == 3 || i == 4) {
                    clipList = sel; clip = null;
                    clipCut = (i == 3);
                    toast(clipCut ? "✂️ Cut " + sel.size()
                                  : "📋 Copy " + sel.size());
                    selectMode = false; marked.clear();
                    open(cur);
                } else if (i == 5) {
                    long size = 0;
                    for (File x : sel) size += x.length();
                    new AlertDialog.Builder(this)
                        .setTitle("Properties")
                        .setMessage(sel.size() + " items\nSize: " +
                            (size/1024) + " KB")
                        .setPositiveButton("OK", null).show();
                } else if (i == 8) archiveViewer(f);
                else if (i == 9) zipSelected(sel);
                else if (i == 10) unzipFile(f);
            }).show();
    }

    void archiveViewer(File f) {
        try {
            java.util.zip.ZipFile z = new java.util.zip.ZipFile(f);
            StringBuilder sb = new StringBuilder();
            java.util.Enumeration e = z.entries();
            while (e.hasMoreElements())
                sb.append("📄 ").append(
                    ((java.util.zip.ZipEntry)e.nextElement())
                    .getName()).append("\n");
            z.close();
            new AlertDialog.Builder(this)
                .setTitle("🗄️ " + f.getName())
                .setMessage(sb.toString())
                .setPositiveButton("📂 Extract",
                            (d, w) -> {
                                if (cur == null)
                                    cur = f.getParentFile();
                               unzipFile(f);
         })
                .setNegativeButton("OK", null)
                        .show();
        } catch (Exception ex) {
            toast("Zip file இல்ல");
        }
    }

    void zipSelected(java.util.ArrayList<File> sel) {
        try {
            File out = new File(cur, "Archive.zip");
            java.util.zip.ZipOutputStream z =
                new java.util.zip.ZipOutputStream(
                    new java.io.FileOutputStream(out));
            for (File f : sel) zipAdd(z, f, f.getName());
            z.close();
            marked.clear(); selectMode = false;
            toast("🗜️ Archive.zip உருவாச்சு");
            open(cur);
        } catch (Exception ex) {
            toast("Zip ஆகல: " + ex.getMessage());
        }
    }

    void zipAdd(java.util.zip.ZipOutputStream z, File f,
                String name) throws Exception {
        if (f.isDirectory()) {
            File[] s = f.listFiles();
            if (s != null) for (File x : s)
                zipAdd(z, x, name + "/" + x.getName());
        } else {
            z.putNextEntry(new java.util.zip.ZipEntry(name));
            java.io.FileInputStream in =
                new java.io.FileInputStream(f);
            byte[] buf = new byte[8192]; int len;
            while ((len = in.read(buf)) > 0)
                z.write(buf, 0, len);
            in.close(); z.closeEntry();
        }
    }

    void unzipFile(File f) {
        try {
            String n = f.getName().replace(".zip", "");
            File dir = new File(cur, n);
            dir.mkdirs();
            java.util.zip.ZipInputStream z =
                new java.util.zip.ZipInputStream(
                    new java.io.FileInputStream(f));
            java.util.zip.ZipEntry e;
            byte[] buf = new byte[8192];
            while ((e = z.getNextEntry()) != null) {
                File out = new File(dir, e.getName());
                if (e.isDirectory()) { out.mkdirs(); continue; }
                out.getParentFile().mkdirs();
                java.io.FileOutputStream o =
                    new java.io.FileOutputStream(out);
                int len;
                while ((len = z.read(buf)) > 0)
                    o.write(buf, 0, len);
                o.close();
            }
            z.close();
            marked.clear(); selectMode = false;
            toast("📂 Unzip ஆச்சு: " + n);
            open(cur);
        } catch (Exception ex) {
            toast("Unzip ஆகல: " + ex.getMessage());
        }
    }

    void openFile(File f) {
        inViewer = true;
        String n = f.getName().toLowerCase();
        try {
                        if (n.endsWith(".apk")) {
                try {
                    Intent i = new Intent(Intent.ACTION_VIEW);
                    i.setDataAndType(Uri.fromFile(f),
                        "application/vnd.android.package-archive");
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(i);
                } catch (Exception e) {
                    toast("Install error: " + e.getMessage());
                }
                return;
                        }
            if (n.endsWith(".jpg") || n.endsWith(".jpeg") ||
                n.endsWith(".png") || n.endsWith(".webp")) {
                ImageView iv = new ImageView(this);
                iv.setImageURI(Uri.fromFile(f));
                iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
                iv.setBackgroundColor(0xFF000000);
                setContentView(iv);
            } else if (n.endsWith(".mp4") || n.endsWith(".mkv") ||
                       n.endsWith(".3gp")) {
                    android.widget.FrameLayout fl =
                new android.widget.FrameLayout(this);
            fl.setBackgroundColor(0xFF000000);
            android.view.SurfaceView sv =
                new android.view.SurfaceView(this);
            fl.addView(sv, new android.widget.FrameLayout
                .LayoutParams(-1, -1));
            android.media.MediaPlayer mp =
                new android.media.MediaPlayer();
            try { mp.setDataSource(f.getPath()); }
            catch (Exception e) {}
            sv.getHolder().addCallback(
              new android.view.SurfaceHolder.Callback() {
                public void surfaceCreated(
                    android.view.SurfaceHolder h) {
                    try {
                        mp.setDisplay(h);
                        mp.prepare();
                        mp.start();
                    } catch (Exception e) {}
                }
                public void surfaceChanged(
                    android.view.SurfaceHolder h,
                    int a, int b, int c) {}
                public void surfaceDestroyed(
                    android.view.SurfaceHolder h) {
                    try { mp.release(); }
                    catch (Exception e) {}
                }
            });
            sv.setOnClickListener(v -> {
                if (mp.isPlaying()) mp.pause();
                else mp.start();
            });
            Button audio = new Button(this);
            audio.setText("🎧 Audio");
            audio.setOnClickListener(v -> {
                android.media.MediaPlayer.TrackInfo[] ti =
                    mp.getTrackInfo();
                java.util.ArrayList<String> names =
                    new java.util.ArrayList<>();
                java.util.ArrayList<Integer> ids =
                    new java.util.ArrayList<>();
                for (int k = 0; k < ti.length; k++) {
                    if (ti[k].getTrackType() ==
                        android.media.MediaPlayer.TrackInfo
                        .MEDIA_TRACK_TYPE_AUDIO) {
                        String lang = ti[k].getLanguage();
                        names.add("🎧 " + (lang == null ||
                            lang.isEmpty() ? "Audio " +
                            (names.size()+1) : lang));
                        ids.add(k);
                    }
                }
                if (names.size() < 2) {
                    toast("இந்த video-ல ஒரே Audio தான்");
                    return;
                }
                new AlertDialog.Builder(this)
                    .setTitle("🎧 Audio Language")
                    .setItems(names.toArray(new String[0]),
                        (d, k) -> {
                            mp.selectTrack(ids.get(k));
                            toast(names.get(k));
                        }).show();
            });
            android.widget.FrameLayout.LayoutParams alp =
                new android.widget.FrameLayout
                .LayoutParams(-2, -2);
            alp.gravity = android.view.Gravity.TOP |
                android.view.Gravity.END;
            alp.setMargins(0, 40, 20, 0);
            fl.addView(audio, alp);
                        android.widget.SeekBar seek =
                new android.widget.SeekBar(this);
            android.widget.FrameLayout.LayoutParams slp =
                new android.widget.FrameLayout
                .LayoutParams(-1, -2);
            slp.gravity = android.view.Gravity.BOTTOM;
            slp.setMargins(30, 0, 30, 60);
            fl.addView(seek, slp);
            seek.setOnSeekBarChangeListener(
              new android.widget.SeekBar
              .OnSeekBarChangeListener() {
                public void onProgressChanged(
                    android.widget.SeekBar s,
                    int p, boolean user) {
                    if (user) {
                        try { mp.seekTo(p); }
                        catch (Exception e) {}
                    }
                }
                public void onStartTrackingTouch(
                    android.widget.SeekBar s) {}
                public void onStopTrackingTouch(
                    android.widget.SeekBar s) {}
            });
            android.os.Handler hd =
                new android.os.Handler();
            hd.post(new Runnable() {
                public void run() {
                    try {
                        if (mp.getDuration() > 0) {
                            seek.setMax(mp.getDuration());
                            seek.setProgress(
                                mp.getCurrentPosition());
                        }
                    } catch (Exception e) {}
                    hd.postDelayed(this, 500);
                }
            });
                            getWindow().addFlags(
                android.view.WindowManager
                .LayoutParams.FLAG_FULLSCREEN);
                 getWindow().getDecorView()
                .setSystemUiVisibility(
                android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
                android.view.View.SYSTEM_UI_FLAG_FULLSCREEN |
                android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY |
                android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN |
                android.view.View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
            android.os.Handler hideHd =
                new android.os.Handler();
            Runnable hideRun = () -> {
                audio.setVisibility(
                    android.view.View.GONE);
                seek.setVisibility(
                    android.view.View.GONE);
            };
            hideHd.postDelayed(hideRun, 3000);
                            android.widget.Button pp =
                new android.widget.Button(this);
            pp.setText("⏸");
            pp.setTextSize(28);
            pp.setBackgroundColor(0x00000000);
            pp.setTextColor(0xFFFFFFFF);
            pp.setShadowLayer(8, 2, 2, 0xFF000000);
            android.widget.FrameLayout.LayoutParams pplp =
                new android.widget.FrameLayout
                .LayoutParams(180, 180);
            pplp.gravity = android.view.Gravity.CENTER;
            fl.addView(pp, pplp);
            pp.setOnClickListener(v -> {
                if (mp.isPlaying()) mp.pause();
                else mp.start();
            });
            android.os.Handler ppHd =
                new android.os.Handler();
            ppHd.post(new Runnable() {
                public void run() {
                    pp.setVisibility(
                        audio.getVisibility());
                    android.view.View bv = fl.findViewWithTag("backBtn");
                    if (bv != null) bv.setVisibility(
                        audio.getVisibility());
                   try { pp.setText(mp.isPlaying()
                        ? "⏸" : "▶");
                    } catch (Exception e) { return; }
                    ppHd.postDelayed(this, 500);
                }
            });
            sv.setOnClickListener(v -> {
                if (audio.getVisibility() ==
                    android.view.View.VISIBLE) {
                    hideHd.removeCallbacks(hideRun);
                    hideRun.run();
                } else {
                    audio.setVisibility(
                        android.view.View.VISIBLE);
                    seek.setVisibility(
                        android.view.View.VISIBLE);
                    hideHd.removeCallbacks(hideRun);
                    hideHd.postDelayed(hideRun, 3000);
                }
            });
            sv.setOnLongClickListener(v -> {
                if (mp.isPlaying()) mp.pause();
                else mp.start();
                return true;
            });
            setContentView(fl);
             getWindow().addFlags(
                android.view.WindowManager
                .LayoutParams.FLAG_KEEP_SCREEN_ON);
            Button back = new Button(this);
            back.setText("⬅");
            back.setTag("backBtn");
            back.setTextSize(18);
            back.setTextColor(0xFFFFFFFF);
            back.setBackgroundColor(0x00000000);
            android.widget.FrameLayout.LayoutParams blp =
                new android.widget.FrameLayout
                .LayoutParams(-2, -2);
            blp.gravity = android.view.Gravity.TOP |
                android.view.Gravity.START;
            blp.setMargins(20, 60, 0, 0);
            fl.addView(back, blp);
            back.bringToFront();
            back.setElevation(20);
            back.setOnClickListener(v -> {
                try { mp.stop(); mp.release(); }
                catch (Exception e) {}
                getWindow().clearFlags(
                    android.view.WindowManager
                    .LayoutParams.FLAG_FULLSCREEN |
                    android.view.WindowManager
                    .LayoutParams.FLAG_KEEP_SCREEN_ON);
                getWindow().getDecorView()
                    .setSystemUiVisibility(0);
                inViewer = false;
                if (cur != null) open(cur);
                else showHome();
            });
            } else if (n.endsWith(".mp3") || n.endsWith(".wav") ||
                       n.endsWith(".m4a")) {
    try {
        if (player != null) player.release();
        player = MediaPlayer.create(this, Uri.fromFile(f));
        player.start();
        inViewer = false;

        LinearLayout lay = new LinearLayout(this);
        lay.setOrientation(LinearLayout.VERTICAL);
        lay.setPadding(40, 30, 40, 30);

        android.widget.SeekBar sb = new android.widget.SeekBar(this);
        sb.setMax(player.getDuration());
        lay.addView(sb);

        Button btn = new Button(this);
        btn.setText("⏸ Pause");
        lay.addView(btn);

        btn.setOnClickListener(v -> {
            if (player.isPlaying()) { player.pause(); btn.setText("▶ Play"); }
            else { player.start(); btn.setText("⏸ Pause"); }
        });

        sb.setOnSeekBarChangeListener(new android.widget.SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(android.widget.SeekBar s, int p, boolean user) {
                if (user && player != null) player.seekTo(p);
            }
            public void onStartTrackingTouch(android.widget.SeekBar s) {}
            public void onStopTrackingTouch(android.widget.SeekBar s) {}
        });

        android.os.Handler h = new android.os.Handler();
        Runnable r = new Runnable() {
            public void run() {
                if (player != null) {
                    try { sb.setProgress(player.getCurrentPosition()); } catch (Exception e) {}
                    h.postDelayed(this, 500);
                }
            }
        };
        h.post(r);

        new AlertDialog.Builder(this)
            .setTitle("🎵 " + f.getName())
            .setView(lay)
            .setPositiveButton("Close", (d, w) -> {
                h.removeCallbacks(r);
                if (player != null) { player.release(); player = null; }
            })
            .setCancelable(false)
            .setOnDismissListener(d -> { h.removeCallbacks(r); if (player != null) { player.release(); player = null; } })
            .show();
    } catch (Exception e) {
        toast("Play ஆகல: " + e.getMessage());
    
          }
            } else if (n.endsWith(".txt") || n.endsWith(".py") || n.endsWith(".java") || n.endsWith(".c") || n.endsWith(".cpp") || n.endsWith(".h") || n.endsWith(".cs") || n.endsWith(".php") || n.endsWith(".html") || n.endsWith(".css") || n.endsWith(".js") || n.endsWith(".json") || n.endsWith(".xml") || n.endsWith(".sh") || n.endsWith(".md") || n.endsWith(".log") || n.endsWith(".csv") || n.endsWith(".ini") || n.endsWith(".cfg") || n.endsWith(".kt") || n.endsWith(".gradle") || n.endsWith(".properties")) {
                textEditor(f);
            } else {
                toast(f.getName() + "\n" + (f.length()/1024) +
                      " KB\nஇந்த type அடுத்து வரும்");
                inViewer = false;
            }
        } catch (Exception e) {
            toast("Open ஆகல: " + e.getMessage());
            inViewer = false;
        }
    }

    void newFolder() {
        EditText et = new EditText(this);
        et.setHint("Folder பேர்");
        new AlertDialog.Builder(this)
            .setTitle("New Folder").setView(et)
            .setPositiveButton("OK", (d, i) -> {
                File f = new File(cur, et.getText().toString());
                toast(f.mkdir() ? "✅ " + f.getName() : "ஆகல");
                open(cur);
            })
            .setNegativeButton("Cancel", null).show();
    }
    void newFile() {
        EditText et = new EditText(this);
        et.setHint("File பேர், எ.கா test.txt");
        new AlertDialog.Builder(this)
            .setTitle("New File").setView(et)
            .setPositiveButton("OK", (d, i) -> {
                try {
                    File f = new File(cur, et.getText().toString());
                    toast(f.createNewFile() ? "✅ " + f.getName() : "ஆகல, ஏற்கனவே இருக்கு");
                } catch (Exception e) { toast("ஆகல: " + e.getMessage()); }
                open(cur);
            })
            .setNegativeButton("Cancel", null).show();
    }
    void goBack() {
        File sd = Environment.getExternalStorageDirectory();
        if (cur == null || cur.equals(sd)) showHome();
        else open(cur.getParentFile());
    }

        long lastBack;

    @Override
    public void onBackPressed() {
                if (inViewer) {
                  getWindow().clearFlags(
                android.view.WindowManager
                .LayoutParams.FLAG_FULLSCREEN);
            getWindow().getDecorView()
                .setSystemUiVisibility(0);
            inViewer = false;
            if (cur != null) open(cur);
            else showHome();
                }
        else if (inFolder) goBack();
        else {
            long now = System.currentTimeMillis();
            if (now - lastBack < 2000) super.onBackPressed();
            else {
                lastBack = now;
                showHome();
                toast("🏠 Home, வெளிய போக மறுபடி Back");
            }
        }
    }
        static android.graphics.Bitmap heartCache;
    android.graphics.Bitmap heartBitmap() {
        if (heartCache != null) return heartCache;
        android.graphics.BitmapFactory.Options o =
            new android.graphics.BitmapFactory.Options();
        o.inSampleSize = 8;
        android.graphics.Bitmap b =
            android.graphics.BitmapFactory.decodeResource(
                getResources(), R.drawable.heart, o);
        b = android.graphics.Bitmap.createScaledBitmap(
            b, 200, 200, true);
        b = b.copy(android.graphics.Bitmap.Config.ARGB_8888, true);
        for (int y = 0; y < b.getHeight(); y++)
            for (int x = 0; x < b.getWidth(); x++) {
                int p = b.getPixel(x, y);
                if (android.graphics.Color.red(p) > 235 &&
                    android.graphics.Color.green(p) > 235 &&
                    android.graphics.Color.blue(p) > 235)
                    b.setPixel(x, y, 0x00000000);
            }
        heartCache = b;
        return b;
    }
void receiveFile() {
    new Thread(() -> {
        try {
            java.net.ServerSocket ss = new java.net.ServerSocket(9000);
            runOnUiThread(() -> toast("📥 Receive ready... Hotspot IP: 192.168.43.1"));
            java.net.Socket s = ss.accept();
            java.io.DataInputStream in =
                new java.io.DataInputStream(s.getInputStream());
            String name = in.readUTF();
            long len = in.readLong();
            File dir = new File("/sdcard/Download/ShareMeReceive");
            dir.mkdirs();
            java.io.FileOutputStream out =
                new java.io.FileOutputStream(new File(dir, name));
            byte[] buf = new byte[65536];
            long done = 0;
            int n;
            while (done < len && (n = in.read(buf, 0,
                    (int) Math.min(buf.length, len - done))) > 0) {
                out.write(buf, 0, n);
                done += n;
            }
            out.close(); s.close(); ss.close();
            runOnUiThread(() -> toast("✅ வந்திடுச்சு: " + name));
        } catch (Exception e) {
            runOnUiThread(() -> toast("Receive ஆகல: " + e.getMessage()));
        }
    }).start();
}
void sendFile(File f) {
    android.widget.EditText ipBox = new android.widget.EditText(this);
    ipBox.setText("192.168.43.1");
    new AlertDialog.Builder(this)
        .setTitle("📤 Send: " + f.getName())
        .setMessage("வாங்குற phone-ஓட IP:")
        .setView(ipBox)
        .setPositiveButton("Send", (d, w) -> {
            String ip = ipBox.getText().toString().trim();
            new Thread(() -> {
                try {
                    java.net.Socket s = new java.net.Socket(ip, 9000);
                    java.io.DataOutputStream out =
                        new java.io.DataOutputStream(s.getOutputStream());
                    out.writeUTF(f.getName());
                    out.writeLong(f.length());
                    java.io.FileInputStream in =
                        new java.io.FileInputStream(f);
                    byte[] buf = new byte[65536];
                    int n;
                    while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                    out.flush();
                    in.close(); out.close(); s.close();
                    runOnUiThread(() -> toast("✅ அனுப்பியாச்சு: " + f.getName()));
                } catch (Exception e) {
                    runOnUiThread(() -> toast("Send ஆகல: " + e.getMessage()));
                }
            }).start();
        })
        .setNegativeButton("Cancel", null)
        .show();
}
    void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
    }
    android.graphics.Bitmap shortcutIcon(String n){
 android.graphics.Bitmap b=android.graphics.Bitmap.createBitmap(192,192,android.graphics.Bitmap.Config.ARGB_8888);
 android.graphics.Canvas c=new android.graphics.Canvas(b);
 android.graphics.Paint p=new android.graphics.Paint(1);
 p.setColor(0xFF222222);
 c.drawRect(0,0,192,192,p);
 p.setColor(0xFFFFFFFF);
 p.setTextAlign(android.graphics.Paint.Align.CENTER);
 p.setTextSize(26);
 c.drawText(n.length()>11?n.substring(0,11):n,96,90,p);
 if(n.length()>11)c.drawText(n.substring(11,Math.min(22,n.length())),96,125,p);
 return b;
}
static java.util.HashMap<String,android.graphics.Bitmap>
    thumbCache = new java.util.HashMap<>();
android.graphics.Bitmap thumb(File f) {
    android.graphics.Bitmap b = thumbCache.get(f.getPath());
    if (b != null) return b;
    b = thumbReal(f);
    if (b != null) thumbCache.put(f.getPath(), b);
    return b;
}
android.graphics.Bitmap thumbReal(File f) {
    try {
        String n = f.getName().toLowerCase();
        if (f.isDirectory()) return emoji("📁");
        if (n.endsWith(".jpg") || n.endsWith(".jpeg")
                || n.endsWith(".png") || n.endsWith(".webp")) {
            android.graphics.BitmapFactory.Options o =
                new android.graphics.BitmapFactory.Options();
            o.inSampleSize = 8;
            return android.graphics.BitmapFactory
                .decodeFile(f.getPath(), o);
        }
        if (n.endsWith(".mp4") || n.endsWith(".mkv")
                || n.endsWith(".3gp") || n.endsWith(".webm")) {
            android.media.MediaMetadataRetriever r =
                new android.media.MediaMetadataRetriever();
            r.setDataSource(f.getPath());
            android.graphics.Bitmap b =
                r.getFrameAtTime(1000000);
            r.release();
                      if (b == null) return emoji("🎬");
            return android.graphics.Bitmap
                .createScaledBitmap(b, 240, 160, true);
        }
        if (n.endsWith(".pdf")) {
            android.os.ParcelFileDescriptor fd =
                android.os.ParcelFileDescriptor.open(f,
                android.os.ParcelFileDescriptor.MODE_READ_ONLY);
            android.graphics.pdf.PdfRenderer pr =
                new android.graphics.pdf.PdfRenderer(fd);
            android.graphics.pdf.PdfRenderer.Page pg =
                pr.openPage(0);
            android.graphics.Bitmap b =
                android.graphics.Bitmap.createBitmap(140, 180,
                android.graphics.Bitmap.Config.ARGB_8888);
            b.eraseColor(0xFFFFFFFF);
            pg.render(b, null, null,
                android.graphics.pdf.PdfRenderer.Page
                .RENDER_MODE_FOR_DISPLAY);
            pg.close(); pr.close(); fd.close();
            return b;
        }
        if (n.endsWith(".apk")) {
            android.content.pm.PackageInfo pi =
                getPackageManager().getPackageArchiveInfo(
                f.getPath(), 0);
            if (pi != null) {
                pi.applicationInfo.sourceDir = f.getPath();
                pi.applicationInfo.publicSourceDir = f.getPath();
                android.graphics.drawable.Drawable d =
                    pi.applicationInfo.loadIcon(getPackageManager());
                android.graphics.Bitmap b =
                    android.graphics.Bitmap.createBitmap(140, 140,
                    android.graphics.Bitmap.Config.ARGB_8888);
                android.graphics.Canvas c =
                    new android.graphics.Canvas(b);
                d.setBounds(0, 0, 140, 140);
                d.draw(c);
                return b;
            }
        }
        if (n.endsWith(".mp3") || n.endsWith(".m4a")
                || n.endsWith(".wav")) return emoji("🎵");
        if (n.endsWith(".zip") || n.endsWith(".rar"))
            return emoji("📦");
        if (n.endsWith(".txt") || n.endsWith(".java"))
            return emoji("📝");
    } catch (Exception e) {}
    return emoji("📄");
}
android.graphics.Bitmap emoji(String s) {
    android.graphics.Bitmap b =
        android.graphics.Bitmap.createBitmap(140, 140,
        android.graphics.Bitmap.Config.ARGB_8888);
    android.graphics.Canvas c = new android.graphics.Canvas(b);
    android.graphics.Paint p = new android.graphics.Paint();
    p.setTextSize(90);
    p.setTextAlign(android.graphics.Paint.Align.CENTER);
    c.drawText(s, 70, 105, p);
    return b;

}    boolean smOn = false;
    String smCode = "";
    java.net.ServerSocket smServer;

    void shareMeReceive() {
        smCode = "" + (100000 + new java.util.Random().nextInt(900000));
        smOn = true;
        new AlertDialog.Builder(this)
            .setTitle("📥 ShareMe Receive")
            .setMessage("Device: " + Build.MODEL + "\n\nPassword: " + smCode + "\n\nSender phone-ல இந்த password போட சொல்லுங்க.\nரெண்டு phone-ம் ஒரே Hotspot / WiFi-ல இருக்கணும்.")
            .setPositiveButton("Hotspot Settings", (d, i) -> openHotspot())
            .setNegativeButton("Stop", (d, i) -> {
                smOn = false;
                try { if (smServer != null) smServer.close(); } catch (Exception e) {}
            }).show();
        new Thread(() -> {
            try {
                java.net.DatagramSocket udp = new java.net.DatagramSocket();
                udp.setBroadcast(true);
                byte[] msg = ("VENKAT|" + Build.MODEL).getBytes("UTF-8");
                while (smOn) {
                    udp.send(new java.net.DatagramPacket(msg, msg.length,
                        java.net.InetAddress.getByName("255.255.255.255"), 9101));
                    Thread.sleep(1000);
                }
                udp.close();
            } catch (Exception e) {}
        }).start();
        new Thread(() -> {
            try {
                smServer = new java.net.ServerSocket(9100);
                while (smOn) {
                    java.net.Socket s = smServer.accept();
                    java.io.DataInputStream in = new java.io.DataInputStream(s.getInputStream());
                    java.io.DataOutputStream out = new java.io.DataOutputStream(s.getOutputStream());
                    if (!smCode.equals(in.readUTF())) {
                        out.writeUTF("NO"); out.flush(); s.close();
                        runOnUiThread(() -> toast("❌ தப்பான password வந்தது"));
                        continue;
                    }
                    out.writeUTF("OK"); out.flush();
                    int count = in.readInt();
                    for (int k = 0; k < count; k++) {
                        String name = new File(in.readUTF()).getName();
                        long len = in.readLong(), done = 0;
                        long start = System.currentTimeMillis();
                        runOnUiThread(() -> startProg("Receiving: " + name));
                        File dir = new File("/sdcard/Download/ShareMeReceive"); dir.mkdirs();
                        java.io.FileOutputStream fo = new java.io.FileOutputStream(new File(dir, name));
                        byte[] buf = new byte[65536]; int n;
                        while (done < len && (n = in.read(buf, 0, (int) Math.min(buf.length, len - done))) > 0) {
                            fo.write(buf, 0, n); done += n;
                            updateProg(name, done, len, start);
                        }
                        fo.close();
                    }
                    s.close(); smOn = false; endProg();
                    runOnUiThread(() -> { toast("✅ எல்லாம் வந்திடுச்சு"); open(cur); });
                }
            } catch (Exception e) {
                if (smOn) runOnUiThread(() -> toast("Receive ஆகல: " + e.getMessage()));
            }
        }).start();
    }

    void shareMeSend() {
        java.util.ArrayList<File> files = new java.util.ArrayList<>();
        for (String p : marked) { File f = new File(p); if (f.isFile()) files.add(f); }
        if (files.isEmpty()) { toast("முதல்ல ❤️ mark பண்ணுங்க மேதாவி"); return; }
        java.util.ArrayList<String> names = new java.util.ArrayList<>();
        java.util.ArrayList<String> ips = new java.util.ArrayList<>();
        ArrayAdapter<String> ad = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, names);
        AlertDialog dlg = new AlertDialog.Builder(this)
            .setTitle("📤 ShareMe Send - Searching 25s...")
            .setAdapter(ad, (d, i) -> smAskPassword(ips.get(i), names.get(i), files))
            .setNegativeButton("Cancel", null).show();
        new Thread(() -> {
            try {
                java.net.DatagramSocket udp = new java.net.DatagramSocket(9101);
                udp.setSoTimeout(1000);
                long end = System.currentTimeMillis() + 25000;
                while (System.currentTimeMillis() < end && dlg.isShowing()) {
                    long left = (end - System.currentTimeMillis()) / 1000;
                    runOnUiThread(() -> dlg.setTitle("📤 ShareMe Send - Searching " + left + "s..."));
                    try {
                        byte[] buf = new byte[256];
                        java.net.DatagramPacket pk = new java.net.DatagramPacket(buf, buf.length);
                        udp.receive(pk);
                        String m = new String(pk.getData(), 0, pk.getLength(), "UTF-8");
                        String ip = pk.getAddress().getHostAddress();
                        if (m.startsWith("VENKAT|") && !ips.contains(ip)) {
                            ips.add(ip); names.add("📱 " + m.substring(7));
                            runOnUiThread(() -> ad.notifyDataSetChanged());
                        }
                    } catch (Exception e) {}
                }
                udp.close();
                if (ips.isEmpty() && dlg.isShowing())
                    runOnUiThread(() -> dlg.setTitle("📤 யாரும் கிடைக்கல, Receive ON-ஆ?"));
            } catch (Exception e) {
                runOnUiThread(() -> toast("Search ஆகல: " + e.getMessage()));
            }
        }).start();
    }

    void smAskPassword(String ip, String name, java.util.ArrayList<File> files) {
        EditText et = new EditText(this);
        et.setHint("6 இலக்க password");
        et.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        new AlertDialog.Builder(this)
            .setTitle(name)
            .setMessage(files.size() + " file அனுப்பலாமா?")
            .setView(et)
            .setPositiveButton("Connect & Send", (d, i) -> {
                String code = et.getText().toString().trim();
                new Thread(() -> {
                    try {
                        java.net.Socket s = new java.net.Socket();
                        s.connect(new java.net.InetSocketAddress(ip, 9100), 10000);
                        java.io.DataOutputStream out = new java.io.DataOutputStream(s.getOutputStream());
                        java.io.DataInputStream in = new java.io.DataInputStream(s.getInputStream());
                        out.writeUTF(code); out.flush();
                        if (!"OK".equals(in.readUTF())) {
                            s.close();
                            runOnUiThread(() -> toast("❌ Password தப்பு மேதாவி"));
                            return;
                        }
                        out.writeInt(files.size());
                        for (File f : files) {
                            out.writeUTF(f.getName());
                            out.writeLong(f.length());
                            long start = System.currentTimeMillis(), done = 0;
                            runOnUiThread(() -> startProg("Sending: " + f.getName()));
                            java.io.FileInputStream fi = new java.io.FileInputStream(f);
                            byte[] buf = new byte[65536]; int n;
                            while ((n = fi.read(buf)) > 0) {
                                out.write(buf, 0, n); done += n;
                                updateProg(f.getName(), done, f.length(), start);
                            }
                            fi.close();
                        }
                        out.flush(); out.close(); s.close(); endProg();
                        runOnUiThread(() -> toast("✅ அனுப்பியாச்சு மேதாவி"));
                    } catch (Exception e) {
                        endProg();
                        runOnUiThread(() -> toast("Send ஆகல: " + e.getMessage()));
                    }
                }).start();
            })
            .setNegativeButton("Cancel", null).show();
    }

    void topMenu() {
        String[] o = {"📤 ShareMe Send", "📥 ShareMe Receive",
                      "📁 New Folder", "📄 New File",
                      "📺 TV Remote"};
        new AlertDialog.Builder(this)
            .setTitle("⋮ Menu")
            .setItems(o, (d, i) -> {
                if (i == 0) shareMeSend();
                else if (i == 1) shareMeReceive();
                else if (i == 2) newFolder();
                else if (i == 3) newFile();
                else if (i == 4) tvRemoteScreen();
            }).show();
   }
        void tvRemoteScreen() {
        android.widget.LinearLayout main =
            new android.widget.LinearLayout(this);
        main.setOrientation(
            android.widget.LinearLayout.VERTICAL);
        main.setBackgroundColor(0xFF111111);

        android.widget.LinearLayout top =
            new android.widget.LinearLayout(this);
        String[][] tb = {{"⬅️ Back", "4"},
            {"🏠 Home", "3"}, {"⌨️ Keyboard", "0"},
            {"▶️ Play", "-1"}, {"⏸️", "-2"}};
        for (String[] b : tb) {
            Button btn = new Button(this);
            btn.setText(b[0]);
            btn.setLayoutParams(new android.widget
                .LinearLayout.LayoutParams(0, -2, 1));
            btn.setOnClickListener(v -> {
                int k = Integer.parseInt(b[1]);
                if (k > 0) castTcpCmd("KEY " + k);
                else if (k == 0) remoteKeyboard();
                else if (k == -1) remotePlay();
                else castTcpCmd("PAUSE");
            });
            top.addView(btn);
        }
        main.addView(top);

        TextView pad = new TextView(this);
        pad.setText("🖱️ MOUSE PAD\n"
            + "நகத்துங்க = cursor\nTap = click");
        pad.setGravity(android.view.Gravity.CENTER);
        pad.setTextColor(0xFFFFFFFF);
        pad.setTextSize(22);
        pad.setBackgroundColor(0xFF263238);
        pad.setLayoutParams(new android.widget
            .LinearLayout.LayoutParams(-1, 0, 1));
        final float[] last = new float[4];
        pad.setOnTouchListener((v, e) -> {
            if (e.getAction()
                    == android.view.MotionEvent.ACTION_DOWN) {
                last[0] = e.getX(); last[1] = e.getY();
                last[2] = e.getX(); last[3] = e.getY();
            } else if (e.getAction()
                    == android.view.MotionEvent.ACTION_MOVE) {
                float dx = e.getX() - last[0];
                float dy = e.getY() - last[1];
                if (Math.abs(dx) > 4 || Math.abs(dy) > 4) {
                    castTcpCmd("MOUSE " + dx + " " + dy);
                    last[0] = e.getX(); last[1] = e.getY();
                }
            } else if (e.getAction()
                    == android.view.MotionEvent.ACTION_UP) {
                if (Math.abs(e.getX() - last[2]) < 15
                        && Math.abs(e.getY() - last[3]) < 15)
                    castTcpCmd("CLICK");
            }
            return true;
        });
        main.addView(pad);

        android.widget.GridLayout joy =
            new android.widget.GridLayout(this);
        joy.setColumnCount(3);
        String[][] jb = {{"", "0"}, {"⬆️", "19"},
            {"", "0"}, {"⬅️", "21"}, {"OK", "23"},
            {"➡️", "22"}, {"", "0"}, {"⬇️", "20"},
            {"", "0"}};
        for (String[] b : jb) {
            Button btn = new Button(this);
            btn.setText(b[0]);
            btn.setTextSize(24);
            btn.setLayoutParams(new android.widget
                .GridLayout.LayoutParams(
                android.widget.GridLayout.spec(
                    android.widget.GridLayout.UNDEFINED, 1f),
                android.widget.GridLayout.spec(
                    android.widget.GridLayout.UNDEFINED, 1f)));
            int k = Integer.parseInt(b[1]);
            if (k > 0) btn.setOnClickListener(
                v -> castTcpCmd("KEY " + k));
            joy.addView(btn);
        }
        main.addView(joy);

        AlertDialog dlg = new AlertDialog.Builder(this)
            .setView(main)
            .setNegativeButton("✖️ Close", null).show();
        dlg.getWindow().setLayout(-1, -1);
    }

    void remoteKeyboard() {
        EditText et = new EditText(this);
        et.setHint("TV-ல type பண்ண வேண்டியது");
        new AlertDialog.Builder(this)
            .setTitle("⌨️ Keyboard")
            .setView(et)
            .setPositiveButton("Send", (d, i) ->
                castTcpCmd("TEXT "
                    + et.getText().toString()))
            .setNegativeButton("Cancel", null).show();
    }

    void remotePlay() {
        if (marked.isEmpty()) {
            toast("முதல்ல ❤️ mark பண்ணுங்க மேதாவி");
            return;
        }
        File f = new File(marked.iterator().next());
        castFile = f;
        startCastServer();
        castTcpCmd("PLAY http://" + castIp()
            + ":8767/video");
    }
    void castToTV(File f) {
        if (f.isDirectory()) {
            toast("Folder TV Play பண்ண முடியாது");
            return;
        }
        castFile = f;
        startCastServer();
        String ip = castIp();
        if (ip == null) {
            toast("WiFi connect பண்ணுங்க மேதாவி");
            return;
        }
        castTcpCmd("PLAY http://" + ip + ":8767/video");
        toast("📺 TV-க்கு அனுப்பியாச்சு மேதாவி");
        new AlertDialog.Builder(this)
            .setTitle("📺 " + f.getName())
            .setMessage("Mobile தான் remote மேதாவி")
            .setPositiveButton("⏸ Pause",
                (d, w) -> castTcpCmd("PAUSE"))
            .setNeutralButton("▶ Play",
                (d, w) -> castTcpCmd("RESUME"))
            .setNegativeButton("⏹ Stop",
                (d, w) -> castTcpCmd("STOP"))
            .show();
    }

    String castIp() {
        try {
            java.util.Enumeration<java.net.NetworkInterface>
                list = java.net.NetworkInterface
                    .getNetworkInterfaces();
            while (list.hasMoreElements()) {
                java.net.NetworkInterface ni =
                    list.nextElement();
                if (!ni.isUp() || ni.isLoopback())
                    continue;
                java.util.Enumeration<java.net.InetAddress>
                    addrs = ni.getInetAddresses();
                while (addrs.hasMoreElements()) {
                    java.net.InetAddress a =
                        addrs.nextElement();
                    if (a instanceof
                            java.net.Inet4Address
                            && a.isSiteLocalAddress())
                        return a.getHostAddress();
                }
            }
        } catch (Exception e) { }
        return null;
    }

    void startCastServer() {
        if (castServerOn) return;
        castServerOn = true;
        new Thread(() -> {
            try {
                java.net.ServerSocket ss =
                    new java.net.ServerSocket(8767);
                while (true) {
                    java.net.Socket s = ss.accept();
                    new Thread(() -> serveCast(s))
                        .start();
                }
            } catch (Exception e) {
                castServerOn = false;
            }
        }).start();
    }

    void serveCast(java.net.Socket s) {
        try {
            java.io.BufferedReader br =
                new java.io.BufferedReader(
                    new java.io.InputStreamReader(
                        s.getInputStream()));
            String line, range = null;
            while ((line = br.readLine()) != null
                    && !line.isEmpty()) {
                if (line.toLowerCase()
                        .startsWith("range:"))
                    range = line;
            }
            File f = castFile;
            long len = f.length();
            long start = 0, end = len - 1;
            if (range != null) {
                String r = range.substring(
                    range.indexOf('=') + 1).trim();
                String[] p = r.split("-");
                if (!p[0].isEmpty())
                    start = Long.parseLong(p[0]);
                if (p.length > 1 && !p[1].isEmpty())
                    end = Long.parseLong(p[1]);
            }
            long count = end - start + 1;
            java.io.OutputStream out =
                s.getOutputStream();
            String head = (range == null
                ? "HTTP/1.1 200 OK\r\n"
                : "HTTP/1.1 206 Partial Content\r\n")
                + "Content-Type: video/mp4\r\n"
                + "Accept-Ranges: bytes\r\n"
                + "Content-Length: " + count + "\r\n"
                + (range == null ? ""
                    : "Content-Range: bytes " + start
                        + "-" + end + "/" + len + "\r\n")
                + "\r\n";
            out.write(head.getBytes("UTF-8"));
            java.io.RandomAccessFile raf =
                new java.io.RandomAccessFile(f, "r");
            raf.seek(start);
            byte[] buf = new byte[65536];
            long left = count;
            while (left > 0) {
                int n = raf.read(buf, 0,
                    (int) Math.min(buf.length, left));
                if (n < 0) break;
                out.write(buf, 0, n);
                left -= n;
            }
            raf.close();
            out.flush();
            s.close();
        } catch (Exception e) {
            try { s.close(); } catch (Exception x) { }
        }
    }
    
    void startCastReceiver() {
        if (castReceiverOn) return;
        castReceiverOn = true;
        new Thread(() -> {
            try {
                java.net.DatagramSocket ds =
                    new java.net.DatagramSocket(8766);
                byte[] buf = new byte[4096];
                while (true) {
                    java.net.DatagramPacket p =
                        new java.net.DatagramPacket(
                            buf, buf.length);
                    ds.receive(p);
                    String msg = new String(p.getData(),
                        0, p.getLength(), "UTF-8").trim();
                    runOnUiThread(() -> {
                        if (msg.startsWith("PLAY "))
                            playRemote(msg.substring(5));
                        else if (msg.equals("PAUSE")
                                && castView != null)
                            castView.pause();
                        else if (msg.equals("RESUME")
                                && castView != null)
                            castView.start();
                        else if (msg.equals("STOP")
                                && castView != null) {
                            castView.stopPlayback();
                            showHome();
                        }
                    });
                }
            } catch (Exception e) { }
        }).start();
    }

    void playRemote(String url) {
        inViewer = true;
        castView = new VideoView(this);
        castView.setBackgroundColor(0xFF000000);
        castView.setVideoURI(Uri.parse(url));
        castView.setOnPreparedListener(mp -> {
            mp.setLooping(false);
            castView.start();
        });
        castView.setOnErrorListener((mp, a, b) -> {
            toast("TV Play ஆகல மேதாவி");
            return true;
        });
        castView.setOnClickListener(v -> {
            if (castView.isPlaying()) castView.pause();
            else castView.start();
        });
        setContentView(castView);
        getWindow().addFlags(
            android.view.WindowManager
            .LayoutParams.FLAG_KEEP_SCREEN_ON);
        toast("📺 TV Play ஆகுது மேதாவி");
    }

    void castCmd(String msg) {
        new Thread(() -> {
            try {
                java.net.DatagramSocket ds =
                    new java.net.DatagramSocket();
                ds.setBroadcast(true);
                byte[] data = msg.getBytes("UTF-8");
                ds.send(new java.net.DatagramPacket(
                    data, data.length,
                    java.net.InetAddress.getByName(
                        "255.255.255.255"), 8766));
                ds.close();
            } catch (Exception e) { }
        }).start();
    }
    void startCastTcp() {
        if (castReceiverOn) return;
        castReceiverOn = true;
        new Thread(() -> {
            try {
                java.net.DatagramSocket udp =
                    new java.net.DatagramSocket();
                udp.setBroadcast(true);
                byte[] msg = ("VENKATTV|" + Build.MODEL)
                    .getBytes("UTF-8");
                while (true) {
                    udp.send(new java.net.DatagramPacket(
                        msg, msg.length,
                        java.net.InetAddress.getByName(
                            "255.255.255.255"), 9101));
                    Thread.sleep(1000);
                }
            } catch (Exception e) { }
        }).start();
        new Thread(() -> {
            try {
                java.net.DatagramSocket udp =
                    new java.net.DatagramSocket(9101);
                byte[] buf = new byte[256];
                while (true) {
                    java.net.DatagramPacket p =
                        new java.net.DatagramPacket(
                            buf, buf.length);
                    udp.receive(p);
                    String m = new String(p.getData(),
                        0, p.getLength(), "UTF-8");
                    String ip = p.getAddress()
                        .getHostAddress();
                    if (m.startsWith("VENKATTV|")
                            && !ip.equals(castIp())
                            && !ip.equals(tvIp)) {
                        tvIp = ip;
                        runOnUiThread(() -> toast(
                            "📺 TV கிடைச்சது: " + ip));
                    }
                }
            } catch (Exception e) { }
        }).start();
        new Thread(() -> {
            try {
                java.net.ServerSocket ss =
                    new java.net.ServerSocket(8766);
                while (true) {
                    java.net.Socket s = ss.accept();
                    java.io.DataInputStream in =
                        new java.io.DataInputStream(
                            s.getInputStream());
                    String msg = in.readUTF();
                    s.close();
                    runOnUiThread(() -> handleRemote(msg));
                }
            } catch (Exception e) { }
        }).start();
    }

    void castTcpCmd(String msg) {
        if (tvIp == null) {
            toast("📺 TV கிடைக்கல மேதாவி");
            return;
        }
        new Thread(() -> {
            try {
                java.net.Socket s = new java.net.Socket();
                s.connect(new java.net.InetSocketAddress(
                    tvIp, 8766), 5000);
                java.io.DataOutputStream out =
                    new java.io.DataOutputStream(
                        s.getOutputStream());
                out.writeUTF(msg);
                out.flush();
                s.close();
            } catch (Exception e) {
                runOnUiThread(() -> toast(
                    "TV connect ஆகல: " + e.getMessage()));
            }
        }).start();
    }

    void handleRemote(String msg) {
        try {
            if (msg.startsWith("PLAY "))
                playRemote(msg.substring(5));
            else if (msg.equals("PAUSE")
                    && castView != null) castView.pause();
            else if (msg.equals("RESUME")
                    && castView != null) castView.start();
            else if (msg.equals("STOP")
                    && castView != null) {
                castView.stopPlayback(); showHome();
            }
            else if (msg.startsWith("KEY ")) {
                int k = Integer.parseInt(msg.substring(4));
                dispatchKeyEvent(new android.view.KeyEvent(
                    android.view.KeyEvent.ACTION_DOWN, k));
                dispatchKeyEvent(new android.view.KeyEvent(
                    android.view.KeyEvent.ACTION_UP, k));
            }
            else if (msg.startsWith("TEXT ")) {
                android.view.View v = getCurrentFocus();
                if (v instanceof EditText) {
                    EditText et = (EditText) v;
                    int p = et.getSelectionStart();
                    et.getText().insert(p, msg.substring(5));
                } else toast(msg.substring(5));
            }
            else if (msg.startsWith("MOUSE ")
                    || msg.equals("CLICK")) {
                android.widget.FrameLayout root =
                    (android.widget.FrameLayout)
                    getWindow().getDecorView();
                if (cursorView == null) {
                    cursorView = new TextView(this);
                    cursorView.setText("➤");
                    cursorView.setTextSize(36);
                    cursorView.setTextColor(0xFFFF0000);
                    curX = root.getWidth() / 2;
                    curY = root.getHeight() / 2;
                    root.addView(cursorView);
                }
                if (msg.startsWith("MOUSE ")) {
                    String[] a = msg.split(" ");
                    curX += Float.parseFloat(a[1]) * 2;
                    curY += Float.parseFloat(a[2]) * 2;
                    curX = Math.max(0, Math.min(curX,
                        root.getWidth() - 40));
                    curY = Math.max(0, Math.min(curY,
                        root.getHeight() - 40));
                    cursorView.setX(curX);
                    cursorView.setY(curY);
                } else {
                    long t = android.os.SystemClock
                        .uptimeMillis();
                    root.dispatchTouchEvent(
                        android.view.MotionEvent.obtain(
                        t, t, android.view.MotionEvent
                        .ACTION_DOWN, curX, curY, 0));
                    root.dispatchTouchEvent(
                        android.view.MotionEvent.obtain(
                        t, t + 50, android.view.MotionEvent
                        .ACTION_UP, curX, curY, 0));
                }
            }
        } catch (Exception e) { }
    }
}
