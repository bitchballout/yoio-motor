package com.pedroca.yoio.temas;

/**
 * relembrar giria — parte "relembrar" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class RelembrarRelembrarGiria {
    public static final String TITULO="relembrar giria";
    public static final String PASTA="relembrar";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"relembrar", "giria"};
    }

    private String ultimo="";
    public void lembrar(String valor){ ultimo=valor==null?"":valor; }
    public String relembrar(){ return ultimo; }

    /** Uso concreto de relembrar giria dentro do yoio. */
    public String uso() {
        return "quando o assunto é relembrar giria, o motor procura em relembrar, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de relembrar giria"; }
    public String exemploSaida() {
        return "relembrar giria: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
