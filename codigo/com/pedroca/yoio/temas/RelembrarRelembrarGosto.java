package com.pedroca.yoio.temas;

/**
 * relembrar gosto — parte "relembrar" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class RelembrarRelembrarGosto {
    public static final String TITULO="relembrar gosto";
    public static final String PASTA="relembrar";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"relembrar", "gosto"};
    }

    private String ultimo="";
    public void lembrar(String valor){ ultimo=valor==null?"":valor; }
    public String relembrar(){ return ultimo; }

    /** Uso concreto de relembrar gosto dentro do yoio. */
    public String uso() {
        return "quando o assunto é relembrar gosto, o motor procura em relembrar, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de relembrar gosto"; }
    public String exemploSaida() {
        return "relembrar gosto: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
