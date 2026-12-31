import models.Courier;
import models.Order;
import models.TimeInterval;
import repository.Repository;
import ScoringRules.*;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

public class DeliveryDispatcher {
    private final Repository<String, Courier> couriers = new Repository<>(Courier::getCourierId);
    private final Repository<String, Order> orders = new Repository<>(Order::getOrderId);

    public void registerCourier(Courier c) {
        couriers.add(c);
    }
    public void dispatchOrder(String orderId, String zone, String ruleConfig, Set<String> requiredTags, LocalDateTime start, LocalDateTime end, double weight, boolean express){
        Order order = new Order(orderId,zone,requiredTags,start,end,weight,express);
        ScoringRule rule = RuleFactory.parse(ruleConfig);
        Courier top = couriers.findAll(c -> c.getAvailableWeight() >= weight)
                .stream().max(Comparator.comparingDouble(c -> rule.score( c, order))).orElse(null);
        if(top == null){
            throw new IllegalStateException();
        }
        top.addOrder(order);
        top.addLoad(weight);
        top.addTimeInterval(new TimeInterval(start, end));
        orders.add(order);
    }
    public List<Order> getOrdersByZone(String zone){
        return orders.findAll(c -> c.getZone().equals(zone));
    }
    public List<Courier> getTopCouriersByLoad(){
            return couriers.getSorted(Comparator.comparingDouble(Courier::getCurrentLoad).reversed());
    }

}
