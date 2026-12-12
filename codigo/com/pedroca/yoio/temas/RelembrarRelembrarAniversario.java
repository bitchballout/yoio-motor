package com.pedroca.yoio.temas;

/**
 * relembrar aniversario — parte "relembrar" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class RelembrarRelembrarAniversario {
    public static final String TITULO="relembrar aniversario";
    public static final String PASTA="relembrar";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"relembrar", "aniversario"};
    }

    private String ultimo="";
    public void lembrar(String valor){ ultimo=valor==null?"":valor; }
    public String relembrar(){ return ultimo; }

    /** Uso concreto de relembrar aniversario dentro do yoio. */
    public String uso() {
        return "quando o assunto é relembrar aniversario, o motor procura em relembrar, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de relembrar aniversario"; }
    public String exemploSaida() {
        return "relembrar aniversario: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
