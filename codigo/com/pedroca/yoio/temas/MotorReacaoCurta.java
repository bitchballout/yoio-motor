package com.pedroca.yoio.temas;

/**
 * reacao curta — parte "motor" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class MotorReacaoCurta {
    public static final String TITULO="reacao curta";
    public static final String PASTA="motor";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"reacao", "curta"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "reacao curta: " + entrada.trim();
    }

    /** Uso concreto de reacao curta dentro do yoio. */
    public String uso() {
        return "quando o assunto é reacao curta, o motor procura em motor, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de reacao curta"; }
    public String exemploSaida() {
        return "reacao curta: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
