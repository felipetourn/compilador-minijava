///[Error:dar|12]
// Un metodo final de una clase generica instanciada no puede redefinirse

class Beta {
}

class Caja<T> {
    final T dar(T x) { }
}

class CajaBeta extends Caja<Beta> {
    Beta dar(Beta x) { }
}
