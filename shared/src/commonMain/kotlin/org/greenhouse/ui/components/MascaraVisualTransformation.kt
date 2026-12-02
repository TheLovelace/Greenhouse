package org.greenhouse.ui.components

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

class MascaraVisualTransformation(
    private val aplicarMascara: (String) -> String,
) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val mascarado = aplicarMascara(text.text)
        return TransformedText(AnnotatedString(mascarado), MascaraOffsetMapping(mascarado))
    }
}

private class MascaraOffsetMapping(
    private val mascarado: String,
) : OffsetMapping {
    override fun originalToTransformed(offset: Int): Int {
        var digitosVistos = 0
        mascarado.forEachIndexed { index, c ->
            if (c.isDigit()) {
                if (digitosVistos == offset) return index
                digitosVistos++
            }
        }
        return mascarado.length
    }

    override fun transformedToOriginal(offset: Int): Int = mascarado.take(offset).count(Char::isDigit)
}
