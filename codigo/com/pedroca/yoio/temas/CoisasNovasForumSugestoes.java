package com.pedroca.yoio.temas;

/**
 * forum sugestoes — parte "coisas-novas" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class CoisasNovasForumSugestoes {
    public static final String TITULO="forum sugestoes";
    public static final String PASTA="coisas-novas";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"forum", "sugestoes"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "forum sugestoes: " + entrada.trim();
    }

    /** Uso concreto de forum sugestoes dentro do yoio. */
    public String uso() {
        return "quando o assunto é forum sugestoes, o motor procura em coisas-novas, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de forum sugestoes"; }
    public String exemploSaida() {
        return "forum sugestoes: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
