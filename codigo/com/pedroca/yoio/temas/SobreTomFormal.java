package com.pedroca.yoio.temas;

/**
 * tom formal — parte "sobre" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class SobreTomFormal {
    public static final String TITULO="tom formal";
    public static final String PASTA="sobre";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"tom", "formal"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "tom formal: " + entrada.trim();
    }

    /** Uso concreto de tom formal dentro do yoio. */
    public String uso() {
        return "quando o assunto é tom formal, o motor procura em sobre, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de tom formal"; }
    public String exemploSaida() {
        return "tom formal: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
