///[Error:Base|10]
// El permits debe listar todos los subtipos directos

sealed class Base permits Solo {
}

final class Solo extends Base {
}

final class Otro extends Base {
}
