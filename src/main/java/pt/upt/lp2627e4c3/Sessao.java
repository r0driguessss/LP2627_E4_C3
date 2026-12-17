package pt.upt.lp2627e4c3;

import pt.upt.lp2627e4c3.dto.UtilizadorDTO;

public final class Sessao {

    private static UtilizadorDTO utilizador;

    private Sessao() { }

    public static void iniciar(UtilizadorDTO u) {
        utilizador = u;
    }

    public static void terminar() {
        utilizador = null;
    }

    public static UtilizadorDTO getUtilizador() {
        return utilizador;
    }

    public static boolean isAdmin() {
        return utilizador != null && "ADMIN".equalsIgnoreCase(utilizador.tipo());
    }
}