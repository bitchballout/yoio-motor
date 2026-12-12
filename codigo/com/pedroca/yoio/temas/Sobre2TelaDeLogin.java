package com.pedroca.yoio.temas;

/**
 * tela de login — parte "sobre-2" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class Sobre2TelaDeLogin {
    public static final String TITULO="tela de login";
    public static final String PASTA="sobre-2";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"tela", "de", "login"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "tela de login: " + entrada.trim();
    }

    /** Uso concreto de tela de login dentro do yoio. */
    public String uso() {
        return "quando o assunto é tela de login, o motor procura em sobre-2, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de tela de login"; }
    public String exemploSaida() {
        return "tela de login: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
