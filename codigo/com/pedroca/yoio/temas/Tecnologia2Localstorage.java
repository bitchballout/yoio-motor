package com.pedroca.yoio.temas;

/**
 * localstorage — parte "tecnologia-2" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class Tecnologia2Localstorage {
    public static final String TITULO="localstorage";
    public static final String PASTA="tecnologia-2";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"localstorage"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "localstorage: " + entrada.trim();
    }

    /** Uso concreto de localstorage dentro do yoio. */
    public String uso() {
        return "quando o assunto é localstorage, o motor procura em tecnologia-2, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de localstorage"; }
    public String exemploSaida() {
        return "localstorage: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
