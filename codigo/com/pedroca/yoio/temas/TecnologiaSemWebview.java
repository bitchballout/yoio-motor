package com.pedroca.yoio.temas;

/**
 * sem webview — parte "tecnologia" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class TecnologiaSemWebview {
    public static final String TITULO="sem webview";
    public static final String PASTA="tecnologia";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"sem", "webview"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "sem webview: " + entrada.trim();
    }

    /** Uso concreto de sem webview dentro do yoio. */
    public String uso() {
        return "quando o assunto é sem webview, o motor procura em tecnologia, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de sem webview"; }
    public String exemploSaida() {
        return "sem webview: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
