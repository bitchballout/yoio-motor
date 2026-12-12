package com.pedroca.yoio.temas;

/**
 * descricao semi inteligencia — parte "sobre-2" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class Sobre2DescricaoSemiInteligencia {
    public static final String TITULO="descricao semi inteligencia";
    public static final String PASTA="sobre-2";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"descricao", "semi", "inteligencia"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "descricao semi inteligencia: " + entrada.trim();
    }
}
