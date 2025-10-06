package com.avltree;

import java.util.logging.Level;
import java.util.logging.Logger;

import com.avltree.controller.AVLTreeController;
import com.avltree.service.MongoDBConnection;

/**
 * Clase principal que inicia la aplicación del Árbol AVL de Vehículos.
 * El árbol está ordenado por el número de placa del vehículo.
 * Incluye conexión con MongoDB Atlas para persistencia de datos.
 */
public class Main {
    public static void main(String[] args) {
        try {
            // Configurar logging para reducir la verbosidad de MongoDB
            configureLogging();

            System.out.println("==============================================");
            System.out.println("🚗  SISTEMA AVL - GESTIÓN DE VEHÍCULOS");
            System.out.println("==============================================");
            System.out.println("🔧 Inicializando aplicación...\n");

            // Intentar conectar con MongoDB antes de iniciar el sistema
            if (waitForMongoDBConnection()) {
                AVLTreeController controller = new AVLTreeController();
                controller.run();
            } else {
                System.err.println("\n❌ No se pudo establecer conexión con MongoDB Atlas.");
                System.err.println("💡 Revise su configuración y vuelva a intentarlo.");
                System.exit(1);
            }

        } catch (Exception e) {
            System.err.println("\n⚠️  Error fatal en la aplicación:");
            e.printStackTrace();
            System.err.println("\nPosibles causas:");
            System.err.println(" - Falta el archivo .env con las credenciales de MongoDB.");
            System.err.println(" - Error en el URI o usuario de MongoDB Atlas.");
            System.err.println(" - No hay conexión a internet o firewall bloqueando la conexión.");
            System.err.println(" - Dependencias no configuradas en el proyecto.");
            System.exit(1);
        }
    }

    /**
     * Espera a que se establezca la conexión con MongoDB Atlas
     * realizando varios intentos antes de abortar.
     */
    private static boolean waitForMongoDBConnection() {
        System.out.println("🔄 Conectando con MongoDB Atlas...");

        int maxAttempts = 5;
        int attemptDelay = 2000; // 2 segundos entre intentos

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                System.out.printf("   Intento %d/%d...\n", attempt, maxAttempts);

                MongoDBConnection mongoConnection = MongoDBConnection.getInstance();

                if (mongoConnection.isConnected()) {
                    System.out.println("\n✅ ¡Conexión establecida con MongoDB Atlas!");
                    System.out.println("📦 Base de datos disponible.");
                    System.out.println("🚀 Iniciando controlador principal...\n");
                    return true;
                }

            } catch (Exception e) {
                System.err.printf("❌ Error en intento %d: %s\n", attempt, e.getMessage());

                if (attempt < maxAttempts) {
                    System.out.printf("⏳ Reintentando en %d segundos...\n",
                            attemptDelay / 1000);
                    try {
                        Thread.sleep(attemptDelay);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        return false;
                    }
                }
            }
        }

        System.err.println("\n❌ No se logró conexión con MongoDB tras múltiples intentos.");
        System.err.println("Verifique:");
        System.err.println(" - Su conexión a internet");
        System.err.println(" - El archivo .env con las credenciales correctas");
        System.err.println(" - Que el cluster de MongoDB Atlas esté activo");
        System.err.println(" - Las IPs autorizadas en el panel de Atlas");
        return false;
    }

    /**
     * Configura el sistema de logging para silenciar mensajes de MongoDB Driver
     * y mantener la consola limpia.
     */
    private static void configureLogging() {
        // Reducir nivel de logs de MongoDB a WARN
        System.setProperty("org.slf4j.simpleLogger.log.org.mongodb.driver", "warn");

        Logger mongoLogger = Logger.getLogger("org.mongodb.driver");
        mongoLogger.setLevel(Level.WARNING);

        Logger rootLogger = Logger.getLogger("");
        rootLogger.setLevel(Level.INFO);
    }
}
