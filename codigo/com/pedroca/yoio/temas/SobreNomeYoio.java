package com.pedroca.yoio.temas;

/**
 * nome yoio — parte "sobre" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class SobreNomeYoio {
    public static final String TITULO="nome yoio";
    public static final String PASTA="sobre";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"nome", "yoio"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "nome yoio: " + entrada.trim();
    }

    /** Uso concreto de nome yoio dentro do yoio. */
    public String uso() {
        return "quando o assunto é nome yoio, o motor procura em sobre, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de nome yoio"; }
    public String exemploSaida() {
        return "nome yoio: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
