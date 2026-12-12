package com.pedroca.yoio.temas;

/**
 * follow up mais — parte "coisas-novas" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class CoisasNovasFollowUpMais {
    public static final String TITULO="follow up mais";
    public static final String PASTA="coisas-novas";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"follow", "up", "mais"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "follow up mais: " + entrada.trim();
    }

    /** Uso concreto de follow up mais dentro do yoio. */
    public String uso() {
        return "quando o assunto é follow up mais, o motor procura em coisas-novas, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de follow up mais"; }
    public String exemploSaida() {
        return "follow up mais: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
