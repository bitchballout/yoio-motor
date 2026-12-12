package com.pedroca.yoio.temas;

/**
 * rivescript — parte "sobre" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class SobreRivescript {
    public static final String TITULO="rivescript";
    public static final String PASTA="sobre";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"rivescript"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "rivescript: " + entrada.trim();
    }

    /** Uso concreto de rivescript dentro do yoio. */
    public String uso() {
        return "quando o assunto é rivescript, o motor procura em sobre, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de rivescript"; }
    public String exemploSaida() {
        return "rivescript: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
