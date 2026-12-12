package com.pedroca.yoio.temas;

/**
 * dados ibge — parte "coisas-novas" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class CoisasNovasDadosIbge {
    public static final String TITULO="dados ibge";
    public static final String PASTA="coisas-novas";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"dados", "ibge"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "dados ibge: " + entrada.trim();
    }

    /** Uso concreto de dados ibge dentro do yoio. */
    public String uso() {
        return "quando o assunto é dados ibge, o motor procura em coisas-novas, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de dados ibge"; }
    public String exemploSaida() {
        return "dados ibge: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
