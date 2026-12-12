package com.pedroca.yoio.temas;

/**
 * login username — parte "coisas-novas" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class CoisasNovasLoginUsername {
    public static final String TITULO="login username";
    public static final String PASTA="coisas-novas";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"login", "username"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "login username: " + entrada.trim();
    }

    /** Uso concreto de login username dentro do yoio. */
    public String uso() {
        return "quando o assunto é login username, o motor procura em coisas-novas, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de login username"; }
    public String exemploSaida() {
        return "login username: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
