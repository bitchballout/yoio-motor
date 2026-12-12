package com.pedroca.yoio.temas;

/**
 * historia do yoio — parte "sobre-2" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class Sobre2HistoriaDoYoio {
    public static final String TITULO="historia do yoio";
    public static final String PASTA="sobre-2";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"historia", "do", "yoio"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "historia do yoio: " + entrada.trim();
    }

    /** Uso concreto de historia do yoio dentro do yoio. */
    public String uso() {
        return "quando o assunto é historia do yoio, o motor procura em sobre-2, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de historia do yoio"; }
    public String exemploSaida() {
        return "historia do yoio: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
