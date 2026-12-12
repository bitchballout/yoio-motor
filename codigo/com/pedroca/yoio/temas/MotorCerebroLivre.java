package com.pedroca.yoio.temas;

/**
 * cerebro livre — parte "motor" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class MotorCerebroLivre {
    public static final String TITULO="cerebro livre";
    public static final String PASTA="motor";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"cerebro", "livre"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "cerebro livre: " + entrada.trim();
    }

    /** Uso concreto de cerebro livre dentro do yoio. */
    public String uso() {
        return "quando o assunto é cerebro livre, o motor procura em motor, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de cerebro livre"; }
    public String exemploSaida() {
        return "cerebro livre: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
