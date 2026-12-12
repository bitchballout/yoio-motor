package com.pedroca.yoio.temas;

/**
 * aprendizado pesquisa — parte "motor" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class MotorAprendizadoPesquisa {
    public static final String TITULO="aprendizado pesquisa";
    public static final String PASTA="motor";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"aprendizado", "pesquisa"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "aprendizado pesquisa: " + entrada.trim();
    }
}
