package com.pedroca.yoio.temas;

/**
 * publicacao 2027 — parte "sobre" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class SobrePublicacao2027 {
    public static final String TITULO="publicacao 2027";
    public static final String PASTA="sobre";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"publicacao", "2027"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "publicacao 2027: " + entrada.trim();
    }

    /** Uso concreto de publicacao 2027 dentro do yoio. */
    public String uso() {
        return "quando o assunto é publicacao 2027, o motor procura em sobre, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de publicacao 2027"; }
    public String exemploSaida() {
        return "publicacao 2027: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
