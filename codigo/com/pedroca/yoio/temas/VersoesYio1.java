package com.pedroca.yoio.temas;

/**
 * yio 1 — parte "versoes" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class VersoesYio1 {
    public static final String TITULO="yio 1";
    public static final String PASTA="versoes";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"yio", "1"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "yio 1: " + entrada.trim();
    }

    /** Uso concreto de yio 1 dentro do yoio. */
    public String uso() {
        return "quando o assunto é yio 1, o motor procura em versoes, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de yio 1"; }
    public String exemploSaida() {
        return "yio 1: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
