package com.pedroca.yoio.temas;

/**
 * aprender geografia — parte "aprender-mais" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class AprenderMaisAprenderGeografia {
    public static final String TITULO="aprender geografia";
    public static final String PASTA="aprender-mais";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"aprender", "geografia"};
    }

    private final java.util.List<String> aprendidos=new java.util.ArrayList<String>();
    public void aprender(String item){ if(item!=null&&item.trim().length()>0) aprendidos.add(item.trim()); }
    public java.util.List<String> aprendidos(){ return aprendidos; }
}
