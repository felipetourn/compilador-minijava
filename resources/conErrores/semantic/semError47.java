///[Error:Beta|8]
// Tipo no generico usado con argumento en un retorno

class Beta {
}

class Alfa {
    Beta<Alfa> obtener() { }
}
