package com.hackclient.module;

/**
 * Apelido PURAMENTE VISUAL: so troca como o seu proprio nome aparece na
 * SUA tela (a etiqueta acima da cabeca, no mundo). Nao muda seu nick
 * real, nao afeta outros jogadores e nao precisa reconectar.
 */
public class NickModule {
    private static String nick = "";

    public static String getNick() { return nick; }

    public static void setNick(String value) {
        nick = value == null ? "" : value.trim();
    }

    public static boolean hasCustomNick() { return !nick.isEmpty(); }
}
