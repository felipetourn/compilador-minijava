///[Error:Alfa|12]
// Dos interfaces con el mismo metodo generico y distinta cantidad de parametros de tipo

interface Uno {
    <T> T m(T t);
}

interface Dos {
    <T, U> U m(T t);
}

class Alfa implements Uno, Dos {
    <V> V m(V t) { }
}
