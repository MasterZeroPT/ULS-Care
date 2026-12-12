package ipca.healthcode.ulscare.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import ipca.healthcode.ulscare.ui.theme.Uls
import ipca.healthcode.ulscare.ui.theme.UlsShapes

// Campo de texto com o rótulo por cima (fica sempre visível, ajuda quem lê devagar).
@Composable
fun UlsTextField(
    label : String,
    value : String,
    onValueChange : (String) -> Unit,
    modifier : Modifier = Modifier,
    placeholder : String? = null,
    keyboardType : KeyboardType = KeyboardType.Text,
    imeAction : ImeAction = ImeAction.Next,
    onImeAction : () -> Unit = {},
    isPassword : Boolean = false,
    passwordVisible : Boolean = false,
    trailing : (@Composable () -> Unit)? = null,
) {
    val colors = Uls.colors
    var focused by remember { mutableStateOf(false) }
    Column(modifier.fillMaxWidth()) {
        Text(label, style = Uls.type.bodyStrong, color = colors.ink, modifier = Modifier.padding(start = 4.dp, bottom = 8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = Uls.metrics.controlHeight)
                .clip(UlsShapes.row)
                .background(colors.surface)
                .border(
                    width = if (focused) 2.dp else 1.dp,
                    color = if (focused) colors.accent else colors.sep,
                    shape = UlsShapes.row
                )
                .padding(start = 18.dp, end = if (trailing != null) 6.dp else 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.weight(1f).padding(vertical = 14.dp)) {
                if (value.isEmpty() && placeholder != null) {
                    Text(placeholder, style = Uls.type.body, color = colors.ink3)
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = Uls.type.body.copy(color = colors.ink),
                    cursorBrush = SolidColor(colors.accent),
                    visualTransformation = if (isPassword && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = if (isPassword) KeyboardType.Password else keyboardType,
                        imeAction = imeAction
                    ),
                    keyboardActions = KeyboardActions(onAny = { onImeAction() }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { focused = it.isFocused }
                        .semantics { contentDescription = label }
                )
            }
            if (trailing != null) {
                Spacer(Modifier.width(8.dp))
                trailing()
            }
        }
    }
}

// Palavra-passe com o botão grande «Mostrar» sempre visível (evita erros em seniores).
@Composable
fun PasswordField(
    label : String,
    value : String,
    onValueChange : (String) -> Unit,
    modifier : Modifier = Modifier,
    imeAction : ImeAction = ImeAction.Done,
    onImeAction : () -> Unit = {},
) {
    var visible by remember { mutableStateOf(false) }
    UlsTextField(
        label = label,
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        isPassword = true,
        passwordVisible = visible,
        imeAction = imeAction,
        onImeAction = onImeAction,
        trailing = {
            Box(
                modifier = Modifier
                    .height(44.dp)
                    .clip(Capsule)
                    .background(Uls.colors.fill)
                    .pressable(onClick = { visible = !visible })
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (visible) "Esconder" else "Mostrar",
                    style = Uls.type.bodyStrong,
                    color = Uls.colors.ink
                )
            }
        }
    )
}
