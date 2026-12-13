package ipca.healthcode.ulscare

import ipca.healthcode.ulscare.models.Profile
import ipca.healthcode.ulscare.models.Tab
import ipca.healthcode.ulscare.models.UserSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

// Separadores e escala de cada perfil, como na Proposta de Sistema (2.3).
class ProfileTest {

    private fun labels(profile : Profile) = profile.tabs.map { it.label }

    @Test
    fun separadoresDeCadaPerfil() {
        assertEquals(listOf("Início", "Caixas", "Ajuda"), labels(Profile.SENIOR))
        assertEquals(listOf("Hoje", "Caixas", "Consultas", "Guias"), labels(Profile.ADULTO))
        assertEquals(listOf("Painel", "Medicação", "Convidar", "Permissões"), labels(Profile.CUIDADOR))
        assertEquals(listOf("Missões", "Medalhas", "Como estou"), labels(Profile.CRIANCA))
    }

    @Test
    fun criancaNaoTemCampoDePerguntaNemIa() {
        assertFalse(Profile.CRIANCA.hasDockQuestion)
        assertTrue(Profile.ADULTO.hasDockQuestion)
        assertFalse(Profile.CUIDADOR.hasDockQuestion)
        assertFalse(Profile.SENIOR.hasPlus)
    }

    @Test
    fun rotasSaoUnicas() {
        val routes = Tab.entries.map { it.route }
        assertEquals(routes.size, routes.toSet().size)
        Profile.entries.forEach { assertEquals(it.tabs.first().route, it.homeRoute) }
    }

    @Test
    fun letraDoSeniorEAMais() {
        assertEquals(1f, UserSettings(profile = Profile.ADULTO).textScale, 0.001f)
        assertEquals(1.38f, UserSettings(profile = Profile.SENIOR).textScale, 0.001f)
        assertEquals(1.22f, UserSettings(profile = Profile.ADULTO, largeText = true).textScale, 0.001f)
        assertEquals(1.38f * 1.22f, UserSettings(profile = Profile.SENIOR, largeText = true).textScale, 0.001f)
    }

    @Test
    fun iniciaisDoNomeCurto() {
        assertEquals("DM", UserSettings(name = "D. Maria").initials)
        assertEquals("R", UserSettings(name = "Ricardo").initials)
        assertEquals("", UserSettings(name = "").initials)
    }
}
