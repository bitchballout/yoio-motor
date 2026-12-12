package com.pedroca.yoio.temas;

/**
 * aprende x igual y — parte "aprendizado" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class AprendizadoAprendeXIgualY {
    public static final String TITULO="aprende x igual y";
    public static final String PASTA="aprendizado";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"aprende", "x", "igual", "y"};
    }

    private final java.util.List<String> aprendidos=new java.util.ArrayList<String>();
    public void aprender(String item){ if(item!=null&&item.trim().length()>0) aprendidos.add(item.trim()); }
    public java.util.List<String> aprendidos(){ return aprendidos; }

    /** Uso concreto de aprende x igual y dentro do yoio. */
    public String uso() {
        return "quando o assunto é aprende x igual y, o motor procura em aprendizado, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de aprende x igual y"; }
    public String exemploSaida() {
        return "aprende x igual y: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
