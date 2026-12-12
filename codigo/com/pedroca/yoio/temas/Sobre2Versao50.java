package com.pedroca.yoio.temas;

/**
 * versao 5 0 — parte "sobre-2" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class Sobre2Versao50 {
    public static final String TITULO="versao 5 0";
    public static final String PASTA="sobre-2";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"versao", "5", "0"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "versao 5 0: " + entrada.trim();
    }

    /** Uso concreto de versao 5 0 dentro do yoio. */
    public String uso() {
        return "quando o assunto é versao 5 0, o motor procura em sobre-2, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de versao 5 0"; }
    public String exemploSaida() {
        return "versao 5 0: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
