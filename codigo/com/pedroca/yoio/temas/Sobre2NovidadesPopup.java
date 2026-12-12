package com.pedroca.yoio.temas;

/**
 * novidades popup — parte "sobre-2" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class Sobre2NovidadesPopup {
    public static final String TITULO="novidades popup";
    public static final String PASTA="sobre-2";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"novidades", "popup"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "novidades popup: " + entrada.trim();
    }

    /** Uso concreto de novidades popup dentro do yoio. */
    public String uso() {
        return "quando o assunto é novidades popup, o motor procura em sobre-2, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de novidades popup"; }
    public String exemploSaida() {
        return "novidades popup: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
