package cl.duoc.aulalab.madel;

import java.util.ArrayList;
import java.util.List;

public class Prueba {

    public static void main(String[] args) {
        // 1. Probar creación de Institución (C4)
        Institucion inst = new Institucion("ENT-0001", "Liceo Científico Sur", "contacto@liceosur.cl");

        // 2. Probar los dos casos oficiales de la Sección 4 del enunciado
        ReservaTaller r1 = new TallerQuimica("LAB-0001", "Taller de reacciones", 2, inst, 10, "avanzado");
        ReservaTaller r2 = new TallerRobotica("LAB-0002", "Sensores y motores", 3, inst, "completo", "autónoma");

        // 3. Probar polimorfismo en colección tipada (EA1)
        List<ReservaTaller> solicitudes = new ArrayList<>();
        solicitudes.add(r1);
        solicitudes.add(r2);

        int totalGeneral = 0;
        for (ReservaTaller r : solicitudes) {
            System.out.println(r.obtenerResumen());
            totalGeneral += r.calcularValor();
        }
        System.out.println("Total polimórfico: $" + totalGeneral);

        // 4. Probar que las validaciones rechazan datos malos (C7)
        try {
            new TallerQuimica("LAB-0003", "Prueba inválida", 0, inst, 10, "inicial");
            System.out.println("ERROR: Debió rechazar 0 sesiones.");
        } catch (IllegalArgumentException e) {
            System.out.println("Validación OK: " + e.getMessage());
        }
    }
}