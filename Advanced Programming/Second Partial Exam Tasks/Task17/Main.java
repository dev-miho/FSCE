import models.Courier;
import models.Order;
import ScoringRules.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

public class Main {
    public static void main(String[] args) {
        DeliveryDispatcher dispatcher = new DeliveryDispatcher();

        // 1. Регистрација на доставувачи
        Courier c1 = new Courier("C1", Set.of("FRAGILE", "COLD"), 50.0, 4.8);
        Courier c2 = new Courier("C2", Set.of("HEAVY", "FRAGILE"), 100.0, 4.2);
        Courier c3 = new Courier("C3", Set.of("COLD", "HEAVY"), 40.0, 4.9);

        dispatcher.registerCourier(c1);
        dispatcher.registerCourier(c2);
        dispatcher.registerCourier(c3);

        // Тест за дупликат ID (опционално)
        try {
            dispatcher.registerCourier(new Courier("C1", Set.of("COLD"), 20.0, 3.0));
            System.out.println("FAIL: Требаше да фрли исклучок за дупликат ID");
        } catch (IllegalArgumentException e) {
            System.out.println("OK: Фрли исклучок за дупликат ID -> " + e.getMessage());
        }

        LocalDateTime t1Start = LocalDateTime.of(2026, 12, 30, 10, 0);
        LocalDateTime t1End   = LocalDateTime.of(2026, 12, 30, 12, 0);

        LocalDateTime t2Start = LocalDateTime.of(2026, 12, 30, 11, 0); // се преклопува со t1
        LocalDateTime t2End   = LocalDateTime.of(2026, 12, 30, 13, 0);

        LocalDateTime t3Start = LocalDateTime.of(2026, 12, 30, 14, 0); // нема преклопување
        LocalDateTime t3End   = LocalDateTime.of(2026, 12, 30, 16, 0);

        // 2. Доделување нарачки со различни правила
        System.out.println("\n--- Dispatching Orders ---");

        // O1: TAG_MATCH -> C1 има 100% совпаѓање (FRAGILE, COLD)
        dispatcher.dispatchOrder(
                "O1", "Centar", "TAG_MATCH",
                Set.of("FRAGILE", "COLD"),
                t1Start, t1End, 15.0, false
        );
        System.out.println("O1 доделена (очекувано C1)");

        // O2: LOAD_FREE+EXPRESS_BONUS -> C2 има најмногу слободна тежина (100.0)
        dispatcher.dispatchOrder(
                "O2", "Karpos", "LOAD_FREE+EXPRESS_BONUS",
                Set.of("HEAVY"),
                t3Start, t3End, 30.0, true
        );
        System.out.println("O2 доделена (очекувано C2)");

        // O3: HYBRID+RATING_BOOST+OVERLAP_PENALTY ->
        // t2 се преклопува со t1 на C1, па OVERLAP_PENALTY треба да му одземе -25.0 поени
        dispatcher.dispatchOrder(
                "O3", "Centar", "HYBRID+RATING_BOOST+OVERLAP_PENALTY",
                Set.of("COLD"),
                t2Start, t2End, 10.0, true
        );
        System.out.println("O3 доделена (очекувано C3 заради казна за преклопување на C1)");

        // 3. Тест кога нема доставувач со доволен капацитет
        try {
            dispatcher.dispatchOrder(
                    "O4", "Aerodrom", "LOAD_FREE",
                    Set.of("HEAVY"),
                    t3Start, t3End, 500.0, false
            );
            System.out.println("FAIL: Требаше да фрли IllegalStateException за O4");
        } catch (IllegalStateException e) {
            System.out.println("OK: Нема доставувач за O4 -> " + e.getMessage());
        }

        // 4. Проверка на getOrdersByZone
        System.out.println("\n--- Orders in zone 'Centar' ---");
        List<Order> centarOrders = dispatcher.getOrdersByZone("Centar");
        centarOrders.forEach(o -> System.out.println(o.getOrderId() + " (" + o.getZone() + ")"));

        // 5. Проверка на getTopCouriersByLoad (опаѓачки по currentLoad)
        System.out.println("\n--- Top Couriers by Load ---");
        List<Courier> topCouriers = dispatcher.getTopCouriersByLoad();
        topCouriers.forEach(c -> System.out.println(
                c.getCourierId() + " -> Load: " + c.getCurrentLoad() + "/" + c.getMaxWeight()
        ));
    }
}