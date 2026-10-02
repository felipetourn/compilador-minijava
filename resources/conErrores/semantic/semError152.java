///[Error:Ambas|15]
// Una clase implementa dos interfaces con metodos genericos incompatibles

class Beta {
}

interface Uno {
    <T> void m(T x);
}

interface Dos {
    void m(Beta x);
}

class Ambas implements Uno, Dos {
    <T> void m(T x) { }
}
