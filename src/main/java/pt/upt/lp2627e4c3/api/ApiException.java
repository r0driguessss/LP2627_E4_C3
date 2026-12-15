package pt.upt.lp2627e4c3.api;

public class ApiException extends RuntimeException {
    private final int codigoHttp;

    public ApiException(int codigoHttp, String resposta) {
        super("HTTP " + codigoHttp + ": " + resposta);
        this.codigoHttp = codigoHttp;
    }

    public int getCodigoHttp() {
        return codigoHttp;
    }
}
