///[Error:final|6]
// El for con tipo no puede marcar el final de su unico identificador

class Alfa {
    void m() {
        for (int final i = 0; i < 1; i = i + 1) ;
    }
}
