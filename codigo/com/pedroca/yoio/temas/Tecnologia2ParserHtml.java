package com.pedroca.yoio.temas;

/**
 * parser html — parte "tecnologia-2" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class Tecnologia2ParserHtml {
    public static final String TITULO="parser html";
    public static final String PASTA="tecnologia-2";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"parser", "html"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "parser html: " + entrada.trim();
    }

    /** Uso concreto de parser html dentro do yoio. */
    public String uso() {
        return "quando o assunto é parser html, o motor procura em tecnologia-2, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de parser html"; }
    public String exemploSaida() {
        return "parser html: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
