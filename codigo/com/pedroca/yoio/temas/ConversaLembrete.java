package com.pedroca.yoio.temas;

/**
 * lembrete — parte "conversa" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class ConversaLembrete {
    public static final String TITULO="lembrete";
    public static final String PASTA="conversa";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"lembrete"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "lembrete: " + entrada.trim();
    }

    /** Uso concreto de lembrete dentro do yoio. */
    public String uso() {
        return "quando o assunto é lembrete, o motor procura em conversa, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de lembrete"; }
    public String exemploSaida() {
        return "lembrete: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
