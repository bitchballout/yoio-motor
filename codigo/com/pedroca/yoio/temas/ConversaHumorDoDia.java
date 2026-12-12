package com.pedroca.yoio.temas;

/**
 * humor do dia — parte "conversa" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class ConversaHumorDoDia {
    public static final String TITULO="humor do dia";
    public static final String PASTA="conversa";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"humor", "do", "dia"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "humor do dia: " + entrada.trim();
    }

    /** Uso concreto de humor do dia dentro do yoio. */
    public String uso() {
        return "quando o assunto é humor do dia, o motor procura em conversa, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de humor do dia"; }
    public String exemploSaida() {
        return "humor do dia: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
