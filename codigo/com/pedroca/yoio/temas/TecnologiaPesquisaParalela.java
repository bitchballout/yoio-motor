package com.pedroca.yoio.temas;

/**
 * pesquisa paralela — parte "tecnologia" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class TecnologiaPesquisaParalela {
    public static final String TITULO="pesquisa paralela";
    public static final String PASTA="tecnologia";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"pesquisa", "paralela"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "pesquisa paralela: " + entrada.trim();
    }

    /** Uso concreto de pesquisa paralela dentro do yoio. */
    public String uso() {
        return "quando o assunto é pesquisa paralela, o motor procura em tecnologia, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de pesquisa paralela"; }
    public String exemploSaida() {
        return "pesquisa paralela: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
