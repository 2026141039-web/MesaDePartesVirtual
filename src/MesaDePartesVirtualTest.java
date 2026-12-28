import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class MesaDePartesVirtualTest {

    @Test
    void deberiaRegistrarYAtenderEnOrdenFIFO() {
        // Arrange
        MesaDePartesVirtual sistema = new MesaDePartesVirtual();
        MesaDePartesVirtual.Solicitud s1 = new MesaDePartesVirtual.Solicitud(
                "TR-01", "Ana Perez", MesaDePartesVirtual.TipoDocumento.CONSTANCIA_ESTUDIOS);
        MesaDePartesVirtual.Solicitud s2 = new MesaDePartesVirtual.Solicitud(
                "TR-02", "Luis Gomez", MesaDePartesVirtual.TipoDocumento.CONSTANCIA_LOGROS);

        // Act
        sistema.registrar(s1);
        sistema.registrar(s2);
        MesaDePartesVirtual.Solicitud atendida = sistema.atenderSiguiente();

        // Assert
        assertEquals("TR-01", atendida.getCodigo());
        assertTrue(atendida.isAtendida());
        assertEquals(1, sistema.totalPendientes());
        assertEquals(1, sistema.totalAtendidas());
        assertEquals("TR-01", sistema.verUltimaAtendida().getCodigo());
    }

    @Test
    void deberiaDevolverNullCuandoNoHayPendientes() {
        MesaDePartesVirtual sistema = new MesaDePartesVirtual();
        assertNull(sistema.atenderSiguiente());
    }

    @Test
    void deberiaLanzarExcepcionConDatosInvalidos() {
        MesaDePartesVirtual sistema = new MesaDePartesVirtual();
        assertThrows(IllegalArgumentException.class, () -> sistema.registrar(null));
        assertThrows(IllegalArgumentException.class, () ->
                new MesaDePartesVirtual.Solicitud("", "Carlos", MesaDePartesVirtual.TipoDocumento.CERTIFICADO_NOTAS));
    }
}