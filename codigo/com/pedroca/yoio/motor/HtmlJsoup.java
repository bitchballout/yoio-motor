package com.pedroca.yoio.motor;
import java.util.*;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
/** 12.3 JSoup de verdade (jsoup 1.18.3, MIT, jar em libs/):
 * parseia o HTML da pesquisa com DOM em vez de so regex.
 * Tira boilerplate (script/style/nav/header/footer/aside/form),
 * escolhe article/main quando existe e junta paragrafos e
 * titulos com texto de verdade. Se o parse falhar ou render
 * pouco, quem chama cai pro extrator regex antigo (fallback). */
public final class HtmlJsoup{
 /** Texto principal da pagina, paragrafos separados por linha
  * em branco; "" se nao rendeu nada utilizavel. */
 public static String textoPrincipal(String html,String baseUrl){
  if(html==null||html.length()==0)return "";
  try{
   Document doc=Jsoup.parse(html,baseUrl==null?"":baseUrl);
   doc.select("script,style,noscript,nav,header,footer,aside,"
    +"form,iframe,svg,button,select,textarea,input").remove();
   Element raiz=doc.selectFirst("article");
   if(raiz==null)raiz=doc.selectFirst("main");
   if(raiz==null)raiz=doc.body();
   if(raiz==null)return "";
   List<String> paras=new ArrayList<String>();
   Set<String> vistos=new HashSet<String>();
   for(Element el:raiz.select("p,h1,h2,h3,li,blockquote")){
    String t=el.text().replaceAll("\\s+"," ").trim();
    boolean titulo=el.tagName().startsWith("h");
    if(titulo?(t.length()<8||t.length()>140):t.length()<40)continue;
    String chave=Normalizador.canonico(t);
    if(chave.length()==0||!vistos.add(chave))continue;
    paras.add(t);
    int total=0; for(String q:paras)total+=q.length();
    if(total>12000)break;}
   StringBuilder sb=new StringBuilder();
   for(String p:paras){
    if(sb.length()>0)sb.append("\n\n"); sb.append(p);}
   if(sb.length()>=200)return sb.toString().trim();
   String tudo=raiz.text().replaceAll("\\s+"," ").trim();
   return tudo.length()>sb.length()?tudo:sb.toString().trim();
  }catch(Throwable e){ return ""; }}
 /** Links absolutos da pagina (href resolvido contra a base). */
 public static List<String> links(String html,String baseUrl,int max){
  List<String> out=new ArrayList<String>();
  if(html==null)return out;
  try{
   Document doc=Jsoup.parse(html,baseUrl==null?"":baseUrl);
   Set<String> vistos=new HashSet<String>();
   for(Element a:doc.select("a[href]")){
    String u=a.absUrl("href");
    if(u.startsWith("http")&&vistos.add(u))out.add(u);
    if(out.size()>=max)break;}
  }catch(Throwable ignored){}
  return out;}
 /** Meta description/og via DOM (sem regex). */
 public static String meta(String html,String nome){
  if(html==null)return "";
  try{
   Document doc=Jsoup.parse(html);
   Element m=doc.selectFirst("meta[property="+nome+"]");
   if(m==null)m=doc.selectFirst("meta[name="+nome+"]");
   return m==null?"":m.attr("content").trim();
  }catch(Throwable e){ return ""; }}
 private HtmlJsoup(){}}
