///[Error:Caja|10]
// No se puede heredar de una clase final generica, con argumento

class Beta {
}

final class Caja<T> {
}

class CajaBeta extends Caja<Beta> {
}
