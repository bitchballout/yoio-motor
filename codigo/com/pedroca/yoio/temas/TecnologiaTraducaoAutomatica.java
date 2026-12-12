package com.pedroca.yoio.temas;

/**
 * traducao automatica — parte "tecnologia" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class TecnologiaTraducaoAutomatica {
    public static final String TITULO="traducao automatica";
    public static final String PASTA="tecnologia";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"traducao", "automatica"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "traducao automatica: " + entrada.trim();
    }

    /** Uso concreto de traducao automatica dentro do yoio. */
    public String uso() {
        return "quando o assunto é traducao automatica, o motor procura em tecnologia, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de traducao automatica"; }
    public String exemploSaida() {
        return "traducao automatica: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
