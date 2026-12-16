package com.pedroca.yoio.motor;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 12.1: conta de verdade no chat.
 *
 * Nome de exibicao separado do @username ("vc pode botar nome sem
 * ser o user"): o yoio pega os dados da conta logada e responde
 * "dados da minha conta", "qual meu user", "qual meu nome".
 *
 * Fluxo conversacional do nome (pedido literal do Pedro): quando
 * ainda nao ha nome de exibicao, o yoio pergunta "qual e seu nome!"
 * e a proxima resposta curta do usuario vira o nome de exibicao,
 * confirmado chamando a pessoa pelo nome. Nao pergunta de novo
 * toda vez se ja tem nome (nem se a pessoa pulou a pergunta).
 *
 * Regras puras, sem IA: so padrao, validacao e montagem de texto
 * com os dados reais passados pelo app. Senha, hash e token NUNCA
 * entram no resumo da conta.
 */
public final class Conta {
    private Conta() {}

    public static final String PERGUNTA_NOME = "qual e seu nome!";
    public static final int NOME_MAX = 40;

    // ---------- validacao do nome de exibicao ----------

    /**
     * Limpa e valida um nome de exibicao. Devolve o nome pronto pra
     * salvar (caixa e acentos preservados) ou null se nao serve:
     * vazio, longo demais, com @/!/controle ou so pontuacao.
     * Nome pode ter espaco ("Pedroca Divo"), acento, numero, ponto,
     * hifen, underline e apostrofo. Nao e username: nao precisa ser
     * unico nem seguir a regra do login.
     */
    public static String validarNome(String bruto) {
        if (bruto == null) return null;
        String n = bruto.trim().replaceAll("\\s+", " ");
        n = n.replaceAll("^[\"'“”]+|[\"'“”.,;:!?]+$", "").trim();
        if (n.length() == 0 || n.length() > NOME_MAX) return null;
        if (!n.matches("[\\p{L}\\p{N}][\\p{L}\\p{N} ._'\\-]*")) return null;
        if (n.split(" ").length > 5) return null;
        return n;
    }

    // ---------- trocar o nome falando ----------

    private static final Pattern[] TROCA_NOME = {
        Pattern.compile("(?i)^!nome\\s+(.+)$"),
        Pattern.compile("(?i)^(?:muda|troca|altera|coloca|bota|põe|poe)\\s+"
            + "(?:o\\s+)?meu\\s+nome\\s+(?:pra|para|de)\\s+(.+)$"),
        Pattern.compile("(?i)^meu\\s+nome\\s+(?:é|e)\\s+(.+)$"),
        Pattern.compile("(?i)^me\\s+chamo\\s+(.+)$"),
        Pattern.compile("(?i)^(?:pode\\s+)?me\\s+chama(?:r)?\\s+de\\s+(.+)$"),
        Pattern.compile("(?i)^nome\\s+de\\s+exibi[cç][aã]o\\s*[:=]?\\s+(.+)$"),
    };

    /**
     * "meu nome é X" / "muda meu nome pra X" / "!nome X" -> X validado.
     * "muda seu nome pra X" (nome do bot) NAO casa: so "meu nome".
     * Devolve null se a frase nao e troca de nome ou o nome nao serve.
     */
    public static String extrairTrocaNome(String raw) {
        if (raw == null) return null;
        String t = raw.trim();
        for (Pattern p : TROCA_NOME) {
            Matcher m = p.matcher(t);
            if (m.find()) return validarNome(m.group(1));
        }
        return null;
    }

    /** A frase tenta trocar o nome, mesmo que o nome nao sirva? */
    public static boolean tentaTrocarNome(String raw) {
        if (raw == null) return false;
        String t = raw.trim();
        for (Pattern p : TROCA_NOME) if (p.matcher(t).find()) return true;
        return false;
    }

    // ---------- pedidos sobre a conta ----------

    static String norm(String s) {
        if (s == null) return "";
        String n = Normalizer.normalize(s.toLowerCase(Locale.US),
            Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return n.replaceAll("[?!.,;:]", " ").replaceAll("\\s+", " ").trim();
    }

    public static boolean ehPedidoDados(String raw) {
        String n = norm(raw);
        return n.equals("!conta") || n.equals("!dados") || n.equals("minha conta")
            || n.equals("dados da minha conta") || n.equals("dados da conta")
            || n.equals("mostra minha conta") || n.equals("mostra os dados da minha conta")
            || n.equals("quais sao os dados da minha conta")
            || n.equals("pega os dados da minha conta")
            || n.equals("pega meus dados") || n.equals("meus dados")
            || n.equals("dados da conta ai") || n.equals("conta");
    }

    public static boolean ehPedidoUser(String raw) {
        String n = norm(raw);
        return n.equals("!user") || n.equals("qual meu user")
            || n.equals("qual e meu user") || n.equals("qual meu username")
            || n.equals("qual e meu username") || n.equals("meu user")
            || n.equals("meu username") || n.equals("qual o meu user")
            || n.equals("qual o meu username");
    }

    public static boolean ehPedidoNome(String raw) {
        String n = norm(raw);
        return n.equals("!nome") || n.equals("qual meu nome")
            || n.equals("qual e meu nome") || n.equals("como me chamo")
            || n.equals("meu nome") || n.equals("qual o meu nome");
    }

    /**
     * "qual minha senha" e amigos: abre o pop-up da senha salva no
     * aparelho. Nao casa "esqueci minha senha" nem frase sobre senha
     * de outra coisa ("senha do wifi").
     */
    public static boolean ehPedidoSenha(String raw) {
        String n = norm(raw);
        return n.equals("qual minha senha") || n.equals("qual e minha senha")
            || n.equals("mostra minha senha") || n.equals("me mostra minha senha")
            || n.equals("minha senha") || n.equals("senha da conta")
            || n.equals("qual a senha da conta") || n.equals("qual minha senha atual");
    }

    // ---------- respostas com os dados reais ----------

    /**
     * Resumo da conta logada. Campo ausente = fala que nao botou
     * ainda, nunca inventa. Senha/hash/token nao entram aqui.
     * conversas < 0 = nao sabe a contagem, omite a linha.
     */
    public static String resumo(String nome, String username, String pais,
                                String idioma, int conversas, String versao,
                                boolean sincronizado) {
        String user = username == null ? "" : username.trim();
        if (user.length() > 0 && !user.startsWith("@")) user = "@" + user;
        StringBuilder sb = new StringBuilder("dados da tua conta 🐰");
        if (nome != null && nome.trim().length() > 0)
            sb.append("\n• nome: ").append(nome.trim());
        else
            sb.append("\n• nome: ainda não botou — manda “meu nome é …” "
                + "ou Configurações → Nome");
        sb.append("\n• user: ").append(user.length() > 0 ? user : "não logado");
        if (pais != null && pais.trim().length() > 0)
            sb.append("\n• país: ").append(pais.trim());
        if (idioma != null && idioma.trim().length() > 0)
            sb.append("\n• idioma: ").append(idioma.trim().toUpperCase(Locale.US));
        if (conversas >= 0)
            sb.append("\n• conversas salvas: ").append(conversas);
        sb.append("\n• chats na conta: ")
          .append(sincronizado ? "sincronizando com o banco ✅"
                                 : "só neste aparelho por enquanto");
        if (versao != null && versao.trim().length() > 0)
            sb.append("\n• yoio: ").append(versao.trim())
              .append(" · Yoio 3.0 Hummingbird · motor YIO-2");
        sb.append("\n• senha: manda !senha que eu abro o pop-up "
            + "(não mostro ela aqui no resumo)");
        return sb.toString();
    }

    public static String respostaNome(String nome, String username) {
        String user = username == null ? "" : username.trim();
        if (user.length() > 0 && !user.startsWith("@")) user = "@" + user;
        if (nome != null && nome.trim().length() > 0)
            return "teu nome é " + nome.trim()
                + (user.length() > 0 ? " 🐰 (user " + user + ")" : " 🐰");
        return "ainda não botou nome 🐰 teu user é "
            + (user.length() > 0 ? user : "—")
            + ", mas nome pode ser outro: manda “meu nome é …” "
            + "que eu guardo separado do user.";
    }

    public static String respostaUser(String username, String nome) {
        String user = username == null ? "" : username.trim();
        if (user.length() > 0 && !user.startsWith("@")) user = "@" + user;
        if (user.length() == 0) return "tu não tá logado ainda 🐰";
        String r = "teu user é " + user + " 🐰";
        if (nome != null && nome.trim().length() > 0)
            r += " (nome: " + nome.trim() + ")";
        return r;
    }

    public static String confirmacaoNome(String nome, String username) {
        String user = username == null ? "" : username.trim();
        if (user.length() > 0 && !user.startsWith("@")) user = "@" + user;
        // 12.5: quem acabou de chegar nao sabe o que e "user";
        // o @username continua em !conta / "qual meu user".
        return "pronto, " + nome + " 🐰✨ guardei teu nome. "
            + "pode conversar do teu jeito comigo.";
    }

    // ---------- fluxo: "qual e seu nome!" -> resposta curta ----------

    /**
     * Maquina de estados do fluxo do nome, testavel sem Android.
     * O app guarda aguardando/jaPerguntou nas prefs e chama aqui.
     */
    public static final class FluxoNome {
        public boolean aguardando;
        public boolean jaPerguntou;

        public FluxoNome(boolean aguardando, boolean jaPerguntou) {
            this.aguardando = aguardando;
            this.jaPerguntou = jaPerguntou;
        }

        /**
         * Se nao ha nome e nunca perguntou, devolve a pergunta e
         * passa a aguardar a resposta. Com nome ou ja perguntado,
         * devolve null (nao pergunta de novo toda vez).
         */
        public String perguntarSePrecisa(String nomeAtual) {
            if (nomeAtual != null && nomeAtual.trim().length() > 0) {
                aguardando = false;
                return null;
            }
            if (jaPerguntou || aguardando) return null;
            jaPerguntou = true;
            aguardando = true;
            return PERGUNTA_NOME;
        }

        public enum Desfecho { NOME_SALVO, PULOU, NAO_E_NOME, NAO_AGUARDAVA }

        public static final class Resultado {
            public final Desfecho desfecho;
            public final String nome; // so em NOME_SALVO
            Resultado(Desfecho d, String n) { desfecho = d; nome = n; }
        }

        /**
         * A proxima mensagem depois da pergunta: resposta curta
         * vira o nome ("Pedroca"), "meu nome é Pedroca" tambem.
         * "depois"/"pula"/"não quero" pula sem salvar. Comando,
         * pergunta ou texto longo nao vira nome (NAO_E_NOME) e o
         * fluxo fecha pra nao prender a conversa.
         */
        public Resultado responder(String raw) {
            if (!aguardando)
                return new Resultado(Desfecho.NAO_AGUARDAVA, null);
            aguardando = false;
            if (raw == null) return new Resultado(Desfecho.NAO_E_NOME, null);
            String t = raw.trim();
            String n = norm(t);
            if (n.equals("depois") || n.equals("pula") || n.equals("pular")
                    || n.equals("nao quero") || n.equals("agora nao")
                    || n.equals("sem nome") || n.equals("nenhum")
                    || n.equals("nao") || n.equals("nn"))
                return new Resultado(Desfecho.PULOU, null);
            String viaFrase = extrairTrocaNome(t);
            if (viaFrase != null)
                return new Resultado(Desfecho.NOME_SALVO, viaFrase);
            if (t.startsWith("!") || t.endsWith("?")
                    || t.split("\\s+").length > 4)
                return new Resultado(Desfecho.NAO_E_NOME, null);
            String nome = validarNome(t);
            if (nome == null) return new Resultado(Desfecho.NAO_E_NOME, null);
            return new Resultado(Desfecho.NOME_SALVO, nome);
        }
    }
}
