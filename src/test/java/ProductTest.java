import config.DataSourceProvider;
import dao.ProductDaoImpl;
import model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import service.ProductService;
import ui.ProductController;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ProductTest {
    private ProductService service;

    @BeforeEach
    void setup() throws Exception {
        var db = new DataSourceProvider("jdbc:h2:mem:" + UUID.randomUUID()
                + ";MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1", "sa", "");
        try (var conn = db.getConnection(); var stmt = conn.createStatement()) {
            stmt.execute(Files.readString(Path.of("src/main/resources/schema.sql")));
        }
        service = new ProductService(new ProductDaoImpl(db), db);
    }

    private Product item(String sku) {
        return new Product(sku, "100% Cotton", "Fabric", new BigDecimal("5.25"), 4);
    }

    @Test
    void lifecycle() {
        var p = service.addProduct(item(" A "));
        assertNotNull(p.getId());
        assertNotNull(p.getCreatedAt());
        assertEquals(p, service.findBySku("A").orElseThrow());
        assertEquals(List.of(p), service.searchByName("% cOT"));
        assertTrue(service.searchByName("_").isEmpty());
        assertEquals(List.of(p), service.findByCategory("FABRIC"));
        assertTrue(service.updatePriceAndStock(p.getId(), BigDecimal.ONE, 0));
        assertEquals(0, service.findById(p.getId()).orElseThrow().getQuantity());
        assertTrue(service.deleteProduct(p.getId()));
        assertFalse(service.deleteProduct(p.getId()));
        assertTrue(service.getAllProducts().isEmpty());
    }

    @Test
    void rejectsInvalidData() {
        var p = item("A");
        p.setPrice(new BigDecimal("1.234"));
        assertThrows(IllegalArgumentException.class, () -> service.addProduct(p));
        p.setPrice(BigDecimal.ZERO);
        p.setQuantity(-1);
        assertThrows(IllegalArgumentException.class, () -> service.addProduct(p));
        assertThrows(IllegalArgumentException.class, () -> service.addProduct(item(" ")));
        service.addProduct(item("A"));
        assertThrows(IllegalArgumentException.class, () -> service.addProduct(item("A")));
        assertEquals(1, service.countProducts());
    }

    @Test
    void batchRollsBackOnConflict() {
        service.addProducts(List.of(item("A"), item("B")));
        assertThrows(IllegalStateException.class, () -> service.addProducts(List.of(item("C"), item("A"))));
        assertEquals(2, service.countProducts());
        assertTrue(service.findBySku("C").isEmpty());
    }

    @Test
    void consoleRespectsCancellationAndExit() {
        var input = new Scanner("2\nbad\n5\nA\nPen\nOffice\n3.50\n9\n6\n1\n\n7\n7\n1\nn\n0\n7\n1\ny\n");
        new ProductController(service, input).start();
        var p = service.findBySku("A").orElseThrow();
        assertEquals(7, p.getQuantity());
        assertEquals(new BigDecimal("3.50"), p.getPrice());
        new ProductController(service, input).start();
        assertEquals(0, service.countProducts());
    }
}
