package com.pedroca.yoio.temas;

/**
 * yio 2 futuro — parte "sobre" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class SobreYio2Futuro {
    public static final String TITULO="yio 2 futuro";
    public static final String PASTA="sobre";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"yio", "2", "futuro"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "yio 2 futuro: " + entrada.trim();
    }

    /** Uso concreto de yio 2 futuro dentro do yoio. */
    public String uso() {
        return "quando o assunto é yio 2 futuro, o motor procura em sobre, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de yio 2 futuro"; }
    public String exemploSaida() {
        return "yio 2 futuro: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
