package com.pedroca.yoio.temas;

/**
 * pypi — parte "coisas-novas" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class CoisasNovasPypi {
    public static final String TITULO="pypi";
    public static final String PASTA="coisas-novas";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"pypi"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "pypi: " + entrada.trim();
    }

    /** Uso concreto de pypi dentro do yoio. */
    public String uso() {
        return "quando o assunto é pypi, o motor procura em coisas-novas, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de pypi"; }
    public String exemploSaida() {
        return "pypi: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
