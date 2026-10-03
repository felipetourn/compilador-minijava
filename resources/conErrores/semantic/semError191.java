///[Error:Beta|4]
// Dos tipos sellados que se listan mutuamente en permits no forman una jerarquia valida

sealed class Alfa permits Beta {
}

sealed class Beta permits Alfa {
}
