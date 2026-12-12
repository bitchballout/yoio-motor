package com.pedroca.yoio.temas;

/**
 * aprender musica — parte "aprender-mais" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class AprenderMaisAprenderMusica {
    public static final String TITULO="aprender musica";
    public static final String PASTA="aprender-mais";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"aprender", "musica"};
    }

    private final java.util.List<String> aprendidos=new java.util.ArrayList<String>();
    public void aprender(String item){ if(item!=null&&item.trim().length()>0) aprendidos.add(item.trim()); }
    public java.util.List<String> aprendidos(){ return aprendidos; }

    /** Uso concreto de aprender musica dentro do yoio. */
    public String uso() {
        return "quando o assunto é aprender musica, o motor procura em aprender-mais, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de aprender musica"; }
    public String exemploSaida() {
        return "aprender musica: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
