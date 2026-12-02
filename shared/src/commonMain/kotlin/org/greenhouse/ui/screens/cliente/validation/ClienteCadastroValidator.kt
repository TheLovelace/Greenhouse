package org.greenhouse.ui.screens.cliente.validation

import org.greenhouse.ui.screens.cliente.model.ClienteCadastroData
import org.greenhouse.ui.screens.cliente.model.ClienteCadastroForm

fun formatarCpf(entrada: String): String {
    val digitos = entrada.filter(Char::isDigit).take(11)
    return when {
        digitos.length <= 3 -> digitos
        digitos.length <= 6 -> "${digitos.take(3)}.${digitos.drop(3)}"
        digitos.length <= 9 -> "${digitos.take(3)}.${digitos.substring(3, 6)}.${digitos.drop(6)}"
        else -> "${digitos.take(3)}.${digitos.substring(3, 6)}.${digitos.substring(6, 9)}-${digitos.drop(9)}"
    }
}

fun formatarTelefone(entrada: String): String {
    val digitos = entrada.filter(Char::isDigit).take(11)
    return when {
        digitos.isEmpty() -> ""
        digitos.length <= 2 -> "($digitos"
        digitos.length <= 6 -> "(${digitos.take(2)}) ${digitos.drop(2)}"
        digitos.length <= 10 -> "(${digitos.take(2)}) ${digitos.substring(2, 6)}-${digitos.drop(6)}"
        else -> "(${digitos.take(2)}) ${digitos.substring(2, 7)}-${digitos.drop(7)}"
    }
}

fun formatarDataBrasileira(entrada: String): String {
    val digitos = entrada.filter(Char::isDigit).take(8)
    return when {
        digitos.length <= 2 -> digitos
        digitos.length <= 4 -> "${digitos.take(2)}/${digitos.drop(2)}"
        else -> "${digitos.take(2)}/${digitos.substring(2, 4)}/${digitos.drop(4)}"
    }
}

fun validarClienteCadastro(form: ClienteCadastroForm): Map<String, String> {
    val erros = mutableMapOf<String, String>()
    val nome = form.nome.trim()
    val telefone = form.telefone.trim()
    val cpf = form.cpf.trim()
    val email = form.email.trim()

    if (nome.isEmpty()) {
        erros["nome"] = "O nome do cliente é obrigatório"
    } else if (nome.length > 150) {
        erros["nome"] = "O nome deve ter no máximo 150 caracteres"
    }

    val telefoneDigitos = telefone.filter(Char::isDigit)
    if (telefoneDigitos.isEmpty()) {
        erros["telefone"] = "O telefone do cliente é obrigatório"
    } else if (telefoneDigitos.length !in 10..11) {
        erros["telefone"] = "Informe um telefone válido com DDD (ex.: (11) 98765-4321)"
    }

    val cpfDigitos = cpf.filter(Char::isDigit)
    if (cpfDigitos.isNotEmpty() && cpfDigitos.length != 11) {
        erros["cpf"] = "O CPF deve conter 11 dígitos numéricos"
    }

    if (email.isNotEmpty()) {
        if (email.length > 150) {
            erros["email"] = "O e-mail deve ter no máximo 150 caracteres"
        } else if (!email.matches(Regex("""[^@\s]+@[^@\s]+\.[^@\s]+"""))) {
            erros["email"] = "Informe um e-mail válido"
        }
    }

    if (form.dataNascimento.isNotBlank() && form.dataNascimento.toIsoDateOrNull() == null) {
        erros["dataNascimento"] = "Informe uma data de nascimento válida"
    }

    return erros
}

fun ClienteCadastroForm.toClienteCadastroDataOrNull(): ClienteCadastroData? {
    if (validarClienteCadastro(this).isNotEmpty()) return null

    return ClienteCadastroData(
        nome = nome.trim(),
        telefone = formatarTelefone(telefone),
        whatsapp = whatsapp,
        cpf = cpf.filter(Char::isDigit).ifEmpty { null },
        email = email.trim().ifEmpty { null },
        dataNascimento = dataNascimento.toIsoDateOrNull(),
        ativo = ativo,
    )
}

private fun String.toIsoDateOrNull(): String? {
    val digitos = filter(Char::isDigit)
    if (digitos.length != 8) return null

    val day = digitos.substring(0, 2).toInt()
    val month = digitos.substring(2, 4).toInt()
    val year = digitos.substring(4, 8).toInt()
    if (month !in 1..12) return null
    val daysInMonth =
        when (month) {
            2 -> if (year.isLeapYear()) 29 else 28
            4, 6, 9, 11 -> 30
            else -> 31
        }

    if (day !in 1..daysInMonth) return null
    return "${year.toString().padStart(4, '0')}-${month.toString().padStart(2, '0')}-${day.toString().padStart(2, '0')}"
}

private fun Int.isLeapYear(): Boolean = this % 4 == 0 && (this % 100 != 0 || this % 400 == 0)
