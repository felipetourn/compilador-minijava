///[Error:<|7]
// El permits solo admite nombres de tipo: no admite argumentos genericos

class Caja<T> {
}

sealed class Alfa permits Caja<String> {
}

final class Beta extends Alfa {
}
