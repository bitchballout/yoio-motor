package com.pedroca.yoio.pesquisa;
import java.io.*;import java.net.*;
/** HTTP simples, sem chave, para as pesquisas do motor. */
public final class Http{
 public static String get(String url){
  HttpURLConnection c=null;
  try{c=(HttpURLConnection)new URL(url).openConnection();
   c.setConnectTimeout(2500);c.setReadTimeout(3500);
   c.setRequestProperty("User-Agent","yoio/10.0 (motor YIO-2)");
   c.setRequestProperty("Accept","application/json");
   if(c.getResponseCode()<200||c.getResponseCode()>=300)return null;
   BufferedReader r=new BufferedReader(new InputStreamReader(c.getInputStream(),"UTF-8"));
   StringBuilder sb=new StringBuilder();String line;
   while((line=r.readLine())!=null)sb.append(line);
   r.close();return sb.toString();
  }catch(Exception e){return null;}
  finally{if(c!=null)c.disconnect();}}
 public static String enc(String q){
  try{return URLEncoder.encode(q,"UTF-8");}catch(Exception e){return q;}}
 private Http(){}}
