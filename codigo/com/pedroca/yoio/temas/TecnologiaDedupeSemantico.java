package com.pedroca.yoio.temas;

/**
 * dedupe semantico — parte "tecnologia" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class TecnologiaDedupeSemantico {
    public static final String TITULO="dedupe semantico";
    public static final String PASTA="tecnologia";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"dedupe", "semantico"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "dedupe semantico: " + entrada.trim();
    }

    /** Uso concreto de dedupe semantico dentro do yoio. */
    public String uso() {
        return "quando o assunto é dedupe semantico, o motor procura em tecnologia, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de dedupe semantico"; }
    public String exemploSaida() {
        return "dedupe semantico: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
