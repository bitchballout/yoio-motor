package com.pedroca.yoio.temas;

/**
 * aprender erro de digitacao — parte "aprendizado-2" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class Aprendizado2AprenderErroDeDigitacao {
    public static final String TITULO="aprender erro de digitacao";
    public static final String PASTA="aprendizado-2";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"aprender", "erro", "de", "digitacao"};
    }

    private final java.util.List<String> aprendidos=new java.util.ArrayList<String>();
    public void aprender(String item){ if(item!=null&&item.trim().length()>0) aprendidos.add(item.trim()); }
    public java.util.List<String> aprendidos(){ return aprendidos; }

    /** Uso concreto de aprender erro de digitacao dentro do yoio. */
    public String uso() {
        return "quando o assunto é aprender erro de digitacao, o motor procura em aprendizado-2, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de aprender erro de digitacao"; }
    public String exemploSaida() {
        return "aprender erro de digitacao: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
