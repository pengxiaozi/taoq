package com.taoq.ledger;

import android.app.*;
import android.os.*;
import android.content.*;
import android.speech.RecognizerIntent;
import android.view.*;
import android.widget.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import java.text.*;
import java.util.*;

public class MainActivity extends Activity {
    int pink=Color.rgb(255,240,244), ink=Color.rgb(67,48,56), rose=Color.rgb(207,83,123);
    LinearLayout root, list; EditText amount, note; TextView balance, totals; boolean english=false;
    ArrayList<String> records=new ArrayList<>(); ArrayList<Double> values=new ArrayList<>(); ArrayList<Boolean> refunds=new ArrayList<>();
    @Override public void onCreate(Bundle b){super.onCreate(b); getWindow().setStatusBarColor(pink);getWindow().setNavigationBarColor(pink);getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR); render();}
    String s(String zh,String en){return english?en:zh;}
    GradientDrawable bg(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(radius);return d;}
    TextView text(String t,int size,boolean bold){TextView v=new TextView(this);v.setText(t);v.setTextSize(size);v.setTextColor(ink);if(bold)v.setTypeface(null,Typeface.BOLD);return v;}
    void render(){
        root=new LinearLayout(this);root.setOrientation(1);root.setPadding(22,22,22,16);root.setBackgroundColor(pink); ScrollView sc=new ScrollView(this);sc.addView(root);setContentView(sc);
        LinearLayout top=new LinearLayout(this);top.setGravity(Gravity.CENTER_VERTICAL);TextView title=text(s("桃账","Taoq Ledger"),26,true);top.addView(title,new LinearLayout.LayoutParams(0,-2,1)); Button settings=button("⚙ "+s("设置","Settings"));top.addView(settings);root.addView(top);
        settings.setOnClickListener(v->{String[] opts={s("中文","Chinese"),s("English","English")};new AlertDialog.Builder(this).setTitle(s("语言","Language")).setItems(opts,(d,w)->{english=w==1;render();}).show();});
        TextView sub=text(s("每天一笔，心里有数","A little clarity, every day"),14,false);sub.setPadding(0,5,0,16);root.addView(sub);
        LinearLayout card=new LinearLayout(this);card.setOrientation(1);card.setPadding(18,18,18,18);card.setBackground(bg(Color.WHITE,28));TextView label=text(s("本月净结余","MONTHLY BALANCE"),14,false);card.addView(label);balance=text("¥0.00",32,true);balance.setPadding(0,7,0,10);card.addView(balance);totals=text("",14,false);card.addView(totals);root.addView(card);
        TextView h=text(s("快速记一笔","Quick entry"),20,true);h.setPadding(0,22,0,10);root.addView(h);
        LinearLayout row=new LinearLayout(this);amount=new EditText(this);amount.setSingleLine();amount.setInputType(8194);amount.setHint(s("金额  0.00","Amount  0.00"));row.addView(amount,new LinearLayout.LayoutParams(0,54,1));Button voice=button("🎙");row.addView(voice);root.addView(row);
        note=new EditText(this);note.setSingleLine();note.setHint(s("例如：午餐","e.g. Lunch"));root.addView(note);
        LinearLayout actions=new LinearLayout(this);Button expense=button(s("− 支出","− Expense")), income=button(s("＋ 收入","＋ Income")), refund=button(s("↩ 退款","↩ Refund"));actions.addView(expense,new LinearLayout.LayoutParams(0,50,1));actions.addView(income,new LinearLayout.LayoutParams(0,50,1));actions.addView(refund,new LinearLayout.LayoutParams(0,50,1));root.addView(actions);
        expense.setOnClickListener(v->add(-1,false));income.setOnClickListener(v->add(1,false));refund.setOnClickListener(v->add(1,true));voice.setOnClickListener(v->speak());
        TextView rh=text(s("最近记录","Recent entries"),20,true);rh.setPadding(0,22,0,8);root.addView(rh);list=new LinearLayout(this);list.setOrientation(1);root.addView(list);refresh();
    }
    Button button(String label){Button b=new Button(this);b.setText(label);b.setTextColor(rose);b.setAllCaps(false);b.setBackground(bg(Color.WHITE,22));return b;}
    void add(int sign,boolean refund){try{double x=Double.parseDouble(amount.getText().toString().trim());if(x<=0)throw new Exception();x=Math.round(x*100)/100.0;String n=note.getText().toString().trim();if(n.isEmpty())n=refund?s("退款","Refund"):sign<0?s("支出","Expense"):s("收入","Income");values.add(x*sign);refunds.add(refund);records.add(new SimpleDateFormat("MM-dd HH:mm",english?Locale.US:Locale.CHINA).format(new Date())+"  "+n+(refund?" · "+s("退款","Refund"):"") );amount.setText("");note.setText("");refresh();}catch(Exception e){amount.setError(s("请输入有效金额","Enter a valid amount"));}}
    void refresh(){if(list==null)return;double inc=0,out=0,ref=0;for(int i=0;i<values.size();i++){double v=values.get(i);if(refunds.get(i))ref+=v;else if(v>=0)inc+=v;else out-=v;}balance.setText(String.format(Locale.US,"¥%.2f",inc-out+ref));totals.setText(s("收入 ","Income ")+String.format(Locale.US,"%.2f",inc)+"   "+s("支出 ","Expense ")+String.format(Locale.US,"%.2f",out)+"   "+s("退款 ","Refund ")+String.format(Locale.US,"%.2f",ref));list.removeAllViews();for(int i=records.size()-1;i>=0;i--){LinearLayout r=new LinearLayout(this);r.setPadding(12,12,12,12);r.setBackground(bg(Color.WHITE,18));TextView l=text(records.get(i),15,false);r.addView(l,new LinearLayout.LayoutParams(0,-2,1));TextView v=text(String.format(Locale.US,"%s¥%.2f",values.get(i)>=0?"+":"−",Math.abs(values.get(i))),16,true);r.addView(v);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=7;list.addView(r,lp);}}
    void speak(){try{Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);i.putExtra(RecognizerIntent.EXTRA_LANGUAGE,english?"en-US":"zh-CN");i.putExtra(RecognizerIntent.EXTRA_PROMPT,s("说出金额和用途，例如午餐花了25元","Say amount and purpose, e.g. lunch cost 25 yuan"));startActivityForResult(i,10);}catch(Exception e){new AlertDialog.Builder(this).setMessage(s("设备未提供语音识别服务，可使用键盘语音输入。","Speech recognition is unavailable; try keyboard voice input.")).setPositiveButton("OK",null).show();}}
    @Override protected void onActivityResult(int req,int res,Intent data){super.onActivityResult(req,res,data);if(req==10&&res==RESULT_OK&&data!=null){ArrayList<String> a=data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);if(a!=null&&!a.isEmpty()){String said=a.get(0);java.util.regex.Matcher m=java.util.regex.Pattern.compile("(\\d+(?:\\.\\d{1,2})?)").matcher(said);if(m.find()){amount.setText(m.group(1));note.setText(said.replace(m.group(1),"").replaceAll("[元块钱]"," ").trim());}}}}
}
