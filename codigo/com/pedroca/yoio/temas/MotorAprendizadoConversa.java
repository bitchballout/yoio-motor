package com.pedroca.yoio.temas;

/**
 * aprendizado conversa — parte "motor" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class MotorAprendizadoConversa {
    public static final String TITULO="aprendizado conversa";
    public static final String PASTA="motor";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"aprendizado", "conversa"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "aprendizado conversa: " + entrada.trim();
    }

    /** Uso concreto de aprendizado conversa dentro do yoio. */
    public String uso() {
        return "quando o assunto é aprendizado conversa, o motor procura em motor, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de aprendizado conversa"; }
    public String exemploSaida() {
        return "aprendizado conversa: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
