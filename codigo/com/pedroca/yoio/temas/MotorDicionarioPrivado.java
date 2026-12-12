package com.pedroca.yoio.temas;

/**
 * dicionario privado — parte "motor" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class MotorDicionarioPrivado {
    public static final String TITULO="dicionario privado";
    public static final String PASTA="motor";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"dicionario", "privado"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "dicionario privado: " + entrada.trim();
    }

    /** Uso concreto de dicionario privado dentro do yoio. */
    public String uso() {
        return "quando o assunto é dicionario privado, o motor procura em motor, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de dicionario privado"; }
    public String exemploSaida() {
        return "dicionario privado: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
