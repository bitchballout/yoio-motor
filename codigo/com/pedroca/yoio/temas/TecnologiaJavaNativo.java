package com.pedroca.yoio.temas;

/**
 * java nativo — parte "tecnologia" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class TecnologiaJavaNativo {
    public static final String TITULO="java nativo";
    public static final String PASTA="tecnologia";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"java", "nativo"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "java nativo: " + entrada.trim();
    }

    /** Uso concreto de java nativo dentro do yoio. */
    public String uso() {
        return "quando o assunto é java nativo, o motor procura em tecnologia, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de java nativo"; }
    public String exemploSaida() {
        return "java nativo: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
