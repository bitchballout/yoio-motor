package com.pedroca.yoio.motor;
import java.security.SecureRandom;
import java.text.Normalizer;
import java.text.SimpleDateFormat;
import java.util.*;
/** Comandos de sorte estilo zap bot: chance, dado, moeda, ship. Regras, sem IA. */
public final class Sorte {
    private static final SecureRandom SR=new SecureRandom();
    private Sorte(){}
    public static int porcentagem(){ return SR.nextInt(101); }
    public static int dado(int lados){ if(lados<2)lados=2; if(lados>1000)lados=1000; return 1+SR.nextInt(lados); }
    public static boolean moedaCara(){ return SR.nextBoolean(); }
    public static long numero(long lo,long hi){ if(hi<lo){long t=lo;lo=hi;hi=t;} if(hi-lo>1000000)hi=lo+1000000; return lo+(long)(SR.nextDouble()*(hi-lo+1)); }
    public static <T> T escolhe(List<T> opcoes){ return opcoes.get(SR.nextInt(opcoes.size())); }
    static String norm(String s){ return Normalizer.normalize(s==null?"":s.toLowerCase(Locale.US),Normalizer.Form.NFD).replaceAll("\\p{M}","").trim(); }
    /** Ship consistente: mesmos nomes = mesmo % no mesmo dia, ordem nao importa. */
    public static int ship(String a,String b){ return ship(a,b,new Date()); }
    public static int ship(String a,String b,Date dia){
        String x=norm(a),y=norm(b); if(x.compareTo(y)>0){String t=x;x=y;y=t;}
        String d=new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(dia);
        int h=(x+"+"+y+"|"+d).hashCode(); if(h<0)h=-h; return h%101;
    }
    public static String faixa(int pct){
        if(pct<=10)return "quase nada"; if(pct<=35)return "difícil, mas não impossível";
        if(pct<=65)return "meio a meio"; if(pct<=90)return "bem provável"; return "praticamente certo";
    }
    public static String chance(String coisa,int pct){
        String c=coisa==null||coisa.trim().isEmpty()?"isso acontecer":coisa.trim();
        return pct+"% de chance de "+c+" — "+faixa(pct)+".";
    }
    public static String senhaLocal(){ StringBuilder sb=new StringBuilder(); for(int i=0;i<8;i++)sb.append(SR.nextInt(10)); return sb.toString(); }
    public static final String[] COMANDOS={"!chance","!dado","!moeda","!escolhe","!numero","!sorteio","!ship","!sorte","!azar","!nivel","!qi","!beleza","!crush","!senha","!status"};
}
