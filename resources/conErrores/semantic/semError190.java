///[Error:Base|4]
// Un tipo no puede listarse a si mismo en su propio permits

sealed class Base permits Base {
}

final class Hija extends Base {
}
