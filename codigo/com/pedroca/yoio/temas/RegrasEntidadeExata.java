package com.pedroca.yoio.temas;

/**
 * entidade exata — parte "regras" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class RegrasEntidadeExata {
    public static final String TITULO="entidade exata";
    public static final String PASTA="regras";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"entidade", "exata"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "entidade exata: " + entrada.trim();
    }

    /** Uso concreto de entidade exata dentro do yoio. */
    public String uso() {
        return "quando o assunto é entidade exata, o motor procura em regras, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de entidade exata"; }
    public String exemploSaida() {
        return "entidade exata: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
