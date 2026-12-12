package com.pedroca.yoio.temas;

/**
 * icone tematico — parte "tecnologia" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class TecnologiaIconeTematico {
    public static final String TITULO="icone tematico";
    public static final String PASTA="tecnologia";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"icone", "tematico"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "icone tematico: " + entrada.trim();
    }

    /** Uso concreto de icone tematico dentro do yoio. */
    public String uso() {
        return "quando o assunto é icone tematico, o motor procura em tecnologia, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de icone tematico"; }
    public String exemploSaida() {
        return "icone tematico: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
