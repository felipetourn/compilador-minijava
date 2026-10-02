///[Error:Tres|12]
// Una interfaz hereda metodos genericos incompatibles de dos interfaces

interface Uno {
    <T> void m(T x);
}

interface Dos {
    <T, U> void m(T x);
}

interface Tres extends Uno, Dos {
}
