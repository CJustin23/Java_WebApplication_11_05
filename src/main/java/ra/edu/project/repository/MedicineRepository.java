package ra.edu.project.repository;

import ra.edu.project.entity.Medicine;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Repository
public interface MedicineRepository extends JpaRepository<Medicine, Long> {

    Optional<Medicine> findByMedicineCode(String medicineCode);

    List<Medicine> findByIsActiveTrue();

    @Query("SELECT m FROM Medicine m WHERE m.isActive = true")
    Page<Medicine> findActiveMedicines(Pageable pageable);

    @Query("""
            SELECT m FROM Medicine m
            WHERE m.isActive = true
              AND (
                    LOWER(m.medicineName) LIKE LOWER(CONCAT('%', :search, '%'))
                    OR LOWER(m.medicineCode) LIKE LOWER(CONCAT('%', :search, '%'))
                  )
            """)
    Page<Medicine> searchActiveMedicines(@Param("search") String search, Pageable pageable);

    // ✅ Lấy danh sách thuốc tồn kho thấp
    List<Medicine> findByStockQuantityLessThan(Integer minStock);

    // ✅ Kiểm tra tồn kho đủ không
    @Query("SELECT CASE WHEN COUNT(m) > 0 THEN true ELSE false END FROM Medicine m WHERE m.medicineId = :medicineId AND m.stockQuantity >= :quantity")
    boolean isStockSufficient(@Param("medicineId") Long medicineId, @Param("quantity") Integer quantity);

    // ✅ Trừ tồn kho
    @Modifying
    @Transactional
    @Query("UPDATE Medicine m SET m.stockQuantity = m.stockQuantity - :quantity WHERE m.medicineId = :medicineId AND m.stockQuantity >= :quantity")
    int deductStock(@Param("medicineId") Long medicineId, @Param("quantity") Integer quantity);

    // ✅ Cộng tồn kho (khi nhập hàng)
    @Modifying
    @Transactional
    @Query("UPDATE Medicine m SET m.stockQuantity = m.stockQuantity + :quantity WHERE m.medicineId = :medicineId")
    int addStock(@Param("medicineId") Long medicineId, @Param("quantity") Integer quantity);
}