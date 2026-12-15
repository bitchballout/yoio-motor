package com.pedroca.yoio.motor;
import java.util.*;
/**
 * Jogo da velha contra o yoio, so regras e contagem (sem IA).
 * Usuario = X (comeca), yoio = O.
 * FACIL: joga quase aleatorio. NORMAL: ganha se der, bloqueia ameaca,
 * prefere centro/canto, mas as vezes erra de proposito (da pra ganhar dele).
 * DIFICIL: minimax completo, nunca perde (no maximo empata).
 */
public final class JogoDaVelha {
    public static final int VAZIO=0, X=1, O=2;
    public enum Dificuldade{ FACIL, NORMAL, DIFICIL }
    public enum Resultado{ CONTINUA, USUARIO_VENCEU, YOIO_VENCEU, EMPATE,
        OCUPADA, INVALIDA, SEM_JOGO }

    private static final int[][] LINHAS={
        {0,1,2},{3,4,5},{6,7,8},      // linhas
        {0,3,6},{1,4,7},{2,5,8},      // colunas
        {0,4,8},{2,4,6}};             // diagonais

    private final int[] casa=new int[9];
    private final Random aleatorio;
    private boolean ativo=false;
    private Dificuldade dificuldade=Dificuldade.NORMAL;
    private int ultimaJogadaYoio=-1;

    public JogoDaVelha(){ this(new Random()); }
    public JogoDaVelha(Random aleatorio){ this.aleatorio=aleatorio; }

    public void novoJogo(Dificuldade d){
        Arrays.fill(casa,VAZIO);
        dificuldade=d==null?Dificuldade.NORMAL:d;
        ativo=true;
        ultimaJogadaYoio=-1;
    }
    public void encerrar(){ ativo=false; }
    public boolean ativo(){ return ativo; }
    public Dificuldade dificuldade(){ return dificuldade; }
    public int[] tabuleiro(){ return casa.clone(); }
    /** Casa (0-8) da ultima jogada do yoio, ou -1. */
    public int ultimaJogadaYoio(){ return ultimaJogadaYoio; }

    public static int vencedor(int[] t){
        for(int[] l:LINHAS)
            if(t[l[0]]!=VAZIO&&t[l[0]]==t[l[1]]&&t[l[1]]==t[l[2]]) return t[l[0]];
        return VAZIO;
    }
    public static boolean cheio(int[] t){
        for(int v:t) if(v==VAZIO) return false;
        return true;
    }
    public int vencedor(){ return vencedor(casa); }

    /**
     * Usuario joga na casa 1-9. Se o jogo continuar, o yoio responde
     * na mesma chamada. Retorna o que aconteceu.
     */
    public Resultado jogarUsuario(int posicao){
        if(!ativo) return Resultado.SEM_JOGO;
        if(posicao<1||posicao>9) return Resultado.INVALIDA;
        int i=posicao-1;
        if(casa[i]!=VAZIO) return Resultado.OCUPADA;
        casa[i]=X;
        ultimaJogadaYoio=-1;
        if(vencedor()==X){ ativo=false; return Resultado.USUARIO_VENCEU; }
        if(cheio(casa)){ ativo=false; return Resultado.EMPATE; }
        int jogada=jogadaYoio();
        if(jogada>=0){ casa[jogada]=O; ultimaJogadaYoio=jogada; }
        if(vencedor()==O){ ativo=false; return Resultado.YOIO_VENCEU; }
        if(cheio(casa)){ ativo=false; return Resultado.EMPATE; }
        return Resultado.CONTINUA;
    }

    /** Escolhe a casa (0-8) do yoio conforme a dificuldade. */
    public int jogadaYoio(){
        List<Integer> livres=livres(casa);
        if(livres.isEmpty()) return -1;
        switch(dificuldade){
            case FACIL:
                // 65% aleatorio: erra bastante, bom pra aquecer.
                if(aleatorio.nextInt(100)<65)
                    return livres.get(aleatorio.nextInt(livres.size()));
                return jogadaEsperta(livres);
            case DIFICIL:
                return melhorJogadaMinimax(casa);
            case NORMAL:
            default: {
                int ganhar=jogadaQueFecha(casa,O);
                if(ganhar>=0) return ganhar;
                int bloquear=jogadaQueFecha(casa,X);
                if(bloquear>=0) return bloquear;
                // Erra de proposito as vezes: sem isso ele nunca perde
                // pra quem conhece o truque do canto, e o jogo fica chato.
                if(aleatorio.nextInt(100)<30)
                    return livres.get(aleatorio.nextInt(livres.size()));
                return jogadaEsperta(livres);
            }
        }
    }

    /** Ganhar > bloquear > centro > canto oposto > canto > lado. */
    private int jogadaEsperta(List<Integer> livres){
        int ganhar=jogadaQueFecha(casa,O);
        if(ganhar>=0) return ganhar;
        int bloquear=jogadaQueFecha(casa,X);
        if(bloquear>=0) return bloquear;
        if(casa[4]==VAZIO) return 4;
        int[][] opostos={{0,8},{2,6},{6,2},{8,0}};
        for(int[] p:opostos)
            if(casa[p[0]]==X&&casa[p[1]]==VAZIO) return p[1];
        List<Integer> cantos=new ArrayList<Integer>();
        for(int c:new int[]{0,2,6,8}) if(casa[c]==VAZIO) cantos.add(c);
        if(!cantos.isEmpty()) return cantos.get(aleatorio.nextInt(cantos.size()));
        return livres.get(aleatorio.nextInt(livres.size()));
    }

    /** Casa que fecha uma linha de {@code quem} (ganhar ou bloquear), ou -1. */
    static int jogadaQueFecha(int[] t,int quem){
        for(int[] l:LINHAS){
            int dele=0, vazia=-1;
            for(int i:l){
                if(t[i]==quem) dele++;
                else if(t[i]==VAZIO) vazia=i;
            }
            if(dele==2&&vazia>=0) return vazia;
        }
        return -1;
    }

    private static List<Integer> livres(int[] t){
        List<Integer> r=new ArrayList<Integer>();
        for(int i=0;i<9;i++) if(t[i]==VAZIO) r.add(i);
        return r;
    }

    /** Minimax completo: melhor casa pro O, preferindo ganhar cedo. */
    public static int melhorJogadaMinimax(int[] t){
        int melhor=-1, melhorValor=Integer.MIN_VALUE;
        // Centro e cantos primeiro: desempate com cara de jogador bom.
        for(int i:new int[]{4,0,2,6,8,1,3,5,7}){
            if(t[i]!=VAZIO) continue;
            t[i]=O;
            int valor=minimax(t,false,1);
            t[i]=VAZIO;
            if(valor>melhorValor){ melhorValor=valor; melhor=i; }
        }
        return melhor;
    }
    private static int minimax(int[] t,boolean vezDoYoio,int profundidade){
        int v=vencedor(t);
        if(v==O) return 10-profundidade;
        if(v==X) return profundidade-10;
        if(cheio(t)) return 0;
        int melhor=vezDoYoio?Integer.MIN_VALUE:Integer.MAX_VALUE;
        for(int i=0;i<9;i++){
            if(t[i]!=VAZIO) continue;
            t[i]=vezDoYoio?O:X;
            int valor=minimax(t,!vezDoYoio,profundidade+1);
            t[i]=VAZIO;
            melhor=vezDoYoio?Math.max(melhor,valor):Math.min(melhor,valor);
        }
        return melhor;
    }

    /** Tabuleiro em texto: X, O e o numero da casa livre. */
    public String desenhar(){
        StringBuilder sb=new StringBuilder();
        for(int linha=0;linha<3;linha++){
            for(int coluna=0;coluna<3;coluna++){
                int i=linha*3+coluna;
                if(coluna>0) sb.append(" | ");
                sb.append(casa[i]==X?"X":casa[i]==O?"O":String.valueOf(i+1));
            }
            if(linha<2) sb.append("\n--+---+--\n");
        }
        return sb.toString();
    }

    /** Estado salvo: 9 casas + dificuldade + ativo. Ex.: "X.O......;NORMAL;1" */
    public String serializar(){
        StringBuilder sb=new StringBuilder();
        for(int v:casa) sb.append(v==X?'X':v==O?'O':'.');
        return sb.append(';').append(dificuldade.name())
                 .append(';').append(ativo?'1':'0').toString();
    }
    public boolean restaurar(String estado){
        if(estado==null) return false;
        String[] partes=estado.split(";");
        if(partes.length!=3||partes[0].length()!=9) return false;
        for(int i=0;i<9;i++){
            char c=partes[0].charAt(i);
            casa[i]=c=='X'?X:c=='O'?O:VAZIO;
        }
        try{ dificuldade=Dificuldade.valueOf(partes[1]); }
        catch(IllegalArgumentException e){ dificuldade=Dificuldade.NORMAL; }
        ativo="1".equals(partes[2])&&vencedor()==VAZIO&&!cheio(casa);
        ultimaJogadaYoio=-1;
        return true;
    }
}
