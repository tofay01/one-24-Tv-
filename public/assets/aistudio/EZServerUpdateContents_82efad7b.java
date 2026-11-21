package com.nathnetwork.xciptv.updatecontents;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.job.JobScheduler;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import c.e.b.d.j;
import c.f.a.j5.l;
import com.nathnetwork.xciptv.CategoriesActivity;
import com.nathnetwork.xciptv.encryption.Encrypt;
import com.nathnetwork.xciptv.util.Config;
import com.nathnetwork.xciptv.util.Methods;
import com.one2bestxui.hdiptv.R;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import okhttp3.HttpUrl;
import org.json.JSONArray;
import org.json.JSONException;

/* JADX INFO: loaded from: classes.dex */
public class EZServerUpdateContents extends Activity {
    public ProgressBar A;
    public SimpleDateFormat C;
    public String D;
    public int E;
    public boolean F;
    public boolean G;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public SharedPreferences f12919b;

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public c.f.a.g5.b f12920c;

    /* JADX INFO: renamed from: d, reason: collision with root package name */
    public c.f.a.g5.h f12921d;

    /* JADX INFO: renamed from: e, reason: collision with root package name */
    public l f12922e;

    /* JADX INFO: renamed from: g, reason: collision with root package name */
    public Button f12924g;

    /* JADX INFO: renamed from: h, reason: collision with root package name */
    public ArrayList<HashMap<String, String>> f12925h;

    /* JADX INFO: renamed from: i, reason: collision with root package name */
    public ArrayList<HashMap<String, String>> f12926i;

    /* JADX INFO: renamed from: j, reason: collision with root package name */
    public ArrayList<HashMap<String, String>> f12927j;
    public ArrayList<HashMap<String, String>> k;
    public ArrayList<HashMap<String, String>> l;
    public ArrayList<HashMap<String, String>> m;
    public JSONArray n;
    public JSONArray o;
    public JSONArray p;
    public JSONArray q;
    public JSONArray r;
    public JSONArray s;
    public String u;
    public TextView w;
    public TextView x;
    public TextView y;
    public TextView z;

    /* JADX INFO: renamed from: f, reason: collision with root package name */
    public Context f12923f = this;
    public String t = "8000";
    public int v = 1;
    public String B = "yes";

    public class a implements View.OnClickListener {
        public a() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            EZServerUpdateContents.this.finish();
        }
    }

    public class b implements View.OnClickListener {

        /* JADX INFO: renamed from: b, reason: collision with root package name */
        public final /* synthetic */ AlertDialog f12929b;

        public b(AlertDialog alertDialog) {
            this.f12929b = alertDialog;
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            this.f12929b.dismiss();
            EZServerUpdateContents.this.finish();
        }
    }

    public class c extends AsyncTask<Void, Integer, Long> {
        public c() {
        }

        @Override // android.os.AsyncTask
        public Long doInBackground(Void[] voidArr) {
            StringBuilder sb = new StringBuilder();
            c.a.a.a.a.K(EZServerUpdateContents.this.f12922e.f11752e, sb, "/server/inquery_server_httpport?token=");
            sb.append(Encrypt.a(EZServerUpdateContents.this.f12919b.getString("token", null)));
            String strReplaceAll = sb.toString().replaceAll(" ", "%20").replaceAll("[\\r\\n]+", HttpUrl.FRAGMENT_ENCODE_SET);
            c.a.a.a.a.J("EZServerUpdateContents ", strReplaceAll, "XCIPTV_TAG");
            try {
                c.f.a.n5.e eVar = new c.f.a.n5.e();
                EZServerUpdateContents.this.t = eVar.a(strReplaceAll);
                EZServerUpdateContents.this.t = EZServerUpdateContents.this.t.replaceAll("httpport=", HttpUrl.FRAGMENT_ENCODE_SET);
            } catch (Exception unused) {
            }
            return null;
        }

        @Override // android.os.AsyncTask
        public void onCancelled() {
            super.onCancelled();
        }

        @Override // android.os.AsyncTask
        public void onPostExecute(Long l) {
            super.onPostExecute(l);
            SharedPreferences.Editor editorEdit = EZServerUpdateContents.this.f12919b.edit();
            editorEdit.putString("streamingPort", EZServerUpdateContents.this.t);
            editorEdit.apply();
            editorEdit.commit();
            EZServerUpdateContents.this.new g().execute(new Void[0]);
        }

        @Override // android.os.AsyncTask
        public void onPreExecute() {
            super.onPreExecute();
            EZServerUpdateContents eZServerUpdateContents = EZServerUpdateContents.this;
            eZServerUpdateContents.w.setText(eZServerUpdateContents.f12923f.getString(R.string.xc_updating));
            EZServerUpdateContents.this.A.setVisibility(0);
            EZServerUpdateContents eZServerUpdateContents2 = EZServerUpdateContents.this;
            eZServerUpdateContents2.y.setText(eZServerUpdateContents2.f12923f.getString(R.string.xc_now_updating_live_tv));
        }
    }

    public class d extends AsyncTask<Void, Void, Void> {
        public d(a aVar) {
        }

        @Override // android.os.AsyncTask
        public Void doInBackground(Void[] voidArr) {
            EZServerUpdateContents eZServerUpdateContents = EZServerUpdateContents.this;
            eZServerUpdateContents.m = null;
            eZServerUpdateContents.s = null;
            eZServerUpdateContents.m = new ArrayList<>();
            EZServerUpdateContents.this.s = new JSONArray();
            StringBuilder sb = new StringBuilder();
            c.a.a.a.a.K(EZServerUpdateContents.this.f12922e.f11752e, sb, "/server/get_series_category?token=");
            sb.append(Encrypt.a(EZServerUpdateContents.this.f12919b.getString("token", null)));
            String strReplaceAll = sb.toString().replaceAll(" ", "%20").replaceAll("[\\r\\n]+", HttpUrl.FRAGMENT_ENCODE_SET);
            c.a.a.a.a.J("EZServerUpdateContents ", strReplaceAll, "XCIPTV_TAG");
            try {
                String[] strArrSplit = new c.f.a.n5.e().a(strReplaceAll).split("\\n");
                for (int i2 = 0; i2 < strArrSplit.length; i2++) {
                    HashMap<String, String> map = new HashMap<>();
                    map.put("category_id", strArrSplit[i2].replaceAll("category=", HttpUrl.FRAGMENT_ENCODE_SET));
                    map.put("category_name", strArrSplit[i2].replaceAll("category=", HttpUrl.FRAGMENT_ENCODE_SET));
                    map.put("parent_id", "0");
                    EZServerUpdateContents.this.m.add(map);
                }
            } catch (Exception unused) {
                Log.d("XCIPTV_TAG", "Get Series Cat List Exception");
            }
            EZServerUpdateContents.this.s = new JSONArray((Collection) EZServerUpdateContents.this.m);
            return null;
        }

        @Override // android.os.AsyncTask
        public void onPostExecute(Void r7) {
            super.onPostExecute(r7);
            Log.d("XCIPTV_TAG", "-----Completed - TV Categories added to Local Databse");
            c.a.a.a.a.B(EZServerUpdateContents.this.f12923f, R.string.xc_completed, new StringBuilder(), "!", EZServerUpdateContents.this.z);
            if (EZServerUpdateContents.this.s.length() > 0) {
                EZServerUpdateContents eZServerUpdateContents = EZServerUpdateContents.this;
                eZServerUpdateContents.f12921d.C(eZServerUpdateContents.s);
            }
            EZServerUpdateContents eZServerUpdateContents2 = EZServerUpdateContents.this;
            eZServerUpdateContents2.y.setText(eZServerUpdateContents2.f12923f.getString(R.string.xc_completed) + "!");
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("MM/dd/yyyy HH:mm:ss");
            eZServerUpdateContents2.C = simpleDateFormat;
            eZServerUpdateContents2.D = c.a.a.a.a.p(simpleDateFormat);
            eZServerUpdateContents2.x.setText(eZServerUpdateContents2.f12923f.getString(R.string.xc_completed));
            SharedPreferences.Editor editorEdit = eZServerUpdateContents2.f12919b.edit();
            editorEdit.putString("tvvodseries_dl_time", eZServerUpdateContents2.D);
            editorEdit.putString("epg_dl_time", eZServerUpdateContents2.D);
            if (!eZServerUpdateContents2.f12919b.contains("epg_manual_download")) {
                editorEdit.putString("epg_manual_download", eZServerUpdateContents2.D);
            }
            editorEdit.apply();
            editorEdit.commit();
            eZServerUpdateContents2.f12924g.setText("Close");
            eZServerUpdateContents2.f12924g.setEnabled(true);
            eZServerUpdateContents2.B = "yes";
            Config.p = 0;
            StringBuilder sbU = c.a.a.a.a.u("Content update finished! - ");
            sbU.append(Methods.O(new SimpleDateFormat("MM/dd/yyyy HH:mm:ss")));
            Methods.a(sbU.toString());
            eZServerUpdateContents2.finish();
            Log.d("XCIPTV_TAG", "EZServerUpdateContents processPorgrammeData Completed1 -- Updatecontents");
            if (CategoriesActivity.d(eZServerUpdateContents2.f12923f, j.AppCompatTheme_windowMinWidthMinor)) {
                Log.d("XCIPTV_TAG", "EZServerUpdateContents JobScheduler is Running");
                return;
            }
            Log.d("XCIPTV_TAG", "EZServerUpdateContents JobScheduler is not Running");
            Log.d("XCIPTV_TAG", "EZServerUpdateContents JobScheduler Started");
            CategoriesActivity.f(eZServerUpdateContents2.f12923f);
        }

        @Override // android.os.AsyncTask
        public void onPreExecute() {
            super.onPreExecute();
        }
    }

    public class e extends AsyncTask<Void, Integer, Long> {
        public e() {
        }

        @Override // android.os.AsyncTask
        public Long doInBackground(Void[] voidArr) {
            String str;
            EZServerUpdateContents eZServerUpdateContents = EZServerUpdateContents.this;
            eZServerUpdateContents.f12927j = null;
            eZServerUpdateContents.f12927j = new ArrayList<>();
            EZServerUpdateContents eZServerUpdateContents2 = EZServerUpdateContents.this;
            eZServerUpdateContents2.r = null;
            eZServerUpdateContents2.r = new JSONArray();
            StringBuilder sb = new StringBuilder();
            c.a.a.a.a.K(EZServerUpdateContents.this.f12922e.f11752e, sb, "/server/get_series?token=");
            sb.append(Encrypt.a(EZServerUpdateContents.this.f12919b.getString("token", null)));
            sb.append("&position=0&limit=1000");
            String strReplaceAll = sb.toString().replaceAll(" ", "%20").replaceAll("[\\r\\n]+", HttpUrl.FRAGMENT_ENCODE_SET);
            Log.d("XCIPTV_TAG", strReplaceAll);
            try {
                String[] strArrSplit = new c.f.a.n5.e().a(strReplaceAll).replaceAll("series=", "serieslist--series=").split("serieslist--");
                for (int i2 = 1; i2 < strArrSplit.length; i2++) {
                    EZServerUpdateContents.this.v++;
                    String[] strArrSplit2 = strArrSplit[i2].split("img=")[1].split("\\n");
                    if (strArrSplit2.length > 0) {
                        str = strArrSplit2[0];
                        if (str.toLowerCase().contains("file")) {
                            str = Encrypt.a(EZServerUpdateContents.this.f12922e.f11752e) + str.replaceAll("file:/", HttpUrl.FRAGMENT_ENCODE_SET);
                        }
                    } else {
                        str = HttpUrl.FRAGMENT_ENCODE_SET;
                    }
                    String[] strArrSplit3 = strArrSplit[i2].split("\\n");
                    HashMap<String, String> map = new HashMap<>();
                    map.put("num", String.valueOf(EZServerUpdateContents.this.v));
                    map.put("name", strArrSplit3[0].replaceAll("series=", HttpUrl.FRAGMENT_ENCODE_SET));
                    map.put("series_id", String.valueOf(EZServerUpdateContents.this.v));
                    map.put("cover", str);
                    map.put("plot", HttpUrl.FRAGMENT_ENCODE_SET);
                    map.put("cast", HttpUrl.FRAGMENT_ENCODE_SET);
                    map.put("director", HttpUrl.FRAGMENT_ENCODE_SET);
                    map.put("genre", HttpUrl.FRAGMENT_ENCODE_SET);
                    map.put("releaseDate", HttpUrl.FRAGMENT_ENCODE_SET);
                    map.put("last_modified", HttpUrl.FRAGMENT_ENCODE_SET);
                    map.put("rating", HttpUrl.FRAGMENT_ENCODE_SET);
                    map.put("rating_5based", HttpUrl.FRAGMENT_ENCODE_SET);
                    map.put("backdrop_path", HttpUrl.FRAGMENT_ENCODE_SET);
                    map.put("youtube_trailer", HttpUrl.FRAGMENT_ENCODE_SET);
                    map.put("episode_run_time", strArrSplit3[3].replaceAll("season_no=", HttpUrl.FRAGMENT_ENCODE_SET));
                    map.put("category_id", strArrSplit3[1].replaceAll("category=", HttpUrl.FRAGMENT_ENCODE_SET));
                    EZServerUpdateContents.this.f12927j.add(map);
                }
            } catch (Exception unused) {
                Log.d("XCIPTV_TAG", "Get Series List Exception");
            }
            EZServerUpdateContents.this.r = new JSONArray((Collection) EZServerUpdateContents.this.f12927j);
            return null;
        }

        @Override // android.os.AsyncTask
        public void onCancelled() {
            super.onCancelled();
        }

        @Override // android.os.AsyncTask
        public void onPostExecute(Long l) throws Throwable {
            super.onPostExecute(l);
            if (EZServerUpdateContents.this.r.length() > 0) {
                EZServerUpdateContents eZServerUpdateContents = EZServerUpdateContents.this;
                eZServerUpdateContents.f12921d.u(eZServerUpdateContents.r);
            }
            EZServerUpdateContents.this.new d(null).execute(new Void[0]);
        }

        @Override // android.os.AsyncTask
        public void onPreExecute() {
            super.onPreExecute();
            EZServerUpdateContents eZServerUpdateContents = EZServerUpdateContents.this;
            eZServerUpdateContents.G = true;
            eZServerUpdateContents.z.setText(eZServerUpdateContents.f12923f.getString(R.string.xc_updating));
            EZServerUpdateContents eZServerUpdateContents2 = EZServerUpdateContents.this;
            eZServerUpdateContents2.y.setText(eZServerUpdateContents2.f12923f.getString(R.string.xc_now_updating_series));
            EZServerUpdateContents.this.A.setVisibility(0);
        }
    }

    public class f extends AsyncTask<Void, Void, Void> {
        public f(a aVar) {
        }

        @Override // android.os.AsyncTask
        public Void doInBackground(Void[] voidArr) {
            EZServerUpdateContents eZServerUpdateContents = EZServerUpdateContents.this;
            eZServerUpdateContents.k = null;
            eZServerUpdateContents.o = null;
            eZServerUpdateContents.k = new ArrayList<>();
            EZServerUpdateContents.this.o = new JSONArray();
            StringBuilder sb = new StringBuilder();
            c.a.a.a.a.K(EZServerUpdateContents.this.f12922e.f11752e, sb, "/server/get_channel_category?token=");
            sb.append(Encrypt.a(EZServerUpdateContents.this.f12919b.getString("token", null)));
            String strReplaceAll = sb.toString().replaceAll(" ", "%20").replaceAll("[\\r\\n]+", HttpUrl.FRAGMENT_ENCODE_SET);
            c.a.a.a.a.J("EZServerUpdateContents ", strReplaceAll, "XCIPTV_TAG");
            try {
                String[] strArrSplit = new c.f.a.n5.e().a(strReplaceAll).split("\\n");
                for (int i2 = 0; i2 < strArrSplit.length; i2++) {
                    HashMap<String, String> map = new HashMap<>();
                    map.put("category_id", strArrSplit[i2].replaceAll("category=", HttpUrl.FRAGMENT_ENCODE_SET));
                    map.put("category_name", strArrSplit[i2].replaceAll("category=", HttpUrl.FRAGMENT_ENCODE_SET));
                    map.put("parent_id", "0");
                    EZServerUpdateContents.this.k.add(map);
                }
            } catch (Exception unused) {
            }
            EZServerUpdateContents.this.o = new JSONArray((Collection) EZServerUpdateContents.this.k);
            return null;
        }

        @Override // android.os.AsyncTask
        public void onPostExecute(Void r5) {
            super.onPostExecute(r5);
            Log.d("XCIPTV_TAG", "EZServerUpdateContents -----Completed - TV Categories added to Local Databse");
            TextView textView = EZServerUpdateContents.this.w;
            c.a.a.a.a.B(EZServerUpdateContents.this.f12923f, R.string.xc_completed, new StringBuilder(), "!", textView);
            if (EZServerUpdateContents.this.o.length() > 0) {
                EZServerUpdateContents eZServerUpdateContents = EZServerUpdateContents.this;
                eZServerUpdateContents.f12921d.I(eZServerUpdateContents.o);
            }
            EZServerUpdateContents.this.new h(null).execute(new Void[0]);
        }

        @Override // android.os.AsyncTask
        public void onPreExecute() {
            super.onPreExecute();
            EZServerUpdateContents eZServerUpdateContents = EZServerUpdateContents.this;
            eZServerUpdateContents.y.setText(eZServerUpdateContents.f12923f.getString(R.string.xc_now_updating_live_tv));
        }
    }

    public class g extends AsyncTask<Void, Integer, Long> {
        public g() {
        }

        @Override // android.os.AsyncTask
        public Long doInBackground(Void[] voidArr) {
            String str;
            EZServerUpdateContents eZServerUpdateContents = EZServerUpdateContents.this;
            eZServerUpdateContents.f12925h = null;
            eZServerUpdateContents.f12925h = new ArrayList<>();
            EZServerUpdateContents eZServerUpdateContents2 = EZServerUpdateContents.this;
            eZServerUpdateContents2.n = null;
            eZServerUpdateContents2.n = new JSONArray();
            StringBuilder sb = new StringBuilder();
            c.a.a.a.a.K(EZServerUpdateContents.this.f12922e.f11752e, sb, "/server/get_channel_list?token=");
            sb.append(Encrypt.a(EZServerUpdateContents.this.f12919b.getString("token", null)));
            sb.append("&mine=1");
            String strReplaceAll = sb.toString().replaceAll(" ", "%20").replaceAll("[\\r\\n]+", HttpUrl.FRAGMENT_ENCODE_SET);
            c.a.a.a.a.J("EZServerUpdateContents ", strReplaceAll, "XCIPTV_TAG");
            try {
                String[] strArrSplit = new c.f.a.n5.e().a(strReplaceAll).replaceAll("CH=", "channel--CH=").split("channel--");
                for (int i2 = 1; i2 < strArrSplit.length; i2++) {
                    String[] strArrSplit2 = strArrSplit[i2].split("\\n");
                    HashMap<String, String> map = new HashMap<>();
                    map.put("num", strArrSplit2[0].replaceAll("CH=", HttpUrl.FRAGMENT_ENCODE_SET));
                    map.put("stream_id", String.valueOf(i2));
                    map.put("name", strArrSplit2[1].replaceAll("name=", HttpUrl.FRAGMENT_ENCODE_SET));
                    map.put("stream_type", "live");
                    map.put("epg_channel_id", HttpUrl.FRAGMENT_ENCODE_SET);
                    map.put("added", HttpUrl.FRAGMENT_ENCODE_SET);
                    map.put("custom_sid", "0");
                    map.put("tv_archive", HttpUrl.FRAGMENT_ENCODE_SET);
                    map.put("tv_archive_duration", HttpUrl.FRAGMENT_ENCODE_SET);
                    String[] strArrSplit3 = strArrSplit[i2].split("icon=")[1].split("\\n");
                    if (strArrSplit3.length > 0) {
                        str = strArrSplit3[0];
                        if (str.toLowerCase().contains("file")) {
                            str = Encrypt.a(EZServerUpdateContents.this.f12922e.f11752e) + str.replaceAll("file:/", HttpUrl.FRAGMENT_ENCODE_SET);
                        }
                    } else {
                        str = HttpUrl.FRAGMENT_ENCODE_SET;
                    }
                    map.put("stream_icon", str);
                    map.put("category_id", strArrSplit2[4].replaceAll("category=", HttpUrl.FRAGMENT_ENCODE_SET));
                    map.put("status", strArrSplit2[6].replaceAll("status=", HttpUrl.FRAGMENT_ENCODE_SET));
                    map.put("direct_source", (EZServerUpdateContents.this.u + ":" + EZServerUpdateContents.this.t + "/" + strArrSplit2[1].replaceAll("name=", HttpUrl.FRAGMENT_ENCODE_SET) + "?u=" + Encrypt.a(EZServerUpdateContents.this.f12922e.f11750c) + ":p=" + Encrypt.a(EZServerUpdateContents.this.f12922e.f11751d)).replaceAll("\n", HttpUrl.FRAGMENT_ENCODE_SET).replace("\r", HttpUrl.FRAGMENT_ENCODE_SET).replaceAll(" ", "%20"));
                    EZServerUpdateContents.this.f12925h.add(map);
                }
            } catch (Exception unused) {
            }
            EZServerUpdateContents.this.n = new JSONArray((Collection) EZServerUpdateContents.this.f12925h);
            return null;
        }

        @Override // android.os.AsyncTask
        public void onCancelled() {
            super.onCancelled();
        }

        @Override // android.os.AsyncTask
        public void onPostExecute(Long l) throws Throwable {
            super.onPostExecute(l);
            TextView textView = EZServerUpdateContents.this.w;
            c.a.a.a.a.B(EZServerUpdateContents.this.f12923f, R.string.xc_completed, new StringBuilder(), "!", textView);
            if (EZServerUpdateContents.this.n.length() > 0) {
                EZServerUpdateContents eZServerUpdateContents = EZServerUpdateContents.this;
                eZServerUpdateContents.f12921d.l(eZServerUpdateContents.n);
            }
            EZServerUpdateContents.this.new f(null).execute(new Void[0]);
        }

        @Override // android.os.AsyncTask
        public void onPreExecute() {
            super.onPreExecute();
            EZServerUpdateContents.this.f12921d.V();
            EZServerUpdateContents eZServerUpdateContents = EZServerUpdateContents.this;
            eZServerUpdateContents.w.setText(eZServerUpdateContents.f12923f.getString(R.string.xc_updating));
            EZServerUpdateContents.this.A.setVisibility(0);
            EZServerUpdateContents eZServerUpdateContents2 = EZServerUpdateContents.this;
            eZServerUpdateContents2.y.setText(eZServerUpdateContents2.f12923f.getString(R.string.xc_now_updating_live_tv));
        }
    }

    public class h extends AsyncTask<Void, Void, Void> {
        public h(a aVar) {
        }

        @Override // android.os.AsyncTask
        public Void doInBackground(Void[] voidArr) {
            EZServerUpdateContents eZServerUpdateContents = EZServerUpdateContents.this;
            eZServerUpdateContents.l = null;
            eZServerUpdateContents.q = null;
            eZServerUpdateContents.l = new ArrayList<>();
            EZServerUpdateContents.this.q = new JSONArray();
            StringBuilder sb = new StringBuilder();
            c.a.a.a.a.K(EZServerUpdateContents.this.f12922e.f11752e, sb, "/server/get_movie_category?token=");
            sb.append(Encrypt.a(EZServerUpdateContents.this.f12919b.getString("token", null)));
            String strReplaceAll = sb.toString().replaceAll(" ", "%20").replaceAll("[\\r\\n]+", HttpUrl.FRAGMENT_ENCODE_SET);
            c.a.a.a.a.J("EZServerUpdateContents ", strReplaceAll, "XCIPTV_TAG");
            try {
                String[] strArrSplit = new c.f.a.n5.e().a(strReplaceAll).split("\\n");
                for (int i2 = 0; i2 < strArrSplit.length; i2++) {
                    HashMap<String, String> map = new HashMap<>();
                    map.put("category_id", strArrSplit[i2].replaceAll("category=", HttpUrl.FRAGMENT_ENCODE_SET));
                    map.put("category_name", strArrSplit[i2].replaceAll("category=", HttpUrl.FRAGMENT_ENCODE_SET));
                    map.put("parent_id", "0");
                    EZServerUpdateContents.this.l.add(map);
                }
            } catch (Exception unused) {
            }
            EZServerUpdateContents.this.q = new JSONArray((Collection) EZServerUpdateContents.this.l);
            EZServerUpdateContents eZServerUpdateContents2 = EZServerUpdateContents.this;
            eZServerUpdateContents2.f12921d.U(eZServerUpdateContents2.q);
            SQLiteDatabase writableDatabase = EZServerUpdateContents.this.f12921d.getWritableDatabase();
            writableDatabase.delete("vods", null, null);
            writableDatabase.close();
            return null;
        }

        @Override // android.os.AsyncTask
        public void onPostExecute(Void r6) {
            super.onPostExecute(r6);
            for (int i2 = 0; i2 < EZServerUpdateContents.this.q.length(); i2++) {
                EZServerUpdateContents eZServerUpdateContents = EZServerUpdateContents.this;
                eZServerUpdateContents.E = i2;
                if (i2 == eZServerUpdateContents.q.length() - 1) {
                    EZServerUpdateContents.this.F = true;
                    Log.d("XCIPTV_TAG", "EZServerUpdateContents isVodDownloadFished ------- True");
                } else {
                    Log.d("XCIPTV_TAG", "EZServerUpdateContents isVodDownloadFished ------- False");
                }
                try {
                    new Handler().postDelayed(new c.f.a.m5.a(this, EZServerUpdateContents.this.q.getJSONObject(i2).getString("category_name")), 2000L);
                } catch (JSONException e2) {
                    e2.printStackTrace();
                }
            }
            TextView textView = EZServerUpdateContents.this.x;
            c.a.a.a.a.B(EZServerUpdateContents.this.f12923f, R.string.xc_updating, new StringBuilder(), "!", textView);
            Log.d("XCIPTV_TAG", "EZServerUpdateContents -----Completed - All VOD Categoires added to Local Databse");
        }

        @Override // android.os.AsyncTask
        public void onPreExecute() {
            super.onPreExecute();
            EZServerUpdateContents eZServerUpdateContents = EZServerUpdateContents.this;
            eZServerUpdateContents.y.setText(eZServerUpdateContents.f12923f.getString(R.string.xc_now_updating_vod));
        }
    }

    public class i extends AsyncTask<String, Integer, Long> {
        public i(a aVar) {
        }

        @Override // android.os.AsyncTask
        public Long doInBackground(String[] strArr) {
            String str;
            String[] strArr2 = strArr;
            EZServerUpdateContents eZServerUpdateContents = EZServerUpdateContents.this;
            eZServerUpdateContents.f12926i = null;
            eZServerUpdateContents.p = null;
            eZServerUpdateContents.f12926i = new ArrayList<>();
            EZServerUpdateContents.this.p = new JSONArray();
            StringBuilder sb = new StringBuilder();
            c.a.a.a.a.K(EZServerUpdateContents.this.f12922e.f11752e, sb, "/server/get_movie_list?token=");
            sb.append(Encrypt.a(EZServerUpdateContents.this.f12919b.getString("token", null)));
            sb.append("&category=");
            sb.append(strArr2[0]);
            String strReplaceAll = sb.toString().replaceAll(" ", "%20").replaceAll("[\\r\\n]+", HttpUrl.FRAGMENT_ENCODE_SET);
            Log.d("XCIPTV_TAG", "EZServerUpdateContents " + strReplaceAll);
            JSONArray jSONArray = new JSONArray();
            try {
                String[] strArrSplit = new c.f.a.n5.e().a(strReplaceAll).replaceAll("name=", "vod----name=").split("vod----");
                int i2 = 1;
                int i3 = 1;
                while (i3 < strArrSplit.length) {
                    EZServerUpdateContents.this.v += i2;
                    String[] strArrSplit2 = strArrSplit[i3].split("img=")[i2].split("\\n");
                    if (strArrSplit2.length > 0) {
                        str = strArrSplit2[0];
                        if (str.toLowerCase().contains("file")) {
                            str = Encrypt.a(EZServerUpdateContents.this.f12922e.f11752e) + str.replaceAll("file:/", HttpUrl.FRAGMENT_ENCODE_SET);
                        }
                    } else {
                        str = HttpUrl.FRAGMENT_ENCODE_SET;
                    }
                    String[] strArrSplit3 = strArrSplit[i3].split("\\n");
                    HashMap<String, String> map = new HashMap<>();
                    map.put("num", String.valueOf(EZServerUpdateContents.this.v));
                    map.put("stream_id", String.valueOf(EZServerUpdateContents.this.v));
                    map.put("name", strArrSplit3[0].replaceAll("name=", HttpUrl.FRAGMENT_ENCODE_SET));
                    map.put("stream_type", "video");
                    map.put("stream_icon", str);
                    map.put("rating", HttpUrl.FRAGMENT_ENCODE_SET);
                    map.put("rating_5based", HttpUrl.FRAGMENT_ENCODE_SET);
                    map.put("added", HttpUrl.FRAGMENT_ENCODE_SET);
                    map.put("container_extension", HttpUrl.FRAGMENT_ENCODE_SET);
                    map.put("custom_sid", HttpUrl.FRAGMENT_ENCODE_SET);
                    map.put("category_id", strArr2[0]);
                    map.put("direct_source", (EZServerUpdateContents.this.u + ":" + EZServerUpdateContents.this.t + "/" + strArrSplit3[0].replaceAll("name=", HttpUrl.FRAGMENT_ENCODE_SET) + "?u=" + Encrypt.a(EZServerUpdateContents.this.f12922e.f11750c) + ":p=" + Encrypt.a(EZServerUpdateContents.this.f12922e.f11751d)).replaceAll("\n", HttpUrl.FRAGMENT_ENCODE_SET).replace("\r", HttpUrl.FRAGMENT_ENCODE_SET).replaceAll(" ", "%20"));
                    EZServerUpdateContents.this.f12926i.add(map);
                    i3++;
                    i2 = 1;
                }
                jSONArray = new JSONArray((Collection) EZServerUpdateContents.this.f12926i);
            } catch (Exception unused) {
            }
            EZServerUpdateContents eZServerUpdateContents2 = EZServerUpdateContents.this;
            eZServerUpdateContents2.p = jSONArray;
            eZServerUpdateContents2.f12921d.T(jSONArray);
            return null;
        }

        @Override // android.os.AsyncTask
        public void onCancelled() {
            super.onCancelled();
        }

        @Override // android.os.AsyncTask
        public void onPostExecute(Long l) {
            super.onPostExecute(l);
            EZServerUpdateContents eZServerUpdateContents = EZServerUpdateContents.this;
            if (eZServerUpdateContents.F) {
                eZServerUpdateContents.A.setVisibility(4);
                EZServerUpdateContents eZServerUpdateContents2 = EZServerUpdateContents.this;
                if (eZServerUpdateContents2.G) {
                    return;
                }
                eZServerUpdateContents2.new e().execute(new Void[0]);
            }
        }

        @Override // android.os.AsyncTask
        public void onPreExecute() {
            super.onPreExecute();
            EZServerUpdateContents eZServerUpdateContents = EZServerUpdateContents.this;
            eZServerUpdateContents.x.setText(eZServerUpdateContents.f12923f.getString(R.string.xc_updating));
            EZServerUpdateContents eZServerUpdateContents2 = EZServerUpdateContents.this;
            eZServerUpdateContents2.y.setText(eZServerUpdateContents2.f12923f.getString(R.string.xc_now_updating_vod));
        }
    }

    public EZServerUpdateContents() {
        new ArrayList();
        new ArrayList();
        new ArrayList();
        new ArrayList();
        new ArrayList();
        new ArrayList();
        this.F = false;
        this.G = false;
    }

    public final void a(String str) {
        View viewInflate = LayoutInflater.from(this.f12923f).inflate(R.layout.xcip_dialog_single_btn, (ViewGroup) null);
        AlertDialog alertDialogCreate = new AlertDialog.Builder(this.f12923f).create();
        ((TextView) c.a.a.a.a.x(alertDialogCreate.getWindow(), new ColorDrawable(Color.parseColor("#99000000")), alertDialogCreate, viewInflate, R.id.txt_title_xd)).setText(str);
        Button button = (Button) viewInflate.findViewById(R.id.button_yes);
        button.setText(this.f12923f.getString(R.string.xc_ok));
        button.setOnClickListener(new b(alertDialogCreate));
        alertDialogCreate.show();
    }

    public final void b() {
        if (!CategoriesActivity.d(this.f12923f, j.AppCompatTheme_windowMinWidthMinor)) {
            Log.d("XCIPTV_TAG", "EZServerUpdateContents JobScheduler is Not Running");
        } else {
            Log.d("XCIPTV_TAG", "EZServerUpdateContents JobScheduler is Running");
            ((JobScheduler) this.f12923f.getSystemService("jobscheduler")).cancel(j.AppCompatTheme_windowMinWidthMinor);
        }
    }

    @Override // android.app.Activity
    public void onBackPressed() {
        if (this.B.equals("yes")) {
            Config.p = 0;
            finish();
        }
    }

    @Override // android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.activity_update_ezs_contents);
        Log.d("XCIPTV_TAG", "-----------Calling EZServerUpdateContents---------------");
        this.f12919b = this.f12923f.getSharedPreferences(Config.f12959f, 0);
        this.f12920c = new c.f.a.g5.b(this.f12923f);
        this.f12921d = new c.f.a.g5.h(this.f12923f);
        new c.f.a.g5.c(this.f12923f);
        this.f12922e = this.f12920c.U(Config.y);
        this.w = (TextView) findViewById(R.id.txt_tv_status);
        this.x = (TextView) findViewById(R.id.txt_vod_status);
        this.z = (TextView) findViewById(R.id.txt_series_status);
        this.y = (TextView) findViewById(R.id.txt_info);
        this.f12924g = (Button) findViewById(R.id.btn_cancel);
        String[] strArrSplit = Encrypt.a(this.f12922e.f11752e).split(":");
        this.u = strArrSplit[0] + ":" + strArrSplit[1];
        ProgressBar progressBar = (ProgressBar) findViewById(R.id.progressBar);
        this.A = progressBar;
        progressBar.setVisibility(8);
        if (Methods.b0(this.f12923f)) {
            this.B = "no";
            this.f12924g.setEnabled(false);
            this.f12924g.setText(this.f12923f.getString(R.string.xc_please_wait));
            Config.p = 0;
            b();
            if (Config.p == 0) {
                SharedPreferences.Editor editorEdit = this.f12919b.edit();
                if (this.f12919b.contains("tvvodseries_dl_time")) {
                    editorEdit.remove("tvvodseries_dl_time").commit();
                }
                if (this.f12919b.contains("epg_dl_time")) {
                    editorEdit.remove("epg_dl_time").commit();
                }
                editorEdit.apply();
                Config.p = 1;
                new c().execute(new Void[0]);
                Methods.a("Content update started! - " + Methods.O(new SimpleDateFormat("MM/dd/yyyy HH:mm:ss")));
            } else {
                a(this.f12923f.getString(R.string.xc_another_process_running));
            }
        } else {
            a("Please check your internet connection.");
            this.f12924g.setEnabled(true);
            this.f12924g.setText(this.f12923f.getString(R.string.xc_close));
        }
        this.f12924g.setOnClickListener(new a());
        b();
    }
}
