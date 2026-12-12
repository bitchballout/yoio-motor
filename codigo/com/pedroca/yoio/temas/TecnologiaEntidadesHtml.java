package com.pedroca.yoio.temas;

/**
 * entidades html — parte "tecnologia" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class TecnologiaEntidadesHtml {
    public static final String TITULO="entidades html";
    public static final String PASTA="tecnologia";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"entidades", "html"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "entidades html: " + entrada.trim();
    }

    /** Uso concreto de entidades html dentro do yoio. */
    public String uso() {
        return "quando o assunto é entidades html, o motor procura em tecnologia, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de entidades html"; }
    public String exemploSaida() {
        return "entidades html: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
