package com.pedroca.yoio.temas;

/**
 * privacidade — parte "regras" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class RegrasPrivacidade {
    public static final String TITULO="privacidade";
    public static final String PASTA="regras";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"privacidade"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "privacidade: " + entrada.trim();
    }
}
