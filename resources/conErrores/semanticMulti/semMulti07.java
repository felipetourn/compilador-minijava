///[Error:m|12][Error:n|13][Error:s|14][Error:Impl|31][Error:Impl|31][Error:Impl|31]
// Errores de consolidacion: cada redefinicion incorrecta se reporta por separado, y cada metodo
// de interfaz no implementado tambien, salvo los que ya tienen un conflicto entre interfaces

class Padre {
    void m() { }
    int n(int x) { return 0; }
    static void s() { }
}

class Hijo extends Padre {
    int m() { return 0; }
    int n(char x) { return 0; }
    void s() { }
}

interface Ii {
    void a();
    void b();
}

interface Jj {
    void a();
    int c();
}

interface Kk {
    char c();
}

class Impl implements Ii, Jj, Kk {
}
