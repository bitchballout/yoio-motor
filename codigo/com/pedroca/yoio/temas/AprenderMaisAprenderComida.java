package com.pedroca.yoio.temas;

/**
 * aprender comida — parte "aprender-mais" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class AprenderMaisAprenderComida {
    public static final String TITULO="aprender comida";
    public static final String PASTA="aprender-mais";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"aprender", "comida"};
    }

    private final java.util.List<String> aprendidos=new java.util.ArrayList<String>();
    public void aprender(String item){ if(item!=null&&item.trim().length()>0) aprendidos.add(item.trim()); }
    public java.util.List<String> aprendidos(){ return aprendidos; }

    /** Uso concreto de aprender comida dentro do yoio. */
    public String uso() {
        return "quando o assunto é aprender comida, o motor procura em aprender-mais, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de aprender comida"; }
    public String exemploSaida() {
        return "aprender comida: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
