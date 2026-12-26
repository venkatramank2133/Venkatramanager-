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
         "This PC","Storage Size","Clean Junk","Big Files","Duplicate"},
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

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        askPermission();
        showHome();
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
                              .apply();
                        } else showTools(z);
                    }
                    return true;
                }
            });
            root.addView(btn);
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
        lp.setMargins(20, 40, 0, 0);
        root.addView(back, lp);
        setContentView(root);
    }

    void showTools(int zone) {
        new AlertDialog.Builder(this)
            .setTitle(title[zone])
            .setItems(tools[zone], (d, i) -> tool(zone, i))
            .show();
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
        else if (zone == 5 && i == 9) showHome();
        else if (zone == 9 && i == 8) finish();
        else if (zone == 9 && i == 9) toast("VenkatraManager 1.0");
        else toast(tools[zone][i] + " - அடுத்து வரும்");
    }
    void storage(int i) {
        File sd = Environment.getExternalStorageDirectory();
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

    void showFiles(String t, List<File> list) {
        if (list.isEmpty()) { toast(t + " இல்ல"); return; }
        int max = Math.min(list.size(), 50);
        String[] n = new String[max];
        for (int k = 0; k < max; k++)
            n[k] = list.get(k).getName() + "  " +
                   (list.get(k).length()/1024/1024) + " MB";
        new AlertDialog.Builder(this)
            .setTitle(t)
            .setItems(n, (d, k) -> open(list.get(k).getParentFile()))
            .show();
    }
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
        top.addView(path);
        Button nf = new Button(this);
        nf.setText("➕📁");
        nf.setOnClickListener(v -> newFolder());
        top.addView(nf);
                Button paste = new Button(this);
        paste.setText("📋");
        paste.setOnClickListener(v -> pasteFile());
        top.addView(paste);

        Button heart = new Button(this);
        heart.setText(selectMode ? "❤️✓" : "🤍");
        heart.setOnClickListener(v -> {
            if (!selectMode) {
                selectMode = true;
                toast("🤍 Mark பண்ணுங்க, முடிஞ்சதும் ❤️ தொடுங்க");
                open(cur);
            } else heartMenu();
        });
        top.addView(heart);
        root.addView(top);

        File[] arr = dir.listFiles();
        List<File> list = new ArrayList<>();
        if (arr != null) list.addAll(Arrays.asList(arr));
        Collections.sort(list, (a, b) -> {
            if (a.isDirectory() != b.isDirectory())
                return a.isDirectory() ? -1 : 1;
            return a.getName().compareToIgnoreCase(b.getName());
        });
        List<String> names = new ArrayList<>();
        for (File f : list)
            names.add((f.isDirectory() ? "📁 " : "📄 ") + f.getName());
        ListView lv = new ListView(this);
        lv.setAdapter(new ArrayAdapter<>(this,
            android.R.layout.simple_list_item_1, names));
        lv.setOnItemClickListener((p, v, pos, id) -> {
            File f = list.get(pos);
            if (f.isDirectory()) open(f);
            else openFile(f);
        });
        root.addView(lv);
        setContentView(root);
    }

    void openFile(File f) {
        inViewer = true;
        String n = f.getName().toLowerCase();
        try {
            if (n.endsWith(".jpg") || n.endsWith(".jpeg") ||
                n.endsWith(".png") || n.endsWith(".webp")) {
                ImageView iv = new ImageView(this);
                iv.setImageURI(Uri.fromFile(f));
                iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
                iv.setBackgroundColor(0xFF000000);
                setContentView(iv);
            } else if (n.endsWith(".mp4") || n.endsWith(".mkv") ||
                       n.endsWith(".3gp")) {
                VideoView vv = new VideoView(this);
                vv.setVideoURI(Uri.fromFile(f));
                MediaController mc = new MediaController(this);
                mc.setAnchorView(vv);
                vv.setMediaController(mc);
                setContentView(vv);
                vv.start();
            } else if (n.endsWith(".mp3") || n.endsWith(".wav") ||
                       n.endsWith(".m4a")) {
                if (player != null) player.release();
                player = MediaPlayer.create(this, Uri.fromFile(f));
                player.start();
                toast("▶ " + f.getName());
                inViewer = false;
            } else if (n.endsWith(".txt")) {
                StringBuilder sb = new StringBuilder();
                BufferedReader br = new BufferedReader(
                    new FileReader(f));
                String line;
                while ((line = br.readLine()) != null)
                    sb.append(line).append("\n");
                br.close();
                TextView tv = new TextView(this);
                tv.setText(sb.toString());
                tv.setPadding(30, 30, 30, 30);
                ScrollView sv = new ScrollView(this);
                sv.addView(tv);
                setContentView(sv);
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

    void goBack() {
        File sd = Environment.getExternalStorageDirectory();
        if (cur == null || cur.equals(sd)) showHome();
        else open(cur.getParentFile());
    }

    @Override
    public void onBackPressed() {
        if (inViewer) open(cur);
        else if (inFolder) goBack();
        else super.onBackPressed();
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
    void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
    }
}

