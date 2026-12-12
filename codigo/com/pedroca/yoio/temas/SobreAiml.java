package com.pedroca.yoio.temas;

/**
 * aiml — parte "sobre" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class SobreAiml {
    public static final String TITULO="aiml";
    public static final String PASTA="sobre";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"aiml"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "aiml: " + entrada.trim();
    }

    /** Uso concreto de aiml dentro do yoio. */
    public String uso() {
        return "quando o assunto é aiml, o motor procura em sobre, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de aiml"; }
    public String exemploSaida() {
        return "aiml: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
