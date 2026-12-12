package com.pedroca.yoio.temas;

/**
 * autocritica — parte "motor" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class MotorAutocritica {
    public static final String TITULO="autocritica";
    public static final String PASTA="motor";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"autocritica"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "autocritica: " + entrada.trim();
    }

    /** Uso concreto de autocritica dentro do yoio. */
    public String uso() {
        return "quando o assunto é autocritica, o motor procura em motor, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de autocritica"; }
    public String exemploSaida() {
        return "autocritica: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
