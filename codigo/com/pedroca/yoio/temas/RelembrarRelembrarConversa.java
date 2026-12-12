package com.pedroca.yoio.temas;

/**
 * relembrar conversa — parte "relembrar" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class RelembrarRelembrarConversa {
    public static final String TITULO="relembrar conversa";
    public static final String PASTA="relembrar";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"relembrar", "conversa"};
    }

    private String ultimo="";
    public void lembrar(String valor){ ultimo=valor==null?"":valor; }
    public String relembrar(){ return ultimo; }

    /** Uso concreto de relembrar conversa dentro do yoio. */
    public String uso() {
        return "quando o assunto é relembrar conversa, o motor procura em relembrar, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de relembrar conversa"; }
    public String exemploSaida() {
        return "relembrar conversa: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
