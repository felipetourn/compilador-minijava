///[SinErrores]
// Encabezados: cada forma de <HerenciaOpcional>, <ExtensionOpcional>, <GenericidadOpcional> y
// <PermitsOpcional>, con tipos declarados antes, despues y con genericos en todas las posiciones

class Despu {
}

interface Contrato {
}

class ConGenerica<T> {
}

final class ExtiendeDespues extends Tarde {
}

class Tarde {
}

class ExtiendeAntes extends Antes {
}

class Antes {
}

class Implementa implements Contrato {
}

class ImplementaGenerica<T> implements Contrato {
}

class ExtiendeGenerica extends ConGenerica<String> {
}

interface ExtiendeGenericaInterfaz extends Contrato {
}

class ConDos implements Contrato, Otra2 {
}

interface Otra2 {
}

interface Varios extends Contrato, Auxiliar {
}

interface Auxiliar {
}

sealed class Sellada extends Despu permits Uno, Dos {
}

final class Uno extends Sellada {
}

final class Dos extends Sellada {
}

sealed class SelladaSinPermits {
}

final class Tres extends SelladaSinPermits {
}
