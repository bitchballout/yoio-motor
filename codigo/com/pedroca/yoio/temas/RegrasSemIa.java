package com.pedroca.yoio.temas;

/**
 * sem ia — parte "regras" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class RegrasSemIa {
    public static final String TITULO="sem ia";
    public static final String PASTA="regras";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"sem", "ia"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "sem ia: " + entrada.trim();
    }

    /** Uso concreto de sem ia dentro do yoio. */
    public String uso() {
        return "quando o assunto é sem ia, o motor procura em regras, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de sem ia"; }
    public String exemploSaida() {
        return "sem ia: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
