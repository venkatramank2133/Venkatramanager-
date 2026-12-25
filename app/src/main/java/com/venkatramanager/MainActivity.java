package com.venkatramanager;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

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

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        showHome();
    }

    void showHome() {
        FrameLayout root = new FrameLayout(this);

        ImageView img = new ImageView(this);
        img.setImageResource(R.drawable.home);
        img.setScaleType(ImageView.ScaleType.FIT_XY);
        root.addView(img, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout grid = new LinearLayout(this);
        grid.setOrientation(LinearLayout.VERTICAL);
        for (int r = 0; r < 5; r++) {
            LinearLayout row = new LinearLayout(this);
            for (int c = 0; c < 2; c++) {
                int zone = r * 2 + c;
                Button btn = new Button(this);
                btn.setText("🫀");
                btn.setTextSize(30);
                btn.setBackgroundColor(0x00000000);
                btn.setOnClickListener(v -> showTools(zone));
                row.addView(btn, new LinearLayout.LayoutParams(
                    0, -1, 1));
            }
            grid.addView(row, new LinearLayout.LayoutParams(
                -1, 0, 1));
        }
        root.addView(grid, new FrameLayout.LayoutParams(-1, -1));

        Button back = new Button(this);
        back.setText("⬅");
        back.setTextSize(20);
        back.setBackgroundColor(0x00000000);
        back.setTextColor(0xFFFFFFFF);
        back.setOnClickListener(v -> finish());
        FrameLayout.LayoutParams lp =
            new FrameLayout.LayoutParams(130, 130);
        lp.gravity = android.view.Gravity.TOP |
            android.view.Gravity.START;
        lp.setMargins(20, 40, 0, 0);
        root.addView(back, lp);

        setContentView(root);
    }

    void showTools(int zone) {
        new AlertDialog.Builder(this)
            .setTitle(title[zone])
            .setItems(tools[zone], (d, i) ->
                toast(tools[zone][i]))
            .show();
    }

    void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
    }
}
