package com.lyu323.vpnhub;
import android.app.*; import android.content.*; import android.graphics.*; import android.os.*;
import android.view.*; import android.widget.*; import org.json.*;
import java.io.*; import java.util.*;
public class MainActivity extends Activity {
    JSONArray cat = new JSONArray(); String group = "全部";
    LinearLayout box; TextView status;
    protected void onCreate(Bundle b){ super.onCreate(b);
        try { cat = new JSONArray(load("catalog.json")); } catch(Exception e){}
        LinearLayout root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#F5F6FA"));
        TextView h = new TextView(this); h.setText("VPN工具中文导航台"); h.setTextSize(22);
        h.setTypeface(Typeface.DEFAULT_BOLD); h.setTextColor(Color.parseColor("#1B2430"));
        h.setPadding(28,34,28,6); root.addView(h);
        TextView sub = new TextView(this); sub.setText("20 个官方原包 · 已静态审计 · 全中文索引");
        sub.setTextSize(13); sub.setTextColor(Color.parseColor("#7A8492")); sub.setPadding(28,0,28,18); root.addView(sub);
        status = new TextView(this); status.setTextSize(12); status.setTextColor(Color.parseColor("#2E7D5B"));
        status.setPadding(28,0,28,12); root.addView(status);
        HorizontalScrollView hs = new HorizontalScrollView(this); hs.setHorizontalScrollBarEnabled(false);
        final LinearLayout tabs = new LinearLayout(this); tabs.setOrientation(LinearLayout.HORIZONTAL);
        hs.addView(tabs); root.addView(hs);
        final LinkedHashSet<String> gs = new LinkedHashSet<>(); gs.add("全部");
        for(int i=0;i<cat.length();i++) gs.add(cat.optJSONObject(i).optString("group"));
        for(final String g: gs){
            final TextView t=new TextView(this); t.setText(g); t.setTextSize(14); t.setPadding(22,14,22,14);
            t.setBackgroundDrawable(round(g.equals(group)?"#2C6BED":"#FFFFFF"));
            t.setTextColor(Color.parseColor(g.equals(group)?"#FFFFFF":"#44506A"));
            t.setOnClickListener(new View.OnClickListener(){public void onClick(View v){ group=g;
                for(int i=0;i<tabs.getChildCount();i++){TextView q=(TextView)tabs.getChildAt(i);
                    boolean on=q.getText().toString().equals(group);
                    q.setBackgroundDrawable(round(on?"#2C6BED":"#FFFFFF"));
                    q.setTextColor(Color.parseColor(on?"#FFFFFF":"#44506A")); }
                render(); }});
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,-2); lp.setMargins(8,0,8,10); tabs.addView(t,lp);
        }
        ScrollView sv=new ScrollView(this); box=new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(18,4,18,40); sv.addView(box);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,0,1f); root.addView(sv,lp);
        setContentView(root); render(); updateStatus();
    }
    void updateStatus(){ int installed=0;
        for(int i=0;i<cat.length();i++) if(installed(cat.optJSONObject(i).optString("pkg"))) installed++;
        status.setText("已安装 "+installed+" / "+cat.length()+" 个收录应用 · 其余点卡片复制仓库地址"); }
    boolean installed(String pkg){ if(pkg==null||pkg.isEmpty())return false;
        try{ getPackageManager().getPackageInfo(pkg,0); return true; }catch(Exception e){ return false; } }
    void render(){ box.removeAllViews();
        for(int i=0;i<cat.length();i++){ final JSONObject o=cat.optJSONObject(i);
            if(!group.equals("全部")&&!group.equals(o.optString("group")))continue;
            LinearLayout c=new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL);
            c.setBackgroundDrawable(round("#FFFFFF")); c.setPadding(24,20,24,20);
            TextView n=new TextView(this); n.setText((installed(o.optString("pkg"))?"● ":"○ ")+o.optString("name"));
            n.setTextSize(16); n.setTypeface(Typeface.DEFAULT_BOLD); n.setTextColor(Color.parseColor("#1B2430")); c.addView(n);
            TextView meta=new TextView(this);
            meta.setText(o.optString("group")+" · "+o.optString("tag")+" · "+(o.optLong("size")/1048576)+"MB · ★"+o.optInt("stars")+" · "+(o.optString("lic").equals("NOASSERTION")?"见仓库":o.optString("lic")));
            meta.setTextSize(12); meta.setTextColor(Color.parseColor("#7A8492")); meta.setPadding(0,6,0,6); c.addView(meta);
            TextView tip=new TextView(this); tip.setText(o.optString("tip")+"\n"+o.optString("flag")+(o.optBoolean("debug")?" · 官方 debug 签名，只认官方原包":""));
            tip.setTextSize(13); tip.setTextColor(Color.parseColor("#44506A")); tip.setPadding(0,4,0,8); c.addView(tip);
            TextView act=new TextView(this); act.setText(installed(o.optString("pkg"))?"点此打开应用 →":"点此复制官方仓库地址 →");
            act.setTextSize(13); act.setTextColor(Color.parseColor("#2C6BED")); c.addView(act);
            c.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                String pkg=o.optString("pkg"); Intent it=installed(pkg)?getPackageManager().getLaunchIntentForPackage(pkg):null;
                if(it!=null){ try{ startActivity(it); }catch(Exception e){ toast("该应用没有启动界面（多为 LSPosed 模块，去管理器里启用）"); } }
                else { android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
                    cm.setPrimaryClip(ClipData.newPlainText("repo",o.optString("repo")));
                    toast("已复制官方仓库地址：\n"+o.optString("repo")); }
                updateStatus(); }});
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2); lp.setMargins(0,0,0,16); box.addView(c,lp);
        }
        TextView foot=new TextView(this); foot.setText("审计报告、SHA256SUMS、中文使用说明在合集里。\n各包签名不同，别互相覆盖；装前复核 SHA256。");
        foot.setTextSize(12); foot.setTextColor(Color.parseColor("#93A0B4")); foot.setPadding(10,20,10,10); box.addView(foot);
    }
    void toast(String s){ Toast.makeText(this,s,Toast.LENGTH_LONG).show(); }
    android.graphics.drawable.GradientDrawable round(String color){
        android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable();
        d.setColor(Color.parseColor(color)); d.setCornerRadius(22); return d; }
    String load(String f){ try{ InputStream is=getAssets().open(f); ByteArrayOutputStream o=new ByteArrayOutputStream();
        byte[] b=new byte[8192]; int n; while((n=is.read(b))>0)o.write(b,0,n); return o.toString("UTF-8"); }catch(Exception e){return "[]";} }
}
