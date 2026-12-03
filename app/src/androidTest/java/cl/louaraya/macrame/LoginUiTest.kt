package cl.louaraya.macrame

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import cl.louaraya.macrame.ui.screens.PantallaLogin
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

/** Prueba de formulario real: habilitación, envío y navegación mediante callbacks. */
class LoginUiTest {
    @get:Rule val compose = createComposeRule()
    @Test fun formularioValidaCamposYEnviaDatos() {
        var enviado: Pair<String,String>? = null
        compose.setContent { MaterialTheme { PantallaLogin({ u,p -> enviado = u to p }, {}, {}) } }
        compose.onNodeWithText("Ingresar").performScrollTo().assertIsNotEnabled()
        compose.onNodeWithTag("login_usuario").performScrollTo().performTextInput("ana@example.com")
        compose.onNodeWithText("Ingresar").assertIsNotEnabled()
        compose.onNodeWithTag("login_clave").performScrollTo().performTextInput("Clave1234")
        compose.onNodeWithText("Ingresar").performScrollTo().assertIsEnabled().performClick()
        compose.runOnIdle { assertEquals("ana@example.com" to "Clave1234",enviado) }
    }
    @Test fun registroInvocaNavegacion() {
        var registro = false
        compose.setContent { MaterialTheme { PantallaLogin({ _,_ -> }, { registro = true }, {}) } }
        compose.onNodeWithText("Regístrate").performScrollTo().performClick()
        compose.runOnIdle { assertTrue(registro) }
    }
}
