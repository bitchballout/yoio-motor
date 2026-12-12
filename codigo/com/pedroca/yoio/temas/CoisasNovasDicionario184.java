package com.pedroca.yoio.temas;

/**
 * dicionario 184 — parte "coisas-novas" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class CoisasNovasDicionario184 {
    public static final String TITULO="dicionario 184";
    public static final String PASTA="coisas-novas";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"dicionario", "184"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "dicionario 184: " + entrada.trim();
    }

    /** Uso concreto de dicionario 184 dentro do yoio. */
    public String uso() {
        return "quando o assunto é dicionario 184, o motor procura em coisas-novas, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de dicionario 184"; }
    public String exemploSaida() {
        return "dicionario 184: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
