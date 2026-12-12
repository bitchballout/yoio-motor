package com.pedroca.yoio.temas;

/**
 * motor yio 1 — parte "sobre" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class SobreMotorYio1 {
    public static final String TITULO="motor yio 1";
    public static final String PASTA="sobre";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"motor", "yio", "1"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "motor yio 1: " + entrada.trim();
    }

    /** Uso concreto de motor yio 1 dentro do yoio. */
    public String uso() {
        return "quando o assunto é motor yio 1, o motor procura em sobre, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de motor yio 1"; }
    public String exemploSaida() {
        return "motor yio 1: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
