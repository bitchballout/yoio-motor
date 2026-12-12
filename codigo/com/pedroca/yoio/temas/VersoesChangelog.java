package com.pedroca.yoio.temas;

/**
 * changelog — parte "versoes" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class VersoesChangelog {
    public static final String TITULO="changelog";
    public static final String PASTA="versoes";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"changelog"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "changelog: " + entrada.trim();
    }

    /** Uso concreto de changelog dentro do yoio. */
    public String uso() {
        return "quando o assunto é changelog, o motor procura em versoes, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de changelog"; }
    public String exemploSaida() {
        return "changelog: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
