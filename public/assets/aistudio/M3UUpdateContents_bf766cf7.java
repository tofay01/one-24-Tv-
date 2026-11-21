package com.nathnetwork.xciptv.updatecontents;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import c.f.a.g5.h;
import c.f.a.j5.l;
import com.nathnetwork.xciptv.encryption.Encrypt;
import com.nathnetwork.xciptv.util.Config;
import com.nathnetwork.xciptv.util.Methods;
import com.one2bestxui.hdiptv.R;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Scanner;
import okhttp3.HttpUrl;
import org.json.JSONArray;

/* JADX INFO: loaded from: classes.dex */
public class M3UUpdateContents extends Activity {

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public SharedPreferences f12931b;

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public c.f.a.g5.b f12932c;

    /* JADX INFO: renamed from: d, reason: collision with root package name */
    public h f12933d;

    /* JADX INFO: renamed from: e, reason: collision with root package name */
    public l f12934e;

    /* JADX INFO: renamed from: g, reason: collision with root package name */
    public Button f12936g;

    /* JADX INFO: renamed from: h, reason: collision with root package name */
    public ArrayList<HashMap<String, String>> f12937h;

    /* JADX INFO: renamed from: i, reason: collision with root package name */
    public ArrayList<HashMap<String, String>> f12938i;

    /* JADX INFO: renamed from: j, reason: collision with root package name */
    public JSONArray f12939j;
    public JSONArray k;
    public String[] l;
    public TextView n;
    public TextView o;
    public ProgressBar p;
    public SimpleDateFormat r;
    public String s;
    public boolean t;

    /* JADX INFO: renamed from: f, reason: collision with root package name */
    public Context f12935f = this;
    public int m = 1;
    public String q = "yes";

    public class a implements View.OnClickListener {
        public a() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            M3UUpdateContents.this.finish();
        }
    }

    public class b implements View.OnClickListener {

        /* JADX INFO: renamed from: b, reason: collision with root package name */
        public final /* synthetic */ AlertDialog f12941b;

        public b(AlertDialog alertDialog) {
            this.f12941b = alertDialog;
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            this.f12941b.dismiss();
            M3UUpdateContents.this.finish();
        }
    }

    public class c extends AsyncTask<Void, Void, Void> {
        public c(a aVar) {
        }

        @Override // android.os.AsyncTask
        public Void doInBackground(Void[] voidArr) {
            String strA = Encrypt.a(M3UUpdateContents.this.f12934e.f11752e);
            Log.d("XCIPTV_TAG", strA);
            try {
                URL url = new URL(strA);
                HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
                httpURLConnection.setRequestMethod("GET");
                httpURLConnection.setRequestProperty("User-Agent", Config.f12962i);
                httpURLConnection.setReadTimeout(35000);
                httpURLConnection.setConnectTimeout(40000);
                httpURLConnection.connect();
                int contentLength = httpURLConnection.getContentLength();
                InputStream inputStreamOpenStream = url.openStream();
                File file = new File("/data/data/" + Config.f12959f);
                if (!file.exists()) {
                    file.mkdir();
                }
                FileOutputStream fileOutputStream = new FileOutputStream(file + "/tv_m3u.txt");
                byte[] bArr = new byte[1024];
                long j2 = 0;
                int i2 = 0;
                while (true) {
                    int i3 = inputStreamOpenStream.read(bArr);
                    if (i3 == -1) {
                        inputStreamOpenStream.close();
                        fileOutputStream.close();
                        return null;
                    }
                    j2 += (long) i3;
                    int i4 = (((int) j2) * 100) / contentLength;
                    if (i4 % 10 == 0 && i2 != i4) {
                        i2 = i4;
                    }
                    fileOutputStream.write(bArr, 0, i3);
                }
            } catch (FileNotFoundException unused) {
                M3UUpdateContents.this.t = true;
                return null;
            } catch (MalformedURLException unused2) {
                M3UUpdateContents.this.t = true;
                return null;
            } catch (IOException unused3) {
                M3UUpdateContents.this.t = true;
                return null;
            }
        }

        /* JADX WARN: Code duplicated, block: B:31:0x013e  */
        /* JADX WARN: Code duplicated, block: B:44:0x016b  */
        @Override // android.os.AsyncTask
        public void onPostExecute(Void r14) throws Throwable {
            StringBuilder sb;
            String str;
            String str2;
            BufferedReader bufferedReader;
            super.onPostExecute(r14);
            M3UUpdateContents.this.p.setVisibility(4);
            M3UUpdateContents.this.f12933d.V();
            M3UUpdateContents m3UUpdateContents = M3UUpdateContents.this;
            m3UUpdateContents.f12938i = null;
            m3UUpdateContents.f12938i = new ArrayList<>();
            M3UUpdateContents m3UUpdateContents2 = M3UUpdateContents.this;
            m3UUpdateContents2.k = null;
            m3UUpdateContents2.k = new JSONArray();
            M3UUpdateContents m3UUpdateContents3 = M3UUpdateContents.this;
            m3UUpdateContents3.f12937h = null;
            m3UUpdateContents3.f12937h = new ArrayList<>();
            M3UUpdateContents m3UUpdateContents4 = M3UUpdateContents.this;
            m3UUpdateContents4.f12939j = null;
            m3UUpdateContents4.f12939j = new JSONArray();
            try {
                try {
                    Scanner scanner = new Scanner(new File("/data/data/" + Config.f12959f + "/tv_m3u.txt"));
                    PrintStream printStream = new PrintStream(new File("/data/data/" + Config.f12959f + "/tv_m3u2.txt"));
                    while (scanner.hasNextLine()) {
                        String strTrim = scanner.nextLine().trim();
                        if (strTrim.length() > 0) {
                            printStream.println(strTrim);
                        }
                    }
                    while (true) {
                        String line = bufferedReader.readLine();
                        if (line == null) {
                            break;
                        }
                        sb.append(line);
                        sb.append('\n');
                    }
                } catch (FileNotFoundException e2) {
                    e2.printStackTrace();
                }
                bufferedReader = new BufferedReader(new FileReader(new File("/data/data/" + Config.f12959f + "/tv_m3u2.txt")));
            } catch (IOException unused) {
                Log.d("XCIPTV_TAG", "Failed to open M3U file");
            }
            sb = new StringBuilder();
            String[] strArrSplit = sb.toString().replaceAll("\"", HttpUrl.FRAGMENT_ENCODE_SET).split("\\n#EXTINF:");
            M3UUpdateContents.this.l = new String[strArrSplit.length];
            for (int i2 = 1; i2 < strArrSplit.length; i2++) {
                M3UUpdateContents.this.m++;
                String[] strArrSplit2 = strArrSplit[i2].split("\\n");
                String str3 = strArrSplit2[0];
                Log.d("XCIPTV_TAG", String.valueOf(strArrSplit2.length));
                String[] strArrSplit3 = strArrSplit2[0].split(",");
                String str4 = strArrSplit3.length > 1 ? strArrSplit3[1] : HttpUrl.FRAGMENT_ENCODE_SET;
                if (str3.contains("tvg-logo=")) {
                    String[] strArrSplit4 = str3.split("tvg-logo=");
                    if (strArrSplit4.length > 1) {
                        str = strArrSplit4[1].split(" ")[0];
                    } else {
                        str = HttpUrl.FRAGMENT_ENCODE_SET;
                    }
                } else {
                    str = HttpUrl.FRAGMENT_ENCODE_SET;
                }
                if (str3.contains("group-title=")) {
                    String[] strArrSplit5 = str3.split("group-title=");
                    if (strArrSplit5.length > 1) {
                        String[] strArrSplit6 = strArrSplit5[1].split(",");
                        String[] strArrSplit7 = strArrSplit6[0].split("tvg-logo=");
                        str2 = strArrSplit7.length > 1 ? strArrSplit7[0] : strArrSplit6[0];
                        if (str2.equals(HttpUrl.FRAGMENT_ENCODE_SET)) {
                            str2 = "All";
                        }
                    } else {
                        str2 = HttpUrl.FRAGMENT_ENCODE_SET;
                    }
                } else {
                    str2 = "All";
                }
                HashMap<String, String> map = new HashMap<>();
                map.put("num", String.valueOf(M3UUpdateContents.this.m));
                map.put("name", str4);
                map.put("stream_type", "live");
                map.put("stream_id", String.valueOf(M3UUpdateContents.this.m));
                map.put("stream_icon", str);
                map.put("epg_channel_id", HttpUrl.FRAGMENT_ENCODE_SET);
                map.put("added", HttpUrl.FRAGMENT_ENCODE_SET);
                map.put("tv_archive", HttpUrl.FRAGMENT_ENCODE_SET);
                map.put("tv_archive_duration", HttpUrl.FRAGMENT_ENCODE_SET);
                map.put("custom_sid", HttpUrl.FRAGMENT_ENCODE_SET);
                map.put("category_id", str2);
                map.put("type", "live");
                if (strArrSplit2.length > 1) {
                    map.put("direct_source", strArrSplit2[1]);
                } else {
                    map.put("direct_source", "nolink");
                }
                M3UUpdateContents.this.f12937h.add(map);
                if (!Arrays.asList(M3UUpdateContents.this.l).contains(str2)) {
                    HashMap<String, String> mapY = c.a.a.a.a.y("category_id", str2, "category_name", str2);
                    mapY.put("parent_id", "0");
                    M3UUpdateContents.this.f12938i.add(mapY);
                }
                M3UUpdateContents.this.l[i2] = str2;
            }
            M3UUpdateContents.this.k = new JSONArray((Collection) M3UUpdateContents.this.f12938i);
            M3UUpdateContents m3UUpdateContents5 = M3UUpdateContents.this;
            m3UUpdateContents5.f12933d.I(m3UUpdateContents5.k);
            M3UUpdateContents.this.f12939j = new JSONArray((Collection) M3UUpdateContents.this.f12937h);
            if (M3UUpdateContents.this.f12939j.length() > 0) {
                M3UUpdateContents m3UUpdateContents6 = M3UUpdateContents.this;
                m3UUpdateContents6.f12933d.l(m3UUpdateContents6.f12939j);
            }
            c.a.a.a.a.B(M3UUpdateContents.this.f12935f, R.string.xc_completed, new StringBuilder(), "!", M3UUpdateContents.this.o);
            M3UUpdateContents.this.r = new SimpleDateFormat("MM/dd/yyyy HH:mm:ss");
            M3UUpdateContents m3UUpdateContents7 = M3UUpdateContents.this;
            m3UUpdateContents7.s = c.a.a.a.a.p(m3UUpdateContents7.r);
            SharedPreferences.Editor editorEdit = M3UUpdateContents.this.f12931b.edit();
            editorEdit.putString("tvvodseries_dl_time", M3UUpdateContents.this.s);
            editorEdit.putString("epg_dl_time", M3UUpdateContents.this.s);
            if (!M3UUpdateContents.this.f12931b.contains("epg_manual_download")) {
                editorEdit.putString("epg_manual_download", M3UUpdateContents.this.s);
            }
            editorEdit.apply();
            editorEdit.commit();
            M3UUpdateContents.this.f12936g.setText("Close");
            M3UUpdateContents.this.f12936g.setEnabled(true);
            M3UUpdateContents m3UUpdateContents8 = M3UUpdateContents.this;
            m3UUpdateContents8.q = "yes";
            Config.p = 0;
            m3UUpdateContents8.finish();
            Log.d("XCIPTV_TAG", "processPorgrammeData Completed1 -- Updatecontents");
        }

        @Override // android.os.AsyncTask
        public void onPreExecute() {
            super.onPreExecute();
            M3UUpdateContents m3UUpdateContents = M3UUpdateContents.this;
            m3UUpdateContents.o.setText(m3UUpdateContents.f12935f.getString(R.string.xc_now_updating_tv_guide));
        }
    }

    public M3UUpdateContents() {
        new ArrayList();
        new ArrayList();
        new ArrayList();
        new ArrayList();
        new ArrayList();
        new ArrayList();
    }

    public final void a(String str) {
        View viewInflate = LayoutInflater.from(this.f12935f).inflate(R.layout.xcip_dialog_single_btn, (ViewGroup) null);
        AlertDialog alertDialogCreate = new AlertDialog.Builder(this.f12935f).create();
        ((TextView) c.a.a.a.a.x(alertDialogCreate.getWindow(), new ColorDrawable(Color.parseColor("#99000000")), alertDialogCreate, viewInflate, R.id.txt_title_xd)).setText(str);
        Button button = (Button) viewInflate.findViewById(R.id.button_yes);
        button.setText(this.f12935f.getString(R.string.xc_ok));
        button.setOnClickListener(new b(alertDialogCreate));
        alertDialogCreate.show();
    }

    @Override // android.app.Activity
    public void onBackPressed() {
        if (this.q.equals("yes")) {
            Config.p = 0;
            finish();
        }
    }

    @Override // android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.activity_update_m3u_contents);
        this.f12931b = this.f12935f.getSharedPreferences(Config.f12959f, 0);
        this.f12932c = new c.f.a.g5.b(this.f12935f);
        this.f12933d = new h(this.f12935f);
        new c.f.a.g5.c(this.f12935f);
        this.f12934e = this.f12932c.U(Config.y);
        this.n = (TextView) findViewById(R.id.txt_tv_status);
        this.o = (TextView) findViewById(R.id.txt_info);
        this.f12936g = (Button) findViewById(R.id.btn_cancel);
        ProgressBar progressBar = (ProgressBar) findViewById(R.id.progressBar);
        this.p = progressBar;
        progressBar.setVisibility(8);
        if (Methods.b0(this.f12935f)) {
            this.q = "no";
            this.f12936g.setEnabled(false);
            this.f12936g.setText(this.f12935f.getString(R.string.xc_please_wait));
            this.p.setVisibility(0);
            if (Config.p == 0) {
                SharedPreferences.Editor editorEdit = this.f12931b.edit();
                if (this.f12931b.contains("tvvodseries_dl_time")) {
                    editorEdit.remove("tvvodseries_dl_time").commit();
                }
                if (this.f12931b.contains("epg_dl_time")) {
                    editorEdit.remove("epg_dl_time").commit();
                }
                editorEdit.apply();
                Config.p = 1;
                new c(null).execute(new Void[0]);
            } else {
                a(this.f12935f.getString(R.string.xc_another_process_running));
            }
        } else {
            a("Please check your internet connection.");
            this.f12936g.setEnabled(true);
            this.f12936g.setText(this.f12935f.getString(R.string.xc_close));
        }
        this.f12936g.setOnClickListener(new a());
    }
}
