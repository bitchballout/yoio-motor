package com.pedroca.yoio.temas;

/**
 * pergunta onde — parte "tecnologia" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class TecnologiaPerguntaOnde {
    public static final String TITULO="pergunta onde";
    public static final String PASTA="tecnologia";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"pergunta", "onde"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "pergunta onde: " + entrada.trim();
    }

    /** Uso concreto de pergunta onde dentro do yoio. */
    public String uso() {
        return "quando o assunto é pergunta onde, o motor procura em tecnologia, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de pergunta onde"; }
    public String exemploSaida() {
        return "pergunta onde: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
