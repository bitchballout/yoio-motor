package com.pedroca.yoio.temas;

/**
 * app windows — parte "coisas-novas" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class CoisasNovasAppWindows {
    public static final String TITULO="app windows";
    public static final String PASTA="coisas-novas";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"app", "windows"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "app windows: " + entrada.trim();
    }

    /** Uso concreto de app windows dentro do yoio. */
    public String uso() {
        return "quando o assunto é app windows, o motor procura em coisas-novas, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de app windows"; }
    public String exemploSaida() {
        return "app windows: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
