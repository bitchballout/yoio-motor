package com.pedroca.yoio.temas;

/**
 * material you — parte "tecnologia" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class TecnologiaMaterialYou {
    public static final String TITULO="material you";
    public static final String PASTA="tecnologia";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"material", "you"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "material you: " + entrada.trim();
    }

    /** Uso concreto de material you dentro do yoio. */
    public String uso() {
        return "quando o assunto é material you, o motor procura em tecnologia, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de material you"; }
    public String exemploSaida() {
        return "material you: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
