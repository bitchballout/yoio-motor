package com.pedroca.yoio.motor;
import java.util.*;
/**
 * Pacote de conhecimento offline: o que ele já sabe sem wifi.
 * Cresce com o cache de pesquisas feitas quando tinha internet.
 */
public final class ConhecimentoOffline{
 private static final Map<String,String> PACOTE=new LinkedHashMap<String,String>();
 static{
  PACOTE.put("sophie","SOPHIE foi produtora, cantora e DJ escocesa, pioneira do hyperpop e do PC Music. Morreu em 2021, aos 34 anos.");
  PACOTE.put("olivia rodrigo","Olivia Rodrigo é cantora e compositora americana. SOUR (2021) tem drivers license, deja vu e good 4 u.");
  PACOTE.put("fka twigs","FKA twigs é cantora britânica. MAGDALENE (2019) é o álbum mais aclamado dela.");
  PACOTE.put("brasil","Brasil é o maior país da América do Sul. Capital: Brasília. Idioma: português.");
  PACOTE.put("lula","Luiz Inácio Lula da Silva é presidente do Brasil.");
  PACOTE.put("hyperpop","Hyperpop é pop exagerado e digital: voz distorcida, batida metálica e refrão gigante.");
  PACOTE.put("yoio","yoio é um bot semi-inteligente de regras, sem IA. Modelo Yoio 3.0 Hummingbird, motor YIO-2.");
  PACOTE.put("67","67.");
 }
 public static String buscar(String consulta){
  if(consulta==null) return null;
  String t=Normalizador.canonico(consulta);
  for(Map.Entry<String,String>e:PACOTE.entrySet())
   if(t.contains(e.getKey())) return e.getValue();
  return null;
 }
 public static int tamanho(){ return PACOTE.size(); }
 private ConhecimentoOffline(){}
}
