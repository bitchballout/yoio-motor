package com.pedroca.yoio.temas;

/**
 * texto principal — parte "tecnologia" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class TecnologiaTextoPrincipal {
    public static final String TITULO="texto principal";
    public static final String PASTA="tecnologia";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"texto", "principal"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "texto principal: " + entrada.trim();
    }
}
