package com.pedroca.yoio.temas;

/**
 * sentimento triste — parte "coisas-novas" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class CoisasNovasSentimentoTriste {
    public static final String TITULO="sentimento triste";
    public static final String PASTA="coisas-novas";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"sentimento", "triste"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "sentimento triste: " + entrada.trim();
    }

    /** Uso concreto de sentimento triste dentro do yoio. */
    public String uso() {
        return "quando o assunto é sentimento triste, o motor procura em coisas-novas, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de sentimento triste"; }
    public String exemploSaida() {
        return "sentimento triste: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
