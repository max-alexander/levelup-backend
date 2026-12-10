package cl.duoc.levelup.repository;

import cl.duoc.levelup.model.PurchaseOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<PurchaseOrder, Long> {
    List<PurchaseOrder> findByUserIdOrderByDateDesc(Long userId);
    List<PurchaseOrder> findAllByOrderByDateDesc();
}
