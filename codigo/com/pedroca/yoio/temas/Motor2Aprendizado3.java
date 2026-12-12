package com.pedroca.yoio.temas;

/**
 * aprendizado 3 — parte "motor-2" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class Motor2Aprendizado3 {
    public static final String TITULO="aprendizado 3";
    public static final String PASTA="motor-2";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"aprendizado", "3"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "aprendizado 3: " + entrada.trim();
    }

    /** Uso concreto de aprendizado 3 dentro do yoio. */
    public String uso() {
        return "quando o assunto é aprendizado 3, o motor procura em motor-2, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de aprendizado 3"; }
    public String exemploSaida() {
        return "aprendizado 3: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
