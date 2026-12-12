package com.pedroca.yoio.temas;

/**
 * pergunta porque — parte "tecnologia" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class TecnologiaPerguntaPorque {
    public static final String TITULO="pergunta porque";
    public static final String PASTA="tecnologia";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"pergunta", "porque"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "pergunta porque: " + entrada.trim();
    }
}
