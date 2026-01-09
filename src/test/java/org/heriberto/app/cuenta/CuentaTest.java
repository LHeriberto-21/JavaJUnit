package org.heriberto.app.cuenta;

import org.heriberto.app.exceptions.InsufficientFundsException;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class CuentaTest {
    Cuenta cuenta;

    @BeforeEach
    void initTestMethod(TestInfo testInfo, TestReporter testReporter) {
        this.cuenta = new Cuenta("Heriberto", new BigDecimal("1000.12345"));
        System.out.println("Iniciando función");
        System.out.println("Imprimiendo TestInfo: " + testInfo.getDisplayName()  + "\n dentro de la función " + testInfo.getTestMethod()
                + "\n y sus tags " + testInfo.getTags());
    }

    @AfterEach
    void tearDown() {
        System.out.println("Terminando la función");
    }

    @BeforeAll // es una función que le pertenece a la clase
    static void beforeAll() {
        System.out.println("Inicializando el test de la clase...");
    }

    @AfterAll
    static void afterAll() {
        System.out.println("Finalizando clase...");
    }
    // Depende de donde se encuentre nuestro punto de inserción por parte del cursor, es donde se
    // ejecutará la funcionalidad la función o la clase completa con todas las funciones...

    // probando las funciones getters, setters y constructores

    @Tag("Cuenta")
    @Nested
    @DisplayName("Clase para las referencias")
    class CuentaTestReferencias {

        @Test
        @DisplayName("Probando el nombre de la cuenta...")
        void testNombreCuenta() {

            cuenta = new Cuenta("Heriberto", new BigDecimal("1000.12345"));
            //  cuenta.setPersona("Heriberto");
            String esperado = "Heriberto";
            String real = cuenta.getPersona();
            assertNotNull(real, () -> "El objeto o la cuenta no puede ser null");
            assertEquals(esperado, real, () -> "El nombre de la cuenta no es el que se esperaba... Se esperaba: " + esperado + " pero se encontró " + real);
            assertTrue(real.equals("Heriberto"), () -> "Nombre de la cuenta esperada debe de ser igual");
        }

        @Test
        @DisplayName("Probando valores reales, no nulos, > y <")
        void testSaldoCuenta() {
            // Instancia de cuenta. Obtenemos la cuenta por saldo, pero como es BigDecimal, lo pasamos a double. Ya se sabe porqué...
            cuenta = new Cuenta("Heriberto", new BigDecimal("1000.12345"));
            assertNotNull(cuenta.getSaldo());
            // el valor esperado tiene que ser igual a un valor actual, si ambos son iguales, la condición se cumple.
            assertEquals(1000.12345, cuenta.getSaldo().doubleValue());
            // Compara el saldo con un BigDecimal, pero a su vez, se pasa la condición de que si es mayor a cero.
            // Cada vez que la condición, dependiendo el tipo, sea mayor al valor, se cumple la condición, de lo contrario, no se ejecuta...
            assertFalse(cuenta.getSaldo().compareTo(new BigDecimal("0")) < 0);
            assertTrue(cuenta.getSaldo().compareTo(BigDecimal.ZERO) > 0);
        }

        @Test
        @DisplayName("Testando valor y referencia. Función equals")
        void testReferenciaDeCuenta() {
            Cuenta accountJohn = new Cuenta("John Doe", new BigDecimal("8900.9997"));
            Cuenta newAccount = new Cuenta("John D  oe", new BigDecimal("8900.9997"));

            // Valor esperado y valor real o actual - Sale bien, pero son por referencia, es decir, son instancias de la misma clase
            // espera que no sean iguales
            // assertNotEquals(newAccount, accountJohn);

            // Esto lo hace por valor. Aunque tengan las mismas características, apuntan a diferentes lugares en la memoria...
            // Se añadió la función equals, que se pasó al objeto y se retornó la como valores iguales, es decir,
            // valor y referencia de la clase, con sus atributos y sus características
            assertEquals(newAccount, accountJohn);
        }
    }

    @Nested
    @DisplayName("Probando el saldo")
    class CuentaOperacionesTarjeta {

        @Test
        void testDebitoCuenta() {
            // Resta el saldo de la instancia de la cuenta, ya que es un nuevo objeto
            cuenta = new Cuenta("Heriberto", new BigDecimal("1000.12345"));
            cuenta.debito(new BigDecimal("100"));
            assertNotNull(cuenta.getSaldo());
            assertEquals(900, cuenta.getSaldo().intValue());
            assertEquals("900.12345", cuenta.getSaldo().toPlainString());
        }

        @Test
        void testCreditoCuenta() {
            // suma el saldo de la instancia de la cuenta, ya que es un nuevo objeto
            cuenta = new Cuenta("Heriberto", new BigDecimal("1000.12345"));
            cuenta.credito(new BigDecimal("100"));
            assertNotNull(cuenta.getSaldo());
            assertEquals(1100, cuenta.getSaldo().intValue());
            assertEquals("1100.12345", cuenta.getSaldo().toPlainString());
        }

        @Test
        void testInsufficientFundsException() {
            cuenta = new Cuenta("Heriberto", new BigDecimal("1000.12345"));
            Exception exception = assertThrows(InsufficientFundsException.class, () -> {
                cuenta.debito(new BigDecimal("2000.12345"));
            });

            String actual = exception.getMessage();
            String esperado = "Dinero insuficiente";
            assertEquals(esperado, actual);
        }

        @Test
        void testTransferirDineroCuentas() {
            cuenta = new Cuenta("John Doe", new BigDecimal("2500"));
            Cuenta cuenta2 = new Cuenta("Heriberto", new BigDecimal("1500.8989"));

            Bank bank = new Bank();
            bank.setNombre("Banco del Estado de México");
            bank.transferir(cuenta2, cuenta, new BigDecimal("500"));
            assertEquals("1000.8989", cuenta2.getSaldo().toPlainString());
            assertEquals("3000", cuenta.getSaldo().toPlainString());
        }
    }

    // Este test, son un tanto complejos, pero entendibles...
    // La mayoría de las veces que queremos hacer estas funciones, por una sola línea de código que falle
    // las demás no se presentan, no dan algún seguimiento de que como fue que falló, como falló y del porqué falló.
    // Después de hacer tantas validaciones, requerimos un poco más de funcionalidades que se agrupen en una sola.


    // Todo esto se reemplazará por programación funcional. Java 8. Funciones Lambda
    /*
    @Test
    void testRelacionBancoCuentas(){
        Cuenta cuenta = new Cuenta("John Doe", new BigDecimal("2500"));
        Cuenta cuenta2 = new Cuenta("Heriberto", new BigDecimal("1500.8989"));

        Bank bank = new Bank();
        bank.addCuenta(cuenta);
        bank.addCuenta(cuenta2);

        bank.setNombre("Banco del Estado de México");
        bank.transferir(cuenta2, cuenta, new BigDecimal("500"));

        assertEquals("1000.8989", cuenta2.getSaldo().toPlainString());
        assertEquals("3000", cuenta.getSaldo().toPlainString());

        assertEquals(2, bank.getCuentas().size());
        assertEquals("Banco del Estado de México", cuenta.getBank().getNombre());

        assertEquals("Heriberto", bank.getCuentas().stream()
                .filter(c -> c.getPersona().equals("Heriberto"))
                .findFirst()
                .get()
                .getPersona()
        );
        assertTrue(bank.getCuentas().stream()
                .anyMatch(c -> c.getPersona().equals("John Doe"))
        );
*/

    @Nested
    @DisplayName("Numero de cuentas dentro del banco")
    class RelacionCuentaBanco {

        @Test
        @Disabled // ignora las funciones
        @DisplayName("Probando relaciones con cuenta y detalles con assertAll...")
// para mostrar en el detalle
        void testRelacionesCuentaBanco() {
            cuenta = new Cuenta("John Doe", new BigDecimal("2500"));
            Cuenta cuenta2 = new Cuenta("Heriberto", new BigDecimal("1500.8989"));

            Bank bank = new Bank();
            bank.addCuenta(cuenta);
            bank.addCuenta(cuenta2);

            bank.setNombre("Banco del Estado de México");
            bank.transferir(cuenta2, cuenta, new BigDecimal("500"));

            // Función que hará lo mismo, pero almacenado en una sola y dándonos más flexibilidad
            // Adaptaciones dentro de las funciones. Ponemos una cadena en caso de que ocurra el error.
            // Cada vez que se crea una instancia en la literal, se crea y se consume en caso de error.
            // Para evitar estos tipos de casos y que el mensaje se cree, pase el error o no, debemos de hacer
            // que la función retorne esa cadena solo en caso de error y por eso la ponemos en una función lambda
            // para que no consuma recursos si no pasa el error
            assertAll(
                    () -> assertEquals("1000.8989", cuenta2.getSaldo().toPlainString(),
                            () -> "El valor del saldo de la cuenta 2 no es el esperado."),
                    () -> assertEquals("3000", cuenta.getSaldo().toPlainString(),
                            () -> "El valor del saldo de la cuenta 1 no es el esperado."),
                    () -> assertEquals(2, bank.getCuentas().size(),
                            () -> "El banco no contiene esa cantidad de cuentas dentro de su registro"),
                    () -> assertEquals("Banco del Estado de México", cuenta.getBank().getNombre(),
                            () -> "EL nombre del banco no coincide con el que se esperaba"),
                    () -> assertEquals("Heriberto", bank.getCuentas().stream()
                                    .filter(c -> c.getPersona().equals("Heriberto"))
                                    .findFirst()
                                    .get()
                                    .getPersona()
                            , () -> "La cuenta del anfitrión no se encontró o no coincide con lo que se esperaba"),
                    () -> assertTrue(bank.getCuentas().stream()
                                    .anyMatch(c -> c.getPersona().equals("John Doe")),
                            () -> "El usuario de la cuenta no existe"
                    )
            );
        }
    }

    @Test
    @DisplayName("Ahora creando un método para assumptions")
    void testSaldoCuentaDev() {

        boolean esDev = "DEV".equals(System.getProperty("ENV"));
        assumeTrue(esDev);

        cuenta = new Cuenta("Heriberto", new BigDecimal("1000.12345"));
        assertNotNull(cuenta.getSaldo());
        assertEquals(1000.12345, cuenta.getSaldo().doubleValue());
        assertFalse(cuenta.getSaldo().compareTo(new BigDecimal("0")) < 0);
        assertTrue(cuenta.getSaldo().compareTo(BigDecimal.ZERO) > 0);


    }

    @Test
    @DisplayName("Ahora creando un método para assumptions 2")
    void testSaldoCuentaDev2() {
        boolean esDev = "ENV".equals(System.getProperty("ENV"));
        assumingThat(esDev, () -> {
            cuenta = new Cuenta("Heriberto", new BigDecimal("1000.12345"));
            assertNotNull(cuenta.getSaldo());
            assertEquals(1000.12345, cuenta.getSaldo().doubleValue());
        });

        assertFalse(cuenta.getSaldo().compareTo(new BigDecimal("0")) < 0);
        assertTrue(cuenta.getSaldo().compareTo(BigDecimal.ZERO) > 0);
    }

    @Nested
    class testOperatingSystem {
        @Test
        @EnabledOnOs(OS.WINDOWS)
        void testExecute() {

        }

        @Test
        @EnabledOnOs({OS.LINUX, OS.MAC})
        void testExecuteLinuxMac() {

        }

        @Test
        @DisabledOnOs(OS.WINDOWS)
        void testNoWindows() {

        }
    }

    @Nested
    class JavaVersionTest {

        @Test
        @EnabledOnJre(JRE.JAVA_17)
        void soloJDK8() {

        }

        @Test
        @DisabledOnJre(JRE.JAVA_24)
        void testNoJDK24() {

        }

        @Test
        @EnabledIfSystemProperty(named = "java.version", matches = ".*24.*")
        void testJavaVersion() {

        }

        @Test
        @EnabledIfEnvironmentVariable(named = "JAVA_HOME", matches = ".*jdk-24.*")
        void testJavaHome() {
        }
    }

    @Nested
    class VariablesEntorno {
        @Test
        void printSystemProps() {
            Properties props = System.getProperties();
            for (Map.Entry<Object, Object> map : props.entrySet()) {
                System.out.println(map.getKey() + " - " + map.getValue());
            }
        }

        @Test
        @DisabledIfSystemProperty(named = "user.name", matches = "Heriberto")
        void testUsername() {

        }

        @Test
        @EnabledIfSystemProperty(named = "ENV", matches = "dev")
        void testEnv() {

        }

        @Test
        void testVariablesAmbiente() {
            Map<String, String> env = System.getenv();

            for (Map.Entry<String, String> envMap : env.entrySet()) {
                System.out.println(envMap.getKey() + " - " + envMap.getValue());
            }
        }

        @Test
        @EnabledIfEnvironmentVariable(named = "NUMBER_OF_PROCESSORS", matches = "8")
        void testProcesadores() {
        }

        @Test
        @EnabledIfEnvironmentVariable(named = "ENVIRONMENT", matches = "prod")
        void testDevProd() {

        }

    }

    // Las pruebas parametrizadas dependen del contexto en donde se están ejecutando.
    // Cada una de estas mismas pruebas, las anotaciones llevan un orden, separadas por comas, dentro de strings,
    // de tipo de números, con la misma finalidad de poder tener la misma secuencia como parámetros dentro de la función.
    // Pasas un cualquier archivo que tendrá algunos parámetros, obteniendo como valor cada uno de los índices...
    @Tag("Param")
    @Nested
    class TestPruebasParametrizadas {

        @DisplayName("Probando la repetición de Debito cuenta")
        @RepeatedTest(value = 5, name = "{displayName} - Repetición número {currentRepetition} de {totalRepetitions} veces :D")
        void testDebitoCuentaRepetir(RepetitionInfo info) {
            if (info.getCurrentRepetition() == 3) {
                System.out.println("Estamos en la repetición: " + info.getCurrentRepetition());
            }
            // Resta el saldo de la instancia de la cuenta, ya que es un nuevo objeto
            cuenta = new Cuenta("Heriberto", new BigDecimal("1000.12345"));
            cuenta.debito(new BigDecimal("100"));
            assertNotNull(cuenta.getSaldo());
            assertEquals(900, cuenta.getSaldo().intValue());
            assertEquals("900.12345", cuenta.getSaldo().toPlainString());
        }


        @ParameterizedTest(name = "numero {index} ejecutando con valor {0} - {argumentsWithNames}")
        @ValueSource(strings = {"100", "200", "300", "500", "700", "1000"})
        void testDebitoCuenta(String monto) {
            cuenta.debito(new BigDecimal(monto));
            assertNotNull(cuenta.getSaldo());
            // assertEquals(900, cuenta.getSaldo().intValue());
            assertTrue(cuenta.getSaldo().compareTo(BigDecimal.ZERO) > 0);
        }

        @ParameterizedTest(name = "numero {index} ejecutando con valor {0} - {argumentsWithNames}")
        @CsvSource({"1,100", "2,200", "3,300", "4,500", "5,700", "6,1000.12345"})
        void testDebitoCuentaCsvSources(String indice, String monto) {
            System.out.println(indice + " " + monto);
            cuenta.debito(new BigDecimal(monto));
            assertNotNull(cuenta.getSaldo());
            // assertEquals(900, cuenta.getSaldo().intValue());
            assertTrue(cuenta.getSaldo().compareTo(BigDecimal.ZERO) > 0);
        }


        @ParameterizedTest(name = "numero {index} ejecutando con valor {0} - {argumentsWithNames}")
        @CsvSource({"200, 100, John, Heriberto", "250, 200, Pepe, Pepe", "350, 300, Cena, Cena", "510, 500, marco, Marco", "750, 700, Nombre, Nombre", "1000.12345, 1000.12345, Cacá, Cacá"})
        void testDebitoCuentaCsvSources2(String saldo, String monto, String esperado, String actual) {
            System.out.println(saldo + " " + monto);
            cuenta.setSaldo(new BigDecimal(saldo));
            cuenta.debito(new BigDecimal(monto));
            cuenta.setPersona(actual);


            assertNotNull(cuenta.getSaldo());
            assertNotNull(cuenta.getPersona());
            assertEquals(esperado, actual);
            assertTrue(cuenta.getSaldo().compareTo(BigDecimal.ZERO) > 0);
        }


        @ParameterizedTest(name = "numero {index} ejecutando con valor {0} - {argumentsWithNames}")
        @CsvFileSource(resources = "/data.csv")
        void testDebitoCuentaCsvFileSource(String monto) {
            cuenta.debito(new BigDecimal(monto));
            assertNotNull(cuenta.getSaldo());
            // assertEquals(900, cuenta.getSaldo().intValue());
            assertTrue(cuenta.getSaldo().compareTo(BigDecimal.ZERO) > 0);
        }

        @ParameterizedTest(name = "numero {index} ejecutando con valor {0} - {argumentsWithNames}")
        @CsvFileSource(resources = "/data2.csv")
        void testDebitoCuentaCsvFileSource2(String saldo, String monto, String esperado, String actual) {
            cuenta.setSaldo(new BigDecimal(saldo));
            cuenta.debito(new BigDecimal(monto));
            cuenta.setPersona(actual);
            assertNotNull(cuenta.getSaldo());
            assertNotNull(cuenta.getPersona());

            assertEquals(esperado, actual);
            assertTrue(cuenta.getSaldo().compareTo(BigDecimal.ZERO) > 0);
        }
    }


    // este no se indexa dentro de una innerClass, ya que tiene una función de referencia que es propia de la clase raís
    @ParameterizedTest(name = "numero {index} ejecutando con valor {0} - {argumentsWithNames}")
    @Tag("Param")
    @MethodSource("montoList")
    void testDebitoCuentaMethodSource(String monto) {
        cuenta.debito(new BigDecimal(monto));
        assertNotNull(cuenta.getSaldo());
        // assertEquals(900, cuenta.getSaldo().intValue());
        assertTrue(cuenta.getSaldo().compareTo(BigDecimal.ZERO) > 0);
    }

    static List<String> montoList() {
        return Arrays.asList("100", "200", "300", "500", "700", "1000", "1000.12345");
    }

    @Nested
    class PruebasTiempo {
        @Test
        @Timeout(1)
        void testTimeout() throws InterruptedException{
            TimeUnit.MILLISECONDS.sleep(1000);
        }

        @Test
        @Timeout(value = 1000, unit = TimeUnit.MILLISECONDS)
        void testTimeout2()throws InterruptedException{
            TimeUnit.MILLISECONDS.sleep(900);
        }

        @Test
        void testTimeoutAssertions(){
            assertTimeout(Duration.ofSeconds(5), () -> TimeUnit.MILLISECONDS.sleep(5500));
        }
    }
}