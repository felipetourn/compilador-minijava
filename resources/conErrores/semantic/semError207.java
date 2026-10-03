///[Error:Object|4]
// Las clases predefinidas no pueden aparecer en un permits: no tienen subtipos declarables

sealed class Figura permits Object {
}

final class Circulo extends Figura {
}
