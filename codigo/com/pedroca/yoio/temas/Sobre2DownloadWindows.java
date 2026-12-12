package com.pedroca.yoio.temas;

/**
 * download windows — parte "sobre-2" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class Sobre2DownloadWindows {
    public static final String TITULO="download windows";
    public static final String PASTA="sobre-2";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"download", "windows"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "download windows: " + entrada.trim();
    }

    /** Uso concreto de download windows dentro do yoio. */
    public String uso() {
        return "quando o assunto é download windows, o motor procura em sobre-2, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de download windows"; }
    public String exemploSaida() {
        return "download windows: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
