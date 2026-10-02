///[Error:m|12]
// El parametro de tipo del metodo oculta al de la clase: no se sustituye por el argumento Beta

class Beta {
}

class Envase<T> {
    <T> T m(T x) { }
}

class Concreto extends Envase<Beta> {
    <U> Beta m(Beta x) { }
}
