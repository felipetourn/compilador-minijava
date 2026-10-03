///[Error:Hija|7]
// Un tipo final no puede aparecer en el permits de otro tipo sellado

final class Hija {
}

sealed class Base permits Hija {
}
