///[Error:,|6]
// El for con var declara un solo identificador

class Alfa {
    void m() {
        for (var i = 0, j = 1; i < j; i = i + 1) ;
    }
}
