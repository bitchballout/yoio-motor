package com.pedroca.yoio.temas;

/**
 * app 10 0 — parte "sobre" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class SobreApp100 {
    public static final String TITULO="app 10 0";
    public static final String PASTA="sobre";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"app", "10", "0"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "app 10 0: " + entrada.trim();
    }

    /** Uso concreto de app 10 0 dentro do yoio. */
    public String uso() {
        return "quando o assunto é app 10 0, o motor procura em sobre, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de app 10 0"; }
    public String exemploSaida() {
        return "app 10 0: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
