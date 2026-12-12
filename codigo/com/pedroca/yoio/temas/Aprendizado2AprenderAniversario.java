package com.pedroca.yoio.temas;

/**
 * aprender aniversario — parte "aprendizado-2" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class Aprendizado2AprenderAniversario {
    public static final String TITULO="aprender aniversario";
    public static final String PASTA="aprendizado-2";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"aprender", "aniversario"};
    }

    private final java.util.List<String> aprendidos=new java.util.ArrayList<String>();
    public void aprender(String item){ if(item!=null&&item.trim().length()>0) aprendidos.add(item.trim()); }
    public java.util.List<String> aprendidos(){ return aprendidos; }

    /** Uso concreto de aprender aniversario dentro do yoio. */
    public String uso() {
        return "quando o assunto é aprender aniversario, o motor procura em aprendizado-2, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de aprender aniversario"; }
    public String exemploSaida() {
        return "aprender aniversario: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
