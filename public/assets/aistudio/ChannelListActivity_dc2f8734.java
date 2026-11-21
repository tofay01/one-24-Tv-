package com.nathnetwork.xciptv;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.database.Cursor;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.GridView;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import c.e.b.c.i.a.e0;
import c.f.a.f0;
import c.f.a.g0;
import c.f.a.h0;
import c.f.a.i0;
import c.f.a.j0;
import c.f.a.k0;
import c.f.a.l0;
import c.f.a.m0;
import c.f.a.n0;
import com.nathnetwork.xciptv.util.Config;
import com.nathnetwork.xciptv.util.Methods;
import com.one2bestxui.hdiptv.R;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import okhttp3.HttpUrl;
import org.json.JSONArray;
import org.json.JSONException;

/* JADX INFO: loaded from: classes.dex */
public class ChannelListActivity extends Activity {
    public static GridView K;
    public static ListView L;
    public static ArrayList<HashMap<String, String>> i0;
    public static m0 j0;
    public static int k0;
    public static int l0;
    public static float m0;
    public static EditText n0;
    public FrameLayout A;
    public Thread G;
    public FrameLayout I;

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public SharedPreferences f12394c;

    /* JADX INFO: renamed from: d, reason: collision with root package name */
    public ProgressBar f12395d;

    /* JADX INFO: renamed from: e, reason: collision with root package name */
    public TextView f12396e;

    /* JADX INFO: renamed from: f, reason: collision with root package name */
    public TextView f12397f;

    /* JADX INFO: renamed from: g, reason: collision with root package name */
    public TextView f12398g;

    /* JADX INFO: renamed from: h, reason: collision with root package name */
    public FrameLayout f12399h;

    /* JADX INFO: renamed from: i, reason: collision with root package name */
    public FrameLayout f12400i;
    public ArrayList<HashMap<String, String>> k;
    public ArrayList<HashMap<String, String>> m;
    public ArrayList<HashMap<String, String>> n;
    public ArrayList<HashMap<String, String>> o;
    public l0 p;
    public n0 q;
    public c.f.a.g5.b r;
    public c.f.a.g5.h s;
    public c.f.a.g5.e t;
    public c.f.a.j5.l u;
    public ImageButton v;
    public ImageButton w;
    public ImageButton x;
    public ImageButton y;
    public ImageButton z;
    public static ArrayList<c.f.a.j5.b> M = new ArrayList<>();
    public static String N = "name";
    public static String O = "stream_id";
    public static String P = "stream_icon";
    public static String Q = "direct_source";
    public static String R = "tv_archive_duration";
    public static String S = "name";
    public static String T = "stream_id";
    public static String U = "stream_icon";
    public static String V = "container_extension";
    public static String W = "direct_source";
    public static String X = "name";
    public static String Y = "series_id";
    public static String Z = "cover";
    public static String a0 = "plot";
    public static String b0 = "cast";
    public static String c0 = "director";
    public static String d0 = "genre";
    public static String e0 = "releaseDate";
    public static String f0 = "rating";
    public static String g0 = "youtube_trailer";
    public static String h0 = "episode_run_time";
    public static String o0 = "default";
    public static boolean p0 = false;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public Context f12393b = this;

    /* JADX INFO: renamed from: j, reason: collision with root package name */
    public ArrayList<c.f.a.j5.a> f12401j = new ArrayList<>();
    public ArrayList<c.f.a.j5.j> l = new ArrayList<>();
    public String B = "no";
    public String C = HttpUrl.FRAGMENT_ENCODE_SET;
    public String D = "no";
    public String E = "0";
    public String F = "0";
    public String H = "12";
    public BroadcastReceiver J = new g();

    public class a implements View.OnClickListener {
        public a() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            ChannelListActivity.n0.setText(HttpUrl.FRAGMENT_ENCODE_SET);
            ChannelListActivity.n0.requestFocus();
            ChannelListActivity.this.A.setVisibility(0);
            ((InputMethodManager) ChannelListActivity.n0.getContext().getSystemService("input_method")).showSoftInput(ChannelListActivity.n0, 1);
        }
    }

    public class b implements View.OnClickListener {
        public b() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            if (ChannelListActivity.o0.equals("default") || ChannelListActivity.o0.equals("NEW") || ChannelListActivity.o0.equals("OLD")) {
                ChannelListActivity.o0 = "DESC";
                ChannelListActivity channelListActivity = ChannelListActivity.this;
                channelListActivity.y.setBackground(b.h.f.a.d(channelListActivity.f12393b, R.drawable.btn_sort_za));
                ChannelListActivity channelListActivity2 = ChannelListActivity.this;
                channelListActivity2.z.setBackground(channelListActivity2.f12393b.getDrawable(R.drawable.btn_sort_on));
            } else if (ChannelListActivity.o0.equals("ASC")) {
                ChannelListActivity.o0 = "DESC";
                ChannelListActivity channelListActivity3 = ChannelListActivity.this;
                channelListActivity3.y.setBackground(b.h.f.a.d(channelListActivity3.f12393b, R.drawable.btn_sort_za));
                ChannelListActivity channelListActivity4 = ChannelListActivity.this;
                channelListActivity4.z.setBackground(channelListActivity4.f12393b.getDrawable(R.drawable.btn_sort_on));
            } else if (ChannelListActivity.o0.equals("DESC")) {
                ChannelListActivity.o0 = "ASC";
                ChannelListActivity channelListActivity5 = ChannelListActivity.this;
                channelListActivity5.y.setBackground(b.h.f.a.d(channelListActivity5.f12393b, R.drawable.btn_sort_az));
                ChannelListActivity channelListActivity6 = ChannelListActivity.this;
                channelListActivity6.z.setBackground(channelListActivity6.f12393b.getDrawable(R.drawable.btn_sort_on));
            }
            ChannelListActivity.b(ChannelListActivity.this);
        }
    }

    public class c implements View.OnClickListener {
        public c() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            if (ChannelListActivity.o0.equals("default") || ChannelListActivity.o0.equals("DESC") || ChannelListActivity.o0.equals("ASC")) {
                ChannelListActivity.o0 = "NEW";
                ChannelListActivity channelListActivity = ChannelListActivity.this;
                channelListActivity.z.setBackground(b.h.f.a.d(channelListActivity.f12393b, R.drawable.btn_sort_no));
                ChannelListActivity channelListActivity2 = ChannelListActivity.this;
                channelListActivity2.y.setBackground(channelListActivity2.f12393b.getDrawable(R.drawable.btn_sort_az));
            } else if (ChannelListActivity.o0.equals("NEW")) {
                ChannelListActivity.o0 = "OLD";
                ChannelListActivity channelListActivity3 = ChannelListActivity.this;
                channelListActivity3.z.setBackground(b.h.f.a.d(channelListActivity3.f12393b, R.drawable.btn_sort_on));
                ChannelListActivity channelListActivity4 = ChannelListActivity.this;
                channelListActivity4.y.setBackground(channelListActivity4.f12393b.getDrawable(R.drawable.btn_sort_az));
            } else if (ChannelListActivity.o0.equals("OLD")) {
                ChannelListActivity.o0 = "NEW";
                ChannelListActivity channelListActivity5 = ChannelListActivity.this;
                channelListActivity5.z.setBackground(b.h.f.a.d(channelListActivity5.f12393b, R.drawable.btn_sort_no));
                ChannelListActivity channelListActivity6 = ChannelListActivity.this;
                channelListActivity6.y.setBackground(channelListActivity6.f12393b.getDrawable(R.drawable.btn_sort_az));
            }
            ChannelListActivity.b(ChannelListActivity.this);
        }
    }

    public class d implements View.OnClickListener {
        public d() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            ChannelListActivity.n0.setText(HttpUrl.FRAGMENT_ENCODE_SET);
            ChannelListActivity.this.A.setVisibility(8);
            ((InputMethodManager) ChannelListActivity.this.f12393b.getSystemService("input_method")).hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }

    public class e implements View.OnClickListener {
        public e() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            if (c.a.a.a.a.N(ChannelListActivity.n0)) {
                ChannelListActivity.n0.setError(ChannelListActivity.this.f12393b.getString(R.string.xc_search_empty));
                return;
            }
            ((InputMethodManager) ChannelListActivity.this.getSystemService("input_method")).hideSoftInputFromWindow(ChannelListActivity.n0.getWindowToken(), 0);
            ChannelListActivity.this.B = "yes";
            if (Config.f12963j.equals("TV")) {
                ChannelListActivity.this.new n().execute(new Void[0]);
            } else if (Config.f12963j.equals("FAV")) {
                ChannelListActivity.this.new n().execute(new Void[0]);
            } else if (Config.f12963j.equals("CATCHUP") || Config.f12963j.equals("RADIO")) {
                ChannelListActivity.this.new n().execute(new Void[0]);
            } else if (Config.f12963j.equals("VOD")) {
                ChannelListActivity.this.new p(null).execute(new Void[0]);
            } else if (Config.f12963j.equals("SERIES")) {
                ChannelListActivity.this.new l(null).execute(new Void[0]);
            }
            ChannelListActivity.this.A.setVisibility(8);
        }
    }

    public class f implements TextView.OnEditorActionListener {
        public f() {
        }

        @Override // android.widget.TextView.OnEditorActionListener
        public boolean onEditorAction(TextView textView, int i2, KeyEvent keyEvent) {
            if (i2 != 3) {
                return false;
            }
            if (c.a.a.a.a.N(ChannelListActivity.n0)) {
                ChannelListActivity.n0.setError(ChannelListActivity.this.f12393b.getString(R.string.xc_search_empty));
            } else {
                ((InputMethodManager) ChannelListActivity.this.getSystemService("input_method")).hideSoftInputFromWindow(ChannelListActivity.n0.getWindowToken(), 0);
                ChannelListActivity.this.B = "yes";
                if (Config.f12963j.equals("TV") || Config.f12963j.equals("FAV")) {
                    ChannelListActivity.this.new n().execute(new Void[0]);
                } else if (Config.f12963j.equals("VOD")) {
                    ChannelListActivity.this.new p(null).execute(new Void[0]);
                } else if (Config.f12963j.equals("SERIES")) {
                    ChannelListActivity.this.new l(null).execute(new Void[0]);
                }
                ChannelListActivity.this.A.setVisibility(8);
            }
            return true;
        }
    }

    public class g extends BroadcastReceiver {

        public class a implements Runnable {

            /* JADX INFO: renamed from: b, reason: collision with root package name */
            public final /* synthetic */ Intent f12407b;

            public a(Intent intent) {
                this.f12407b = intent;
            }

            @Override // java.lang.Runnable
            public void run() {
                if (this.f12407b.hasExtra("commandText")) {
                    ChannelListActivity.c(ChannelListActivity.this, this.f12407b.getStringExtra("commandText"));
                }
            }
        }

        public g() {
        }

        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            ChannelListActivity.this.runOnUiThread(new a(intent));
        }
    }

    public class h extends AsyncTask<Void, Void, Void> {
        public h(a aVar) {
        }

        @Override // android.os.AsyncTask
        public Void doInBackground(Void[] voidArr) {
            ArrayList<HashMap<String, String>> arrayList;
            ChannelListActivity.this.n = new ArrayList<>();
            ChannelListActivity.this.n.clear();
            ChannelListActivity channelListActivity = ChannelListActivity.this;
            Context context = channelListActivity.f12393b;
            String str = ChannelListActivity.o0;
            c.f.a.g5.h hVar = new c.f.a.g5.h(context);
            c.f.a.g5.e eVar = new c.f.a.g5.e(context);
            ArrayList<HashMap<String, String>> arrayList2 = new ArrayList<>();
            new ArrayList().clear();
            ArrayList<c.f.a.j5.k> arrayListD0 = hVar.d0(str, Config.z);
            int i2 = 0;
            while (i2 < arrayListD0.size()) {
                ChannelListActivity channelListActivity2 = channelListActivity;
                ArrayList<HashMap<String, String>> arrayList3 = arrayList2;
                if (!Config.m.equals("locked")) {
                    HashMap<String, String> map = new HashMap<>();
                    map.put("num", arrayListD0.get(i2).a);
                    map.put("name", arrayListD0.get(i2).f11740b);
                    map.put("series_id", arrayListD0.get(i2).f11741c);
                    map.put("cover", arrayListD0.get(i2).f11742d);
                    map.put("plot", arrayListD0.get(i2).f11743e);
                    map.put("cast", arrayListD0.get(i2).f11744f);
                    map.put("director", arrayListD0.get(i2).f11745g);
                    map.put("genre", arrayListD0.get(i2).f11746h);
                    map.put("releaseDate", arrayListD0.get(i2).f11747i);
                    map.put("last_modified", arrayListD0.get(i2).f11748j);
                    map.put("rating", arrayListD0.get(i2).k);
                    map.put("rating_5based", arrayListD0.get(i2).l);
                    map.put("backdrop_path", arrayListD0.get(i2).m);
                    map.put("youtube_trailer", arrayListD0.get(i2).n);
                    map.put("episode_run_time", arrayListD0.get(i2).o);
                    map.put("category_id", arrayListD0.get(i2).p);
                    arrayList = arrayList3;
                    arrayList.add(map);
                } else if (eVar.u(arrayListD0.get(i2).p, "SERIES", Config.z).equals("yes")) {
                    arrayList = arrayList3;
                } else {
                    HashMap<String, String> map2 = new HashMap<>();
                    map2.put("num", arrayListD0.get(i2).a);
                    map2.put("name", arrayListD0.get(i2).f11740b);
                    map2.put("series_id", arrayListD0.get(i2).f11741c);
                    map2.put("cover", arrayListD0.get(i2).f11742d);
                    map2.put("plot", arrayListD0.get(i2).f11743e);
                    map2.put("cast", arrayListD0.get(i2).f11744f);
                    map2.put("director", arrayListD0.get(i2).f11745g);
                    map2.put("genre", arrayListD0.get(i2).f11746h);
                    map2.put("releaseDate", arrayListD0.get(i2).f11747i);
                    map2.put("last_modified", arrayListD0.get(i2).f11748j);
                    map2.put("rating", arrayListD0.get(i2).k);
                    map2.put("rating_5based", arrayListD0.get(i2).l);
                    map2.put("backdrop_path", arrayListD0.get(i2).m);
                    map2.put("youtube_trailer", arrayListD0.get(i2).n);
                    map2.put("episode_run_time", arrayListD0.get(i2).o);
                    map2.put("category_id", arrayListD0.get(i2).p);
                    arrayList = arrayList3;
                    arrayList.add(map2);
                }
                i2++;
                channelListActivity = channelListActivity2;
                arrayList2 = arrayList;
                eVar = eVar;
            }
            channelListActivity.n = arrayList2;
            Config.N = null;
            Config.N = new JSONArray((Collection) ChannelListActivity.this.n);
            return null;
        }

        @Override // android.os.AsyncTask
        public void onCancelled() {
            ChannelListActivity.this.f12395d.setVisibility(4);
            super.onCancelled();
        }

        @Override // android.os.AsyncTask
        public void onPostExecute(Void r2) {
            super.onPostExecute(r2);
            ChannelListActivity.this.f12395d.setVisibility(4);
        }

        @Override // android.os.AsyncTask
        public void onPreExecute() {
            super.onPreExecute();
            ChannelListActivity.this.f12395d.setVisibility(0);
        }
    }

    public class i extends AsyncTask<Void, Void, Void> {
        public i(a aVar) {
        }

        @Override // android.os.AsyncTask
        public Void doInBackground(Void[] voidArr) {
            ChannelListActivity.this.n = new ArrayList<>();
            ChannelListActivity channelListActivity = ChannelListActivity.this;
            channelListActivity.n = e0.z(channelListActivity.f12393b, ChannelListActivity.o0, "TV");
            Config.N = null;
            Config.N = new JSONArray((Collection) ChannelListActivity.this.n);
            return null;
        }

        @Override // android.os.AsyncTask
        public void onCancelled() {
            ChannelListActivity.this.f12395d.setVisibility(4);
            super.onCancelled();
        }

        @Override // android.os.AsyncTask
        public void onPostExecute(Void r2) {
            super.onPostExecute(r2);
            ChannelListActivity.this.f12395d.setVisibility(4);
        }

        @Override // android.os.AsyncTask
        public void onPreExecute() {
            super.onPreExecute();
            ChannelListActivity.this.f12395d.setVisibility(0);
        }
    }

    public class j extends AsyncTask<Void, Void, Void> {
        public j(a aVar) {
        }

        @Override // android.os.AsyncTask
        public Void doInBackground(Void[] voidArr) {
            ArrayList<HashMap<String, String>> arrayList;
            ChannelListActivity.this.n = new ArrayList<>();
            ChannelListActivity.this.n.clear();
            ChannelListActivity channelListActivity = ChannelListActivity.this;
            Context context = channelListActivity.f12393b;
            String str = ChannelListActivity.o0;
            c.f.a.g5.h hVar = new c.f.a.g5.h(context);
            c.f.a.g5.e eVar = new c.f.a.g5.e(context);
            ArrayList<HashMap<String, String>> arrayList2 = new ArrayList<>();
            new ArrayList().clear();
            ArrayList<c.f.a.j5.m> arrayListI0 = hVar.i0(str, Config.z);
            int i2 = 0;
            while (i2 < arrayListI0.size()) {
                ChannelListActivity channelListActivity2 = channelListActivity;
                ArrayList<HashMap<String, String>> arrayList3 = arrayList2;
                if (!Config.m.equals("locked")) {
                    HashMap<String, String> map = new HashMap<>();
                    map.put("num", arrayListI0.get(i2).a);
                    map.put("name", arrayListI0.get(i2).f11753b);
                    map.put("stream_type", arrayListI0.get(i2).f11754c);
                    map.put("stream_id", arrayListI0.get(i2).f11755d);
                    map.put("stream_icon", arrayListI0.get(i2).f11756e);
                    map.put("rating", arrayListI0.get(i2).f11757f);
                    map.put("rating_5based", arrayListI0.get(i2).f11758g);
                    map.put("added", arrayListI0.get(i2).f11759h);
                    map.put("category_id", arrayListI0.get(i2).f11760i);
                    map.put("container_extension", arrayListI0.get(i2).f11761j);
                    map.put("custom_sid", arrayListI0.get(i2).k);
                    map.put("direct_source", arrayListI0.get(i2).l);
                    arrayList = arrayList3;
                    arrayList.add(map);
                } else if (eVar.u(arrayListI0.get(i2).f11760i, "VOD", Config.z).equals("yes")) {
                    arrayList = arrayList3;
                } else {
                    HashMap<String, String> map2 = new HashMap<>();
                    map2.put("num", arrayListI0.get(i2).a);
                    map2.put("name", arrayListI0.get(i2).f11753b);
                    map2.put("stream_type", arrayListI0.get(i2).f11754c);
                    map2.put("stream_id", arrayListI0.get(i2).f11755d);
                    map2.put("stream_icon", arrayListI0.get(i2).f11756e);
                    map2.put("rating", arrayListI0.get(i2).f11757f);
                    map2.put("rating_5based", arrayListI0.get(i2).f11758g);
                    map2.put("added", arrayListI0.get(i2).f11759h);
                    map2.put("category_id", arrayListI0.get(i2).f11760i);
                    map2.put("container_extension", arrayListI0.get(i2).f11761j);
                    map2.put("custom_sid", arrayListI0.get(i2).k);
                    map2.put("direct_source", arrayListI0.get(i2).l);
                    arrayList = arrayList3;
                    arrayList.add(map2);
                }
                i2++;
                channelListActivity = channelListActivity2;
                arrayList2 = arrayList;
                eVar = eVar;
            }
            channelListActivity.n = arrayList2;
            Config.N = null;
            Config.N = new JSONArray((Collection) ChannelListActivity.this.n);
            return null;
        }

        @Override // android.os.AsyncTask
        public void onCancelled() {
            ChannelListActivity.this.f12395d.setVisibility(4);
            super.onCancelled();
        }

        @Override // android.os.AsyncTask
        public void onPostExecute(Void r2) {
            super.onPostExecute(r2);
            ChannelListActivity.this.f12395d.setVisibility(4);
        }

        @Override // android.os.AsyncTask
        public void onPreExecute() {
            super.onPreExecute();
            ChannelListActivity.this.f12395d.setVisibility(0);
        }
    }

    public class k extends AsyncTask<Void, Void, Void> {
        public k(a aVar) {
        }

        @Override // android.os.AsyncTask
        public Void doInBackground(Void[] voidArr) {
            Context context;
            ChannelListActivity.M = ChannelListActivity.this.s.Z("SERIES");
            ChannelListActivity.this.k = new ArrayList<>();
            ChannelListActivity.this.k.clear();
            ChannelListActivity channelListActivity = ChannelListActivity.this;
            Context context2 = channelListActivity.f12393b;
            c.f.a.g5.h hVar = new c.f.a.g5.h(context2);
            c.f.a.g5.e eVar = new c.f.a.g5.e(context2);
            c.f.a.g5.c cVar = new c.f.a.g5.c(context2);
            int i2 = 0;
            SharedPreferences sharedPreferences = context2.getSharedPreferences(Config.f12959f, 0);
            String str = "No";
            if (Config.f12955b.equals("no") && !sharedPreferences.getString("filter_status", null).equals("No") && !sharedPreferences.getString("filter_status", null).equals(HttpUrl.FRAGMENT_ENCODE_SET) && !sharedPreferences.getString("filter_status", null).equals("null")) {
                str = "Yes";
            }
            new ArrayList().clear();
            ArrayList<c.f.a.j5.a> arrayListC0 = hVar.c0();
            ArrayList<HashMap<String, String>> arrayList = new ArrayList<>();
            while (i2 < arrayListC0.size()) {
                if (i2 == 0) {
                    HashMap<String, String> mapW = c.a.a.a.a.w("category_id", "99999");
                    mapW.put("category_name", context2.getString(R.string.xc_favorites));
                    mapW.put("parent_id", "0");
                    arrayList.add(mapW);
                    HashMap<String, String> map = new HashMap<>();
                    map.put("category_id", "00000");
                    map.put("category_name", context2.getString(R.string.xc_recently_added));
                    map.put("parent_id", "0");
                    arrayList.add(map);
                    HashMap<String, String> map2 = new HashMap<>();
                    map2.put("category_id", "99997");
                    map2.put("category_name", "CONTINUE WATCHING");
                    map2.put("parent_id", "0");
                    arrayList.add(map2);
                }
                if (Config.m.equals("locked")) {
                    context = context2;
                    if (!eVar.u(arrayListC0.get(i2).a, "SERIES", Config.z).equals("yes")) {
                        if (!str.equals("Yes")) {
                            HashMap<String, String> map3 = new HashMap<>();
                            map3.put("category_id", arrayListC0.get(i2).a);
                            map3.put("category_name", arrayListC0.get(i2).f11705b);
                            map3.put("parent_id", arrayListC0.get(i2).f11706c);
                            arrayList.add(map3);
                        } else if (cVar.C(arrayListC0.get(i2).f11705b, "Series").equals("yes")) {
                            HashMap<String, String> map4 = new HashMap<>();
                            map4.put("category_id", arrayListC0.get(i2).a);
                            map4.put("category_name", arrayListC0.get(i2).f11705b);
                            map4.put("parent_id", arrayListC0.get(i2).f11706c);
                            arrayList.add(map4);
                        }
                    }
                } else {
                    context = context2;
                    if (!str.equals("Yes")) {
                        HashMap<String, String> map5 = new HashMap<>();
                        map5.put("category_id", arrayListC0.get(i2).a);
                        map5.put("category_name", arrayListC0.get(i2).f11705b);
                        map5.put("parent_id", arrayListC0.get(i2).f11706c);
                        arrayList.add(map5);
                    } else if (cVar.C(arrayListC0.get(i2).f11705b, "Series").equals("yes")) {
                        HashMap<String, String> map6 = new HashMap<>();
                        map6.put("category_id", arrayListC0.get(i2).a);
                        map6.put("category_name", arrayListC0.get(i2).f11705b);
                        map6.put("parent_id", arrayListC0.get(i2).f11706c);
                        arrayList.add(map6);
                    }
                }
                i2++;
                context2 = context;
            }
            channelListActivity.k = arrayList;
            Config.v = null;
            Config.v = new JSONArray((Collection) ChannelListActivity.this.k);
            return null;
        }

        @Override // android.os.AsyncTask
        public void onPostExecute(Void r4) {
            super.onPostExecute(r4);
            ChannelListActivity.this.f12395d.setVisibility(4);
            ChannelListActivity channelListActivity = ChannelListActivity.this;
            ChannelListActivity.L.setAdapter((ListAdapter) new f0(channelListActivity, channelListActivity.k));
            if (ChannelListActivity.this.s.k0(Config.z).equals("yes")) {
                ChannelListActivity.L.setSelection(0);
                ChannelListActivity channelListActivity2 = ChannelListActivity.this;
                channelListActivity2.F = "99999";
                channelListActivity2.E = channelListActivity2.f12393b.getString(R.string.xc_favorites);
                ChannelListActivity channelListActivity3 = ChannelListActivity.this;
                Config.k = channelListActivity3.E;
                channelListActivity3.f12398g.setText(channelListActivity3.f12393b.getString(R.string.xc_favorites));
                Config.r = 0;
            } else {
                ChannelListActivity.L.setSelection(1);
                Config.r = 1;
                try {
                    ChannelListActivity.this.E = Config.v.getJSONObject(1).getString("category_name");
                    Config.k = ChannelListActivity.this.E;
                    ChannelListActivity.this.F = Config.v.getJSONObject(1).getString("category_id");
                    ChannelListActivity.this.f12398g.setText(ChannelListActivity.this.E);
                } catch (JSONException unused) {
                }
            }
            ChannelListActivity.L.requestFocus();
            ChannelListActivity.b(ChannelListActivity.this);
            ChannelListActivity.L.setOnItemClickListener(new i0(this));
        }

        @Override // android.os.AsyncTask
        public void onPreExecute() {
            super.onPreExecute();
            ChannelListActivity.this.f12395d.setVisibility(0);
        }
    }

    public class l extends AsyncTask<Void, Void, Void> {
        public l(a aVar) {
        }

        /* JADX WARN: Code duplicated, block: B:27:0x0100  */
        /* JADX WARN: Code duplicated, block: B:30:0x011d  */
        /* JADX WARN: Code duplicated, block: B:32:0x0139  */
        /* JADX WARN: Code duplicated, block: B:35:0x0140  */
        /* JADX WARN: Code duplicated, block: B:37:0x0154  */
        /* JADX WARN: Code duplicated, block: B:39:0x018a  */
        /* JADX WARN: Code duplicated, block: B:41:0x01ac  */
        /* JADX WARN: Code duplicated, block: B:42:0x0299  */
        /* JADX WARN: Code duplicated, block: B:44:0x029f  */
        /* JADX WARN: Code duplicated, block: B:46:0x039b  */
        /* JADX WARN: Code duplicated, block: B:61:0x03ae A[SYNTHETIC] */
        /* JADX WARN: Type inference failed for: r1v19 */
        /* JADX WARN: Type inference failed for: r1v34, types: [java.lang.Void, org.json.JSONArray] */
        /* JADX WARN: Type inference failed for: r1v35 */
        @Override // android.os.AsyncTask
        public Void doInBackground(Void[] voidArr) {
            l lVar;
            ?? r1;
            Cursor cursorRawQuery;
            ArrayList<HashMap<String, String>> arrayListW;
            int i2;
            String[] strArrSplit;
            int i3;
            l lVar2;
            ChannelListActivity.this.m = new ArrayList<>();
            ChannelListActivity.this.o = new ArrayList<>();
            String str = "yes";
            if (ChannelListActivity.this.B.equals("yes")) {
                ChannelListActivity.this.m.clear();
                ChannelListActivity channelListActivity = ChannelListActivity.this;
                channelListActivity.m = e0.w(channelListActivity.f12393b, true, channelListActivity.C, ChannelListActivity.o0, "0", "0");
                ChannelListActivity.this.B = "no";
            } else {
                if (!ChannelListActivity.this.F.equals("00000")) {
                    if (ChannelListActivity.this.F.equals("99999")) {
                        ChannelListActivity.this.m.clear();
                        ChannelListActivity channelListActivity2 = ChannelListActivity.this;
                        channelListActivity2.m = e0.w(channelListActivity2.f12393b, false, channelListActivity2.C, ChannelListActivity.o0, "99999", "0");
                    } else {
                        if (ChannelListActivity.this.F.equals("99997")) {
                            ChannelListActivity.this.m.clear();
                            ChannelListActivity channelListActivity3 = ChannelListActivity.this;
                            c.f.a.g5.h hVar = channelListActivity3.s;
                            hVar.f11629h.clear();
                            char c2 = 0;
                            char c3 = 1;
                            try {
                                cursorRawQuery = hVar.getWritableDatabase().rawQuery("SELECT * FROM resume GROUP BY player", null);
                                try {
                                    if (cursorRawQuery.moveToFirst()) {
                                        do {
                                            c.f.a.j5.j jVar = new c.f.a.j5.j();
                                            cursorRawQuery.getString(0);
                                            jVar.a = cursorRawQuery.getString(1);
                                            jVar.f11739b = cursorRawQuery.getString(2);
                                            cursorRawQuery.getString(3);
                                            hVar.f11629h.add(jVar);
                                        } while (cursorRawQuery.moveToNext());
                                    }
                                } catch (Throwable unused) {
                                    if (cursorRawQuery != null) {
                                    }
                                    channelListActivity3.l = hVar.f11629h;
                                    if (ChannelListActivity.this.l.size() > 0) {
                                        arrayListW = e0.w(ChannelListActivity.this.f12393b, true, "all", ChannelListActivity.o0, "0", "0");
                                        lVar = this;
                                        i2 = 0;
                                        while (i2 < ChannelListActivity.this.l.size()) {
                                            strArrSplit = ChannelListActivity.this.l.get(i2).f11739b.split("-");
                                            if (Config.z.equals(strArrSplit[c2])) {
                                                i3 = 0;
                                                while (i3 < arrayListW.size()) {
                                                    if (strArrSplit[c3].equals(arrayListW.get(i3).get("name"))) {
                                                        if (Config.m.equals("locked")) {
                                                            HashMap<String, String> map = new HashMap<>();
                                                            map.put("num", arrayListW.get(i3).get("num"));
                                                            map.put("name", arrayListW.get(i3).get("name"));
                                                            map.put("series_id", arrayListW.get(i3).get("series_id"));
                                                            map.put("cover", arrayListW.get(i3).get("cover"));
                                                            map.put("plot", arrayListW.get(i3).get("plot"));
                                                            map.put("cast", arrayListW.get(i3).get("cast"));
                                                            map.put("director", arrayListW.get(i3).get("director"));
                                                            map.put("genre", arrayListW.get(i3).get("genre"));
                                                            map.put("releaseDate", arrayListW.get(i3).get("releaseDate"));
                                                            map.put("last_modified", arrayListW.get(i3).get("last_modified"));
                                                            map.put("rating", arrayListW.get(i3).get("rating"));
                                                            map.put("rating_5based", arrayListW.get(i3).get("rating_5based"));
                                                            map.put("backdrop_path", arrayListW.get(i3).get("backdrop_path"));
                                                            map.put("youtube_trailer", arrayListW.get(i3).get("youtube_trailer"));
                                                            map.put("episode_run_time", arrayListW.get(i3).get("episode_run_time"));
                                                            map.put("category_id", arrayListW.get(i3).get("category_id"));
                                                            lVar2 = this;
                                                            ChannelListActivity.this.m.add(map);
                                                        } else if (ChannelListActivity.this.t.u(arrayListW.get(i3).get("category_id"), "SERIES", Config.z).equals(str)) {
                                                            lVar2 = this;
                                                        } else {
                                                            HashMap<String, String> map2 = new HashMap<>();
                                                            map2.put("num", arrayListW.get(i3).get("num"));
                                                            map2.put("name", arrayListW.get(i3).get("name"));
                                                            map2.put("series_id", arrayListW.get(i3).get("series_id"));
                                                            map2.put("cover", arrayListW.get(i3).get("cover"));
                                                            map2.put("plot", arrayListW.get(i3).get("plot"));
                                                            map2.put("cast", arrayListW.get(i3).get("cast"));
                                                            map2.put("director", arrayListW.get(i3).get("director"));
                                                            map2.put("genre", arrayListW.get(i3).get("genre"));
                                                            map2.put("releaseDate", arrayListW.get(i3).get("releaseDate"));
                                                            map2.put("last_modified", arrayListW.get(i3).get("last_modified"));
                                                            map2.put("rating", arrayListW.get(i3).get("rating"));
                                                            map2.put("rating_5based", arrayListW.get(i3).get("rating_5based"));
                                                            map2.put("backdrop_path", arrayListW.get(i3).get("backdrop_path"));
                                                            map2.put("youtube_trailer", arrayListW.get(i3).get("youtube_trailer"));
                                                            map2.put("episode_run_time", arrayListW.get(i3).get("episode_run_time"));
                                                            map2.put("category_id", arrayListW.get(i3).get("category_id"));
                                                            lVar2 = this;
                                                            ChannelListActivity.this.m.add(map2);
                                                        }
                                                        lVar = lVar2;
                                                    } else {
                                                        str = str;
                                                    }
                                                    i3++;
                                                    strArrSplit = strArrSplit;
                                                    i2 = i2;
                                                    str = str;
                                                    c3 = 1;
                                                }
                                            }
                                            i2++;
                                            str = str;
                                            c2 = 0;
                                            c3 = 1;
                                        }
                                    } else {
                                        lVar = this;
                                    }
                                    r1 = 0;
                                    Config.s = r1;
                                    Config.s = new JSONArray((Collection) ChannelListActivity.this.m);
                                    return r1;
                                }
                            } catch (Throwable unused2) {
                                cursorRawQuery = null;
                            }
                            cursorRawQuery.close();
                            channelListActivity3.l = hVar.f11629h;
                            if (ChannelListActivity.this.l.size() > 0) {
                                arrayListW = e0.w(ChannelListActivity.this.f12393b, true, "all", ChannelListActivity.o0, "0", "0");
                                lVar = this;
                                i2 = 0;
                                while (i2 < ChannelListActivity.this.l.size()) {
                                    strArrSplit = ChannelListActivity.this.l.get(i2).f11739b.split("-");
                                    if (Config.z.equals(strArrSplit[c2])) {
                                        i3 = 0;
                                        while (i3 < arrayListW.size()) {
                                            if (strArrSplit[c3].equals(arrayListW.get(i3).get("name"))) {
                                                if (Config.m.equals("locked")) {
                                                    HashMap<String, String> map3 = new HashMap<>();
                                                    map3.put("num", arrayListW.get(i3).get("num"));
                                                    map3.put("name", arrayListW.get(i3).get("name"));
                                                    map3.put("series_id", arrayListW.get(i3).get("series_id"));
                                                    map3.put("cover", arrayListW.get(i3).get("cover"));
                                                    map3.put("plot", arrayListW.get(i3).get("plot"));
                                                    map3.put("cast", arrayListW.get(i3).get("cast"));
                                                    map3.put("director", arrayListW.get(i3).get("director"));
                                                    map3.put("genre", arrayListW.get(i3).get("genre"));
                                                    map3.put("releaseDate", arrayListW.get(i3).get("releaseDate"));
                                                    map3.put("last_modified", arrayListW.get(i3).get("last_modified"));
                                                    map3.put("rating", arrayListW.get(i3).get("rating"));
                                                    map3.put("rating_5based", arrayListW.get(i3).get("rating_5based"));
                                                    map3.put("backdrop_path", arrayListW.get(i3).get("backdrop_path"));
                                                    map3.put("youtube_trailer", arrayListW.get(i3).get("youtube_trailer"));
                                                    map3.put("episode_run_time", arrayListW.get(i3).get("episode_run_time"));
                                                    map3.put("category_id", arrayListW.get(i3).get("category_id"));
                                                    lVar2 = this;
                                                    ChannelListActivity.this.m.add(map3);
                                                } else if (ChannelListActivity.this.t.u(arrayListW.get(i3).get("category_id"), "SERIES", Config.z).equals(str)) {
                                                    HashMap<String, String> map4 = new HashMap<>();
                                                    map4.put("num", arrayListW.get(i3).get("num"));
                                                    map4.put("name", arrayListW.get(i3).get("name"));
                                                    map4.put("series_id", arrayListW.get(i3).get("series_id"));
                                                    map4.put("cover", arrayListW.get(i3).get("cover"));
                                                    map4.put("plot", arrayListW.get(i3).get("plot"));
                                                    map4.put("cast", arrayListW.get(i3).get("cast"));
                                                    map4.put("director", arrayListW.get(i3).get("director"));
                                                    map4.put("genre", arrayListW.get(i3).get("genre"));
                                                    map4.put("releaseDate", arrayListW.get(i3).get("releaseDate"));
                                                    map4.put("last_modified", arrayListW.get(i3).get("last_modified"));
                                                    map4.put("rating", arrayListW.get(i3).get("rating"));
                                                    map4.put("rating_5based", arrayListW.get(i3).get("rating_5based"));
                                                    map4.put("backdrop_path", arrayListW.get(i3).get("backdrop_path"));
                                                    map4.put("youtube_trailer", arrayListW.get(i3).get("youtube_trailer"));
                                                    map4.put("episode_run_time", arrayListW.get(i3).get("episode_run_time"));
                                                    map4.put("category_id", arrayListW.get(i3).get("category_id"));
                                                    lVar2 = this;
                                                    ChannelListActivity.this.m.add(map4);
                                                } else {
                                                    lVar2 = this;
                                                }
                                                lVar = lVar2;
                                            } else {
                                                str = str;
                                            }
                                            i3++;
                                            strArrSplit = strArrSplit;
                                            i2 = i2;
                                            str = str;
                                            c3 = 1;
                                        }
                                    }
                                    i2++;
                                    str = str;
                                    c2 = 0;
                                    c3 = 1;
                                }
                            }
                            r1 = 0;
                        } else {
                            ChannelListActivity.this.m.clear();
                            ChannelListActivity channelListActivity4 = ChannelListActivity.this;
                            channelListActivity4.m = e0.w(channelListActivity4.f12393b, false, "all", ChannelListActivity.o0, "0", channelListActivity4.F);
                        }
                        lVar = this;
                        r1 = 0;
                    }
                    Config.s = r1;
                    Config.s = new JSONArray((Collection) ChannelListActivity.this.m);
                    return r1;
                }
                ChannelListActivity.this.m.clear();
                ChannelListActivity channelListActivity5 = ChannelListActivity.this;
                channelListActivity5.m = e0.w(channelListActivity5.f12393b, false, channelListActivity5.C, ChannelListActivity.o0, "00000", "0");
            }
            lVar = this;
            r1 = 0;
            Config.s = r1;
            Config.s = new JSONArray((Collection) ChannelListActivity.this.m);
            return r1;
        }

        @Override // android.os.AsyncTask
        public void onPostExecute(Void r4) {
            super.onPostExecute(r4);
            ChannelListActivity.this.f12395d.setVisibility(4);
            ChannelListActivity channelListActivity = ChannelListActivity.this;
            ChannelListActivity channelListActivity2 = ChannelListActivity.this;
            channelListActivity.q = new n0(channelListActivity2, channelListActivity2.m);
            ChannelListActivity.K.setAdapter((ListAdapter) ChannelListActivity.this.q);
            ChannelListActivity.K.requestFocus();
            ChannelListActivity.K.setSelector(R.drawable.gridview_selection_color);
        }

        @Override // android.os.AsyncTask
        public void onPreExecute() {
            super.onPreExecute();
            ChannelListActivity.this.f12395d.setVisibility(0);
            ChannelListActivity.this.C = ChannelListActivity.n0.getText().toString();
        }
    }

    @SuppressLint({"StaticFieldLeak"})
    public class m extends AsyncTask<Void, Void, Void> {
        public m(a aVar) {
        }

        @Override // android.os.AsyncTask
        public Void doInBackground(Void[] voidArr) {
            if (Config.f12963j.equals("RADIO")) {
                ChannelListActivity.M = ChannelListActivity.this.s.Z("RADIO");
            } else {
                ChannelListActivity.M = ChannelListActivity.this.s.Z("TV");
            }
            ChannelListActivity.this.k = new ArrayList<>();
            ChannelListActivity channelListActivity = ChannelListActivity.this;
            channelListActivity.k = e0.x(channelListActivity.f12393b);
            Config.v = null;
            Config.v = new JSONArray((Collection) ChannelListActivity.this.k);
            return null;
        }

        @Override // android.os.AsyncTask
        public void onPostExecute(Void r10) {
            super.onPostExecute(r10);
            ChannelListActivity.this.f12395d.setVisibility(4);
            ChannelListActivity channelListActivity = ChannelListActivity.this;
            ChannelListActivity.L.setAdapter((ListAdapter) new f0(channelListActivity, channelListActivity.k));
            if (Config.f12963j.equals("TV")) {
                if (Config.i0) {
                    ChannelListActivity channelListActivity2 = ChannelListActivity.this;
                    channelListActivity2.F = Config.m0;
                    String str = Config.l0;
                    channelListActivity2.E = str;
                    Config.k = str;
                    channelListActivity2.f12398g.setText(str);
                    Config.r = 5;
                    Intent intent = new Intent(ChannelListActivity.this.f12393b, (Class<?>) PlayStreamEPGActivity.class);
                    intent.putExtra("streamurl", Config.o0);
                    intent.putExtra("name", Config.k0);
                    intent.putExtra("stream_id", Config.n0);
                    intent.putExtra("position", Config.p0);
                    ChannelListActivity.this.f12393b.startActivity(intent);
                } else if (ChannelListActivity.this.D.equals("yes")) {
                    ChannelListActivity channelListActivity3 = ChannelListActivity.this;
                    channelListActivity3.F = "99999";
                    channelListActivity3.E = channelListActivity3.f12393b.getString(R.string.xc_favorites);
                    ChannelListActivity channelListActivity4 = ChannelListActivity.this;
                    Config.k = channelListActivity4.E;
                    channelListActivity4.f12398g.setText(channelListActivity4.f12393b.getString(R.string.xc_favorites));
                    Config.r = 0;
                } else if (ChannelListActivity.this.s.k0(Config.z).equals("yes")) {
                    ChannelListActivity channelListActivity5 = ChannelListActivity.this;
                    channelListActivity5.F = "99999";
                    channelListActivity5.E = channelListActivity5.f12393b.getString(R.string.xc_favorites);
                    ChannelListActivity channelListActivity6 = ChannelListActivity.this;
                    Config.k = channelListActivity6.E;
                    channelListActivity6.f12398g.setText(channelListActivity6.f12393b.getString(R.string.xc_favorites));
                    Config.r = 0;
                } else {
                    try {
                        ChannelListActivity.this.E = Config.v.getJSONObject(2).getString("category_name");
                        Config.k = ChannelListActivity.this.E;
                        ChannelListActivity.this.F = Config.v.getJSONObject(2).getString("category_id");
                        ChannelListActivity.this.f12398g.setText(ChannelListActivity.this.E);
                    } catch (JSONException unused) {
                    }
                    Config.r = 2;
                }
            } else if (Config.f12963j.equals("CATCHUP")) {
                try {
                    ChannelListActivity.this.E = Config.v.getJSONObject(0).getString("category_name");
                    Config.k = ChannelListActivity.this.E;
                    ChannelListActivity.this.F = Config.v.getJSONObject(0).getString("category_id");
                    ChannelListActivity.this.f12398g.setText(ChannelListActivity.this.E);
                } catch (JSONException unused2) {
                }
            } else {
                try {
                    ChannelListActivity.this.E = Config.v.getJSONObject(0).getString("category_name");
                    Config.k = ChannelListActivity.this.E;
                    ChannelListActivity.this.F = Config.v.getJSONObject(0).getString("category_id");
                    ChannelListActivity.this.f12398g.setText(ChannelListActivity.this.E);
                } catch (JSONException unused3) {
                }
                Config.r = 0;
            }
            ChannelListActivity.L.requestFocus();
            ChannelListActivity.this.new n().execute(new Void[0]);
            ChannelListActivity.L.setOnItemClickListener(new j0(this));
            if ((Config.f12963j.equals("TV") || Config.f12963j.equals("FAV") || Config.f12963j.equals("CATCHUP") || Config.f12963j.equals("RADIO")) && ChannelListActivity.this.f12394c.contains("tv_arraylist_search")) {
                ChannelListActivity.i0 = Methods.T("tv_arraylist_search", ChannelListActivity.this.f12393b);
            }
        }

        @Override // android.os.AsyncTask
        public void onPreExecute() {
            super.onPreExecute();
            ChannelListActivity.this.f12395d.setVisibility(0);
        }
    }

    public class n extends AsyncTask<Void, Void, Void> {
        public n() {
        }

        @Override // android.os.AsyncTask
        public Void doInBackground(Void[] voidArr) {
            ChannelListActivity.this.m = new ArrayList<>();
            ChannelListActivity.this.m.clear();
            if (ChannelListActivity.this.B.equals("yes")) {
                ChannelListActivity channelListActivity = ChannelListActivity.this;
                channelListActivity.m = e0.y(channelListActivity.f12393b, true, channelListActivity.C, ChannelListActivity.o0, "0");
                ChannelListActivity channelListActivity2 = ChannelListActivity.this;
                channelListActivity2.B = "no";
                ChannelListActivity.i0 = channelListActivity2.m;
                Config.s = new JSONArray();
                Config.t = new JSONArray();
                Config.s = new JSONArray((Collection) ChannelListActivity.this.m);
                Config.t = new JSONArray((Collection) ChannelListActivity.this.m);
                ChannelListActivity channelListActivity3 = ChannelListActivity.this;
                Methods.f0(channelListActivity3.m, "tv_arraylist_search", channelListActivity3.f12393b);
            } else if (ChannelListActivity.this.F.equals("99999")) {
                Config.s = null;
                Config.s = new JSONArray();
                ChannelListActivity channelListActivity4 = ChannelListActivity.this;
                channelListActivity4.m = e0.z(channelListActivity4.f12393b, ChannelListActivity.o0, "TV");
                Config.s = new JSONArray((Collection) ChannelListActivity.this.m);
            } else if (ChannelListActivity.this.F.equals("99998")) {
                Config.s = null;
                Config.s = new JSONArray();
                ChannelListActivity.this.m = ChannelListActivity.i0;
                Config.s = new JSONArray((Collection) ChannelListActivity.this.m);
            } else {
                ChannelListActivity channelListActivity5 = ChannelListActivity.this;
                channelListActivity5.m = e0.y(channelListActivity5.f12393b, false, channelListActivity5.C, ChannelListActivity.o0, channelListActivity5.F);
                Config.s = null;
                Config.s = new JSONArray((Collection) ChannelListActivity.this.m);
            }
            return null;
        }

        @Override // android.os.AsyncTask
        public void onCancelled() {
            ChannelListActivity.this.f12395d.setVisibility(4);
            super.onCancelled();
        }

        @Override // android.os.AsyncTask
        public void onPostExecute(Void r3) {
            super.onPostExecute(r3);
            ChannelListActivity.this.f12395d.setVisibility(4);
            if (ChannelListActivity.this.F.equals("99998")) {
                ChannelListActivity channelListActivity = ChannelListActivity.this;
                channelListActivity.F = "99998";
                channelListActivity.E = "RECENT SEARCH";
                Config.k = "RECENT SEARCH";
                JSONArray jSONArray = new JSONArray((Collection) ChannelListActivity.i0);
                Config.u = jSONArray;
                Config.s = jSONArray;
                ChannelListActivity.j0 = new m0(ChannelListActivity.this, ChannelListActivity.i0);
            } else {
                Config.u = new JSONArray((Collection) ChannelListActivity.this.m);
                ChannelListActivity channelListActivity2 = ChannelListActivity.this;
                ChannelListActivity.j0 = new m0(channelListActivity2, channelListActivity2.m);
            }
            ChannelListActivity.K.setAdapter((ListAdapter) ChannelListActivity.j0);
            ChannelListActivity.K.setSelector(R.drawable.gridview_selection_color);
            if (Config.i0) {
                return;
            }
            ChannelListActivity.this.I.setVisibility(8);
        }

        @Override // android.os.AsyncTask
        public void onPreExecute() {
            super.onPreExecute();
            ChannelListActivity.this.f12395d.setVisibility(0);
            ChannelListActivity.this.C = ChannelListActivity.n0.getText().toString();
            if (ChannelListActivity.this.B.equals("yes")) {
                ChannelListActivity channelListActivity = ChannelListActivity.this;
                channelListActivity.E = "RECENT SEARCH";
                channelListActivity.F = "99998";
                Config.r = 1;
            }
        }
    }

    public class o extends AsyncTask<Void, Void, Void> {
        public o(a aVar) {
        }

        @Override // android.os.AsyncTask
        public Void doInBackground(Void[] voidArr) {
            ChannelListActivity.M = ChannelListActivity.this.s.Z("VOD");
            ChannelListActivity.this.f12401j.clear();
            ChannelListActivity channelListActivity = ChannelListActivity.this;
            channelListActivity.f12401j = channelListActivity.s.h0();
            ChannelListActivity.this.k = new ArrayList<>();
            ChannelListActivity.this.k.clear();
            ChannelListActivity channelListActivity2 = ChannelListActivity.this;
            Context context = channelListActivity2.f12393b;
            c.f.a.g5.h hVar = new c.f.a.g5.h(context);
            c.f.a.g5.e eVar = new c.f.a.g5.e(context);
            c.f.a.g5.c cVar = new c.f.a.g5.c(context);
            int i2 = 0;
            SharedPreferences sharedPreferences = context.getSharedPreferences(Config.f12959f, 0);
            String str = "No";
            String str2 = (!Config.f12955b.equals("no") || sharedPreferences.getString("filter_status", null).equals("No") || sharedPreferences.getString("filter_status", null).equals(HttpUrl.FRAGMENT_ENCODE_SET) || sharedPreferences.getString("filter_status", null).equals("null")) ? "No" : "Yes";
            new ArrayList().clear();
            ArrayList<c.f.a.j5.a> arrayListH0 = hVar.h0();
            ArrayList<HashMap<String, String>> arrayList = new ArrayList<>();
            while (i2 < arrayListH0.size()) {
                if (i2 == 0) {
                    HashMap<String, String> mapW = c.a.a.a.a.w("category_id", "99999");
                    mapW.put("category_name", context.getString(R.string.xc_favorites));
                    mapW.put("parent_id", "0");
                    arrayList.add(mapW);
                    if (str2.equals(str)) {
                        HashMap<String, String> mapW2 = c.a.a.a.a.w("category_id", "00000");
                        mapW2.put("category_name", context.getString(R.string.xc_recently_added));
                        mapW2.put("parent_id", "0");
                        arrayList.add(mapW2);
                    }
                    HashMap<String, String> mapY = c.a.a.a.a.y("category_id", "99997", "category_name", "CONTINUE WATCHING");
                    mapY.put("parent_id", "0");
                    arrayList.add(mapY);
                } else {
                    str = str;
                }
                if (Config.m.equals("locked")) {
                    if (!eVar.u(arrayListH0.get(i2).a, "VOD", Config.z).equals("yes")) {
                        if (!str2.equals("Yes")) {
                            HashMap<String, String> map = new HashMap<>();
                            map.put("category_id", arrayListH0.get(i2).a);
                            map.put("category_name", arrayListH0.get(i2).f11705b);
                            map.put("parent_id", arrayListH0.get(i2).f11706c);
                            arrayList.add(map);
                        } else if (cVar.C(arrayListH0.get(i2).f11705b, "VOD").equals("yes")) {
                            HashMap<String, String> map2 = new HashMap<>();
                            map2.put("category_id", arrayListH0.get(i2).a);
                            map2.put("category_name", arrayListH0.get(i2).f11705b);
                            map2.put("parent_id", arrayListH0.get(i2).f11706c);
                            arrayList.add(map2);
                        }
                    }
                } else if (!str2.equals("Yes")) {
                    HashMap<String, String> map3 = new HashMap<>();
                    map3.put("category_id", arrayListH0.get(i2).a);
                    map3.put("category_name", arrayListH0.get(i2).f11705b);
                    map3.put("parent_id", arrayListH0.get(i2).f11706c);
                    arrayList.add(map3);
                } else if (cVar.C(arrayListH0.get(i2).f11705b, "VOD").equals("yes")) {
                    HashMap<String, String> map4 = new HashMap<>();
                    map4.put("category_id", arrayListH0.get(i2).a);
                    map4.put("category_name", arrayListH0.get(i2).f11705b);
                    map4.put("parent_id", arrayListH0.get(i2).f11706c);
                    arrayList.add(map4);
                }
                i2++;
                str = str;
            }
            channelListActivity2.k = arrayList;
            Config.v = null;
            Config.v = new JSONArray((Collection) ChannelListActivity.this.k);
            return null;
        }

        @Override // android.os.AsyncTask
        public void onPostExecute(Void r4) {
            super.onPostExecute(r4);
            ChannelListActivity.this.f12395d.setVisibility(4);
            ChannelListActivity channelListActivity = ChannelListActivity.this;
            ChannelListActivity.L.setAdapter((ListAdapter) new f0(channelListActivity, channelListActivity.k));
            if (ChannelListActivity.this.s.k0(Config.z).equals("yes")) {
                ChannelListActivity channelListActivity2 = ChannelListActivity.this;
                channelListActivity2.F = "99999";
                channelListActivity2.E = channelListActivity2.f12393b.getString(R.string.xc_favorites);
                ChannelListActivity channelListActivity3 = ChannelListActivity.this;
                Config.k = channelListActivity3.E;
                channelListActivity3.f12398g.setText(channelListActivity3.f12393b.getString(R.string.xc_favorites));
                ChannelListActivity.L.setSelection(0);
                Config.r = 0;
            } else {
                try {
                    ChannelListActivity.this.E = Config.v.getJSONObject(1).getString("category_name");
                    Config.k = ChannelListActivity.this.E;
                    ChannelListActivity.this.F = Config.v.getJSONObject(1).getString("category_id");
                    ChannelListActivity.this.f12398g.setText(ChannelListActivity.this.E);
                } catch (JSONException unused) {
                }
                Config.r = 1;
                ChannelListActivity.L.setSelection(1);
            }
            ChannelListActivity.L.requestFocus();
            ChannelListActivity.b(ChannelListActivity.this);
            ChannelListActivity.L.setOnItemClickListener(new k0(this));
        }

        @Override // android.os.AsyncTask
        public void onPreExecute() {
            super.onPreExecute();
            ChannelListActivity.this.f12395d.setVisibility(0);
        }
    }

    public class p extends AsyncTask<Void, Void, Void> {
        public p(a aVar) {
        }

        @Override // android.os.AsyncTask
        public Void doInBackground(Void[] voidArr) {
            p pVar;
            ChannelListActivity.this.m = new ArrayList<>();
            ChannelListActivity.this.o = new ArrayList<>();
            String str = "yes";
            if (ChannelListActivity.this.B.equals("yes")) {
                ChannelListActivity.this.m.clear();
                ChannelListActivity channelListActivity = ChannelListActivity.this;
                channelListActivity.m = e0.B(channelListActivity.f12393b, true, channelListActivity.C, ChannelListActivity.o0, "0", HttpUrl.FRAGMENT_ENCODE_SET);
                ChannelListActivity.this.B = "no";
                return null;
            }
            if (ChannelListActivity.this.F.equals("00000")) {
                ChannelListActivity.this.m.clear();
                ChannelListActivity channelListActivity2 = ChannelListActivity.this;
                channelListActivity2.m = e0.B(channelListActivity2.f12393b, false, channelListActivity2.C, ChannelListActivity.o0, "00000", HttpUrl.FRAGMENT_ENCODE_SET);
                return null;
            }
            if (ChannelListActivity.this.F.equals("99999")) {
                ChannelListActivity.this.m.clear();
                ChannelListActivity channelListActivity3 = ChannelListActivity.this;
                channelListActivity3.m = e0.B(channelListActivity3.f12393b, false, channelListActivity3.C, ChannelListActivity.o0, "99999", HttpUrl.FRAGMENT_ENCODE_SET);
                return null;
            }
            if (!ChannelListActivity.this.F.equals("99997")) {
                ChannelListActivity.this.m.clear();
                ChannelListActivity channelListActivity4 = ChannelListActivity.this;
                channelListActivity4.m = e0.B(channelListActivity4.f12393b, false, "all", ChannelListActivity.o0, "0", channelListActivity4.F);
                return null;
            }
            ChannelListActivity.this.m.clear();
            ChannelListActivity channelListActivity5 = ChannelListActivity.this;
            channelListActivity5.l = channelListActivity5.s.q0();
            if (ChannelListActivity.this.l.size() <= 0) {
                return null;
            }
            ArrayList<HashMap<String, String>> arrayListB = e0.B(ChannelListActivity.this.f12393b, true, "all", ChannelListActivity.o0, "0", HttpUrl.FRAGMENT_ENCODE_SET);
            char c2 = 0;
            p pVar2 = this;
            int i2 = 0;
            while (i2 < ChannelListActivity.this.l.size()) {
                String[] strArrSplit = ChannelListActivity.this.l.get(i2).a.split("-");
                if (Config.z.equals(strArrSplit[c2])) {
                    int i3 = 0;
                    while (i3 < arrayListB.size()) {
                        if (strArrSplit[1].equals(arrayListB.get(i3).get("stream_id"))) {
                            if (!Config.m.equals("locked")) {
                                HashMap<String, String> map = new HashMap<>();
                                map.put("num", arrayListB.get(i3).get("num"));
                                map.put("name", arrayListB.get(i3).get("name"));
                                map.put("stream_type", arrayListB.get(i3).get("stream_type"));
                                map.put("stream_id", arrayListB.get(i3).get("stream_id"));
                                map.put("stream_icon", arrayListB.get(i3).get("stream_icon"));
                                map.put("rating", arrayListB.get(i3).get("rating"));
                                map.put("rating_5based", arrayListB.get(i3).get("rating_5based"));
                                map.put("added", arrayListB.get(i3).get("added"));
                                map.put("category_id", arrayListB.get(i3).get("category_id"));
                                map.put("container_extension", arrayListB.get(i3).get("container_extension"));
                                map.put("custom_sid", arrayListB.get(i3).get("custom_sid"));
                                map.put("direct_source", arrayListB.get(i3).get("direct_source"));
                                pVar = this;
                                ChannelListActivity.this.m.add(map);
                            } else if (ChannelListActivity.this.t.u(arrayListB.get(i3).get("category_id"), "VOD", Config.z).equals(str)) {
                                pVar = this;
                            } else {
                                HashMap<String, String> map2 = new HashMap<>();
                                map2.put("num", arrayListB.get(i3).get("num"));
                                map2.put("name", arrayListB.get(i3).get("name"));
                                map2.put("stream_type", arrayListB.get(i3).get("stream_type"));
                                map2.put("stream_id", arrayListB.get(i3).get("stream_id"));
                                map2.put("stream_icon", arrayListB.get(i3).get("stream_icon"));
                                map2.put("rating", arrayListB.get(i3).get("rating"));
                                map2.put("rating_5based", arrayListB.get(i3).get("rating_5based"));
                                map2.put("added", arrayListB.get(i3).get("added"));
                                map2.put("category_id", arrayListB.get(i3).get("category_id"));
                                map2.put("container_extension", arrayListB.get(i3).get("container_extension"));
                                map2.put("custom_sid", arrayListB.get(i3).get("custom_sid"));
                                map2.put("direct_source", arrayListB.get(i3).get("direct_source"));
                                pVar = this;
                                ChannelListActivity.this.m.add(map2);
                            }
                            pVar2 = pVar;
                        } else {
                            str = str;
                        }
                        i3++;
                        strArrSplit = strArrSplit;
                        i2 = i2;
                        str = str;
                    }
                }
                i2++;
                str = str;
                c2 = 0;
            }
            return null;
        }

        @Override // android.os.AsyncTask
        public void onPostExecute(Void r4) {
            super.onPostExecute(r4);
            ChannelListActivity.this.f12395d.setVisibility(4);
            ChannelListActivity channelListActivity = ChannelListActivity.this;
            ChannelListActivity channelListActivity2 = ChannelListActivity.this;
            channelListActivity.p = new l0(channelListActivity2, channelListActivity2.m);
            ChannelListActivity.K.setAdapter((ListAdapter) ChannelListActivity.this.p);
            ChannelListActivity.K.requestFocus();
            ChannelListActivity.K.setSelector(R.drawable.gridview_selection_color);
        }

        @Override // android.os.AsyncTask
        public void onPreExecute() {
            super.onPreExecute();
            ChannelListActivity.this.f12395d.setVisibility(0);
            ChannelListActivity.this.C = ChannelListActivity.n0.getText().toString();
        }
    }

    public static void b(ChannelListActivity channelListActivity) {
        if (channelListActivity == null) {
            throw null;
        }
        if (Config.f12963j.equals("TV") || Config.f12963j.equals("FAV") || Config.f12963j.equals("CATCHUP") || Config.f12963j.equals("RADIO")) {
            channelListActivity.new n().execute(new Void[0]);
            return;
        }
        if (Config.f12963j.equals("VOD")) {
            channelListActivity.new p(null).execute(new Void[0]);
        } else if (Config.f12963j.equals("SERIES")) {
            channelListActivity.new l(null).execute(new Void[0]);
        } else {
            channelListActivity.new n().execute(new Void[0]);
        }
    }

    public static void c(ChannelListActivity channelListActivity, String str) {
        if (channelListActivity == null) {
            throw null;
        }
        if (str.equals("center_long")) {
            new Thread(new h0(channelListActivity)).start();
        } else if (n0.isFocused()) {
            n0.setText(str);
            channelListActivity.w.requestFocus();
        }
    }

    public final void a() {
        if (Config.f12963j.equals("TV")) {
            new i(null).execute(new Void[0]);
            new m(null).execute(new Void[0]);
            return;
        }
        if (Config.f12963j.equals("FAV") || Config.f12963j.equals("CATCHUP") || Config.f12963j.equals("RADIO")) {
            this.I.setVisibility(8);
            new i(null).execute(new Void[0]);
            new m(null).execute(new Void[0]);
        } else if (Config.f12963j.equals("VOD")) {
            this.I.setVisibility(8);
            new j(null).execute(new Void[0]);
            new o(null).execute(new Void[0]);
        } else if (!Config.f12963j.equals("SERIES")) {
            this.I.setVisibility(8);
            new m(null).execute(new Void[0]);
        } else {
            this.I.setVisibility(8);
            new h(null).execute(new Void[0]);
            new k(null).execute(new Void[0]);
        }
    }

    @Override // android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        Configuration configuration = getResources().getConfiguration();
        configuration.fontScale = 1.0f;
        DisplayMetrics displayMetrics = getResources().getDisplayMetrics();
        ((WindowManager) getSystemService("window")).getDefaultDisplay().getMetrics(displayMetrics);
        displayMetrics.scaledDensity = configuration.fontScale * displayMetrics.density;
        getBaseContext().getResources().updateConfiguration(configuration, displayMetrics);
        setContentView(R.layout.activity_channel_list);
        c.f.a.n5.d dVar = new c.f.a.n5.d((Activity) this.f12393b);
        k0 = (int) dVar.f11893c;
        l0 = (int) dVar.f11892b;
        m0 = dVar.a();
        String str = Config.f12963j;
        this.f12394c = this.f12393b.getSharedPreferences(Config.f12959f, 0);
        this.s = new c.f.a.g5.h(this.f12393b);
        this.r = new c.f.a.g5.b(this);
        this.t = new c.f.a.g5.e(this.f12393b);
        new c.f.a.g5.c(this.f12393b);
        if (this.f12394c.contains("language")) {
            if (this.f12394c.getString("language", null).equals("ar")) {
                getWindow().getDecorView().setLayoutDirection(1);
            } else {
                getWindow().getDecorView().setLayoutDirection(0);
            }
        }
        if (this.f12394c.contains("xciptv_profile")) {
            Config.y = this.f12394c.getString("xciptv_profile", null);
        }
        if (!Config.O.equals("m3u")) {
            c.f.a.j5.l lVarU = this.r.U(Config.y);
            this.u = lVarU;
            Config.z = lVarU.a;
            Config.A = lVarU.f11752e;
            Config.B = lVarU.f11750c;
            Config.C = lVarU.f11751d;
        }
        i0 = new ArrayList<>();
        this.f12395d = (ProgressBar) findViewById(R.id.progress_bar);
        K = (GridView) findViewById(R.id.gridView);
        L = (ListView) findViewById(R.id.listview_cat_ch);
        this.f12396e = (TextView) findViewById(R.id.txt_date_ch);
        this.f12397f = (TextView) findViewById(R.id.txt_time_ch);
        this.f12398g = (TextView) findViewById(R.id.txt_cat_name);
        this.f12399h = (FrameLayout) findViewById(R.id.layout_cat_view_main);
        this.f12400i = (FrameLayout) findViewById(R.id.layout_header);
        this.I = (FrameLayout) findViewById(R.id.layout_load_last_channel);
        EditText editText = (EditText) findViewById(R.id.ed_search);
        n0 = editText;
        editText.setFocusable(true);
        FrameLayout frameLayout = (FrameLayout) findViewById(R.id.layout_search);
        this.A = frameLayout;
        frameLayout.setVisibility(8);
        this.w = (ImageButton) findViewById(R.id.btn_search);
        this.x = (ImageButton) findViewById(R.id.btn_search_cancel);
        this.v = (ImageButton) findViewById(R.id.btn_show_search_view);
        this.y = (ImageButton) findViewById(R.id.btn_sort);
        ImageButton imageButton = (ImageButton) findViewById(R.id.btn_sort_newold);
        this.z = imageButton;
        imageButton.setVisibility(8);
        if (Config.f12963j.equals("VOD")) {
            this.z.setVisibility(0);
        }
        this.D = getIntent().getExtras().getString("forFavorNot");
        if (this.f12394c.contains("time_format") && this.f12394c.getString("time_format", null).equals("24")) {
            this.H = "24";
        }
        this.v.setOnClickListener(new a());
        StringBuilder sb = new StringBuilder();
        sb.append("--------------");
        c.a.a.a.a.L(sb, o0, "XCIPTV_TAG");
        if (o0.equals("default") || o0.equals("ASC")) {
            this.y.setBackground(b.h.f.a.d(this.f12393b, R.drawable.btn_sort_az));
        } else if (o0.equals("DESC")) {
            this.y.setBackground(b.h.f.a.d(this.f12393b, R.drawable.btn_sort_za));
        }
        this.y.setOnClickListener(new b());
        this.z.setOnClickListener(new c());
        this.x.setOnClickListener(new d());
        this.w.setOnClickListener(new e());
        n0.setOnEditorActionListener(new f());
        ImageView imageView = (ImageView) findViewById(R.id.img_logo);
        int i2 = l0;
        int i3 = (int) (((double) i2) * 0.75d);
        int i4 = k0;
        LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) this.f12398g.getLayoutParams();
        layoutParams.width = CategoriesActivity.f0 / 4;
        this.f12398g.setLayoutParams(layoutParams);
        FrameLayout.LayoutParams layoutParams2 = (FrameLayout.LayoutParams) imageView.getLayoutParams();
        float f2 = i4 / 9;
        float f3 = m0;
        layoutParams2.height = (int) (f2 * f3);
        layoutParams2.width = (int) (f2 * f3);
        imageView.setLayoutParams(layoutParams2);
        FrameLayout.LayoutParams layoutParams3 = (FrameLayout.LayoutParams) this.f12400i.getLayoutParams();
        float f4 = i4 / 8;
        layoutParams3.height = (int) (m0 * f4);
        this.f12400i.setLayoutParams(layoutParams3);
        FrameLayout.LayoutParams layoutParams4 = (FrameLayout.LayoutParams) this.f12399h.getLayoutParams();
        float f5 = m0;
        layoutParams4.width = (int) (((int) (((double) i2) * 0.25d)) * f5);
        layoutParams4.setMargins(0, (int) (f4 * f5), 0, 0);
        this.f12399h.setLayoutParams(layoutParams4);
        FrameLayout.LayoutParams layoutParams5 = (FrameLayout.LayoutParams) K.getLayoutParams();
        float f6 = m0;
        layoutParams5.width = (int) ((i3 * f6) - (f6 * 20.0f));
        K.setLayoutParams(layoutParams5);
        K.setColumnWidth((int) ((((double) i3) / 6.2d) * ((double) m0)));
        if (Config.f12955b.equals("no") && !this.f12394c.getString("filter_status", null).equals("No") && !this.f12394c.getString("filter_status", null).equals(HttpUrl.FRAGMENT_ENCODE_SET)) {
            this.f12394c.getString("filter_status", null).equals("null");
        }
        if (Build.VERSION.SDK_INT < 23 || checkSelfPermission("android.permission.WRITE_EXTERNAL_STORAGE") == 0) {
            Log.v("ContentValues", "Permission is granted2");
            a();
        } else {
            Log.v("ContentValues", "Permission is revoked2");
            this.f12395d.setVisibility(4);
            b.h.e.a.k(this, new String[]{"android.permission.WRITE_EXTERNAL_STORAGE"}, 2);
        }
        g0 g0Var = new g0(this);
        this.G = g0Var;
        g0Var.start();
    }

    @Override // android.app.Activity
    public void onDestroy() {
        super.onDestroy();
        Config.V = false;
        this.G.interrupt();
        Log.v("XCIPTV_TAG", "ChannelListActivity-onDestroy()...");
        if (this.J.isOrderedBroadcast()) {
            b.p.a.a.a(this).d(this.J);
        }
        o0 = "default";
    }

    @Override // android.app.Activity
    public void onPause() {
        super.onPause();
        Config.V = false;
        Log.v("XCIPTV_TAG", "ChannelListActivity-onPause()...");
    }

    @Override // android.app.Activity
    public void onRequestPermissionsResult(int i2, String[] strArr, int[] iArr) {
        super.onRequestPermissionsResult(i2, strArr, iArr);
        if (i2 == 2) {
            Log.d("XCIPTV_TAG", "External storage2");
            if (iArr[0] != 0) {
                this.f12395d.setVisibility(4);
                return;
            }
            StringBuilder sbU = c.a.a.a.a.u("Permission: ");
            sbU.append(strArr[0]);
            sbU.append("was ");
            sbU.append(iArr[0]);
            Log.v("XCIPTV_TAG", sbU.toString());
            a();
            return;
        }
        if (i2 != 3) {
            return;
        }
        Log.d("XCIPTV_TAG", "External storage1");
        if (iArr[0] != 0) {
            this.f12395d.setVisibility(4);
            return;
        }
        StringBuilder sbU2 = c.a.a.a.a.u("Permission: ");
        sbU2.append(strArr[0]);
        sbU2.append("was ");
        sbU2.append(iArr[0]);
        Log.v("XCIPTV_TAG", sbU2.toString());
        a();
    }

    @Override // android.app.Activity
    public void onResume() {
        super.onResume();
        Config.V = true;
        Log.v("XCIPTV_TAG", "ChannelListActivity-onResume()...");
        K.invalidateViews();
        if (this.A.isShown()) {
            ((InputMethodManager) getSystemService("input_method")).showSoftInput(n0, 1);
        }
        if (this.J.isOrderedBroadcast()) {
            return;
        }
        c.a.a.a.a.G("ChannelListActivity", b.p.a.a.a(this), this.J);
    }

    @Override // android.app.Activity
    public void onStart() {
        super.onStart();
        Log.v("XCIPTV_TAG", "ChannelListActivity-onStart()...");
    }

    @Override // android.app.Activity
    public void onStop() {
        super.onStop();
        Config.V = false;
        Log.v("XCIPTV_TAG", "ChannelListActivity-onStop()...");
        this.I.setVisibility(8);
    }
}
