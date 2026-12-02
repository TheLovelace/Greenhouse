package org.greenhouse.ui.screens.cliente.validation

import org.greenhouse.ui.screens.cliente.model.ClienteCadastroForm
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ClienteCadastroValidatorTest {
    @Test
    fun `formatador de CPF aplica mascara e limita a 11 digitos`() {
        assertEquals("123.456.789-01", formatarCpf("123.456.789-01"))
        assertEquals("123.456.789-01", formatarCpf("123456789012345"))
        assertEquals("529.98", formatarCpf("52998"))
    }

    @Test
    fun `formatador de telefone aplica mascara com DDD`() {
        assertEquals("(11) 98765-4321", formatarTelefone("11987654321"))
        assertEquals("(11) 8765-4321", formatarTelefone("1187654321"))
        assertEquals("(11) 9", formatarTelefone("119"))
        assertEquals("", formatarTelefone("abc"))
    }

    @Test
    fun `remove espacos dos campos e converte opcionais vazios para nulo`() {
        val data =
            ClienteCadastroForm(
                nome = "  Maria Silva  ",
                telefone = "11987654321",
                whatsapp = true,
                cpf = "52998224725",
                email = "",
                ativo = true,
            ).toClienteCadastroDataOrNull()

        assertEquals("Maria Silva", data?.nome)
        assertEquals("(11) 98765-4321", data?.telefone)
        assertEquals(true, data?.whatsapp)
        assertEquals("52998224725", data?.cpf)
        assertNull(data?.email)
        assertEquals(true, data?.ativo)
    }

    @Test
    fun `exige nome e telefone`() {
        val errors = validarClienteCadastro(ClienteCadastroForm())

        assertTrue(errors.containsKey("nome"))
        assertTrue(errors.containsKey("telefone"))
    }

    @Test
    fun `rejeita campos fora dos limites`() {
        val errors =
            validarClienteCadastro(
                ClienteCadastroForm(
                    nome = "a".repeat(151),
                    telefone = "1".repeat(21),
                    email = "${"a".repeat(145)}@exemplo.com",
                ),
            )

        assertTrue(errors.containsKey("nome"))
        assertTrue(errors.containsKey("telefone"))
        assertTrue(errors.containsKey("email"))
    }

    @Test
    fun `aceita CPF e email validos e rejeita invalidos`() {
        val validos =
            validarClienteCadastro(
                ClienteCadastroForm(
                    nome = "Maria",
                    telefone = "11987654321",
                    cpf = "12345678901",
                    email = "maria@exemplo.com",
                ),
            )
        assertTrue(validos.isEmpty())

        val cpfInvalido =
            validarClienteCadastro(
                ClienteCadastroForm(nome = "Maria", telefone = "11987654321", cpf = "1234567890"),
            )
        assertTrue(cpfInvalido.containsKey("cpf"))

        val telefoneInvalido =
            validarClienteCadastro(
                ClienteCadastroForm(nome = "Maria", telefone = "98765"),
            )
        assertTrue(telefoneInvalido.containsKey("telefone"))

        val emailInvalido =
            validarClienteCadastro(
                ClienteCadastroForm(nome = "Maria", telefone = "123", email = "maria-sem-arroba"),
            )
        assertTrue(emailInvalido.containsKey("email"))
    }

    @Test
    fun `nao gera Data quando ha erros`() {
        assertNull(ClienteCadastroForm(nome = "Maria").toClienteCadastroDataOrNull())
    }
}
