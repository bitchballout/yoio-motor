package com.pedroca.yoio.temas;

/**
 * yio 2 — parte "versoes" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class VersoesYio2 {
    public static final String TITULO="yio 2";
    public static final String PASTA="versoes";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"yio", "2"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "yio 2: " + entrada.trim();
    }

    /** Uso concreto de yio 2 dentro do yoio. */
    public String uso() {
        return "quando o assunto é yio 2, o motor procura em versoes, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de yio 2"; }
    public String exemploSaida() {
        return "yio 2: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
