package com.pedroca.yoio.temas;

/**
 * relembrar artista — parte "relembrar" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class RelembrarRelembrarArtista {
    public static final String TITULO="relembrar artista";
    public static final String PASTA="relembrar";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"relembrar", "artista"};
    }

    private String ultimo="";
    public void lembrar(String valor){ ultimo=valor==null?"":valor; }
    public String relembrar(){ return ultimo; }
}
