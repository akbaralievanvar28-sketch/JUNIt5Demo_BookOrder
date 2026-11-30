package nye.valyis.progtech;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// ==========================================
// 3. JUNIT 5 TEST CLASS: BookOrderManagerTest
// ==========================================
class BookOrderManagerTest {

    private BookOrderManager manager;
    private Book sampleBook;

    @BeforeEach
    void setUp() {
        manager = new BookOrderManager();
        sampleBook = new Book("Java Programming", 100.0, 10);
        manager.addBookToInventory(sampleBook);
    }

    @AfterEach
    void tearDown() {
        manager = null;
        sampleBook = null;
    }

    @Test
    void testCalculateOrderTotalStandard() {
        double total = manager.calculateOrderTotal("Java Programming", 2);
        assertEquals(200.0, total, 0.001, "Total should be 200.0 without discount.");
    }

    @Test
    void testCalculateOrderTotalWithDiscount() {
        manager.setDiscountRate(0.1);
        double total = manager.calculateOrderTotal("Java Programming", 2);
        assertEquals(180.0, total, 0.001, "Total should be 180.0 with 10% discount.");
    }

    @Test
    void testCalculateOrderTotalNullTitleThrowsException() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            manager.calculateOrderTotal(null, 1);
        });
        assertEquals("Book title cannot be null or empty.", exception.getMessage());
    }

    // ==========================================
    // HOMEWORK SECTION: 100% BRANCH COVERAGE
    // ==========================================

    @Test
    void testAddNullBookThrowsException() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            manager.addBookToInventory(null);
        });
        assertEquals("Book cannot be null.", exception.getMessage());
    }

    @Test
    void testSetInvalidDiscountRateThrowsException() {
        Exception lowEx = assertThrows(IllegalArgumentException.class, () -> {
            manager.setDiscountRate(-0.1);
        });
        assertEquals("Discount rate must be between 0.0 and 1.0.", lowEx.getMessage());

        Exception highEx = assertThrows(IllegalArgumentException.class, () -> {
            manager.setDiscountRate(1.1);
        });
        assertEquals("Discount rate must be between 0.0 and 1.0.", highEx.getMessage());

        assertDoesNotThrow(() -> manager.setDiscountRate(0.0));
        assertDoesNotThrow(() -> manager.setDiscountRate(1.0));
    }

    @Test
    void testCalculateOrderTotalInsufficientStock() {
        Exception exception = assertThrows(IllegalStateException.class, () -> {
            manager.calculateOrderTotal("Java Programming", 11);
        });
        assertEquals("Insufficient stock available.", exception.getMessage());
    }

    @Test
    void testProcessCheckoutSuccessAndStockReduction() {
        boolean result = manager.processCheckout("Java Programming", 3, true);
        assertTrue(result);
        assertEquals(7, sampleBook.getStock());
    }

    @Test
    void testCalculateOrderTotalEmptyTitleAndInvalidQuantity() {
        assertThrows(IllegalArgumentException.class, () -> manager.calculateOrderTotal("   ", 1));
        assertThrows(IllegalArgumentException.class, () -> manager.calculateOrderTotal("Java Programming", 0));
        assertThrows(IllegalArgumentException.class, () -> manager.calculateOrderTotal("Java Programming", -2));
    }

    @Test
    void testCalculateOrderTotalBookNotFoundInMultipleBooks() {
        manager.addBookToInventory(new Book("Clean Code", 150.0, 5));
        assertThrows(IllegalStateException.class, () -> manager.calculateOrderTotal("Non Existent", 1));
        assertEquals(300.0, manager.calculateOrderTotal("Clean Code", 2), 0.001);
    }

    @Test
    void testProcessCheckoutInvalidInputsAndLoopBranches() {
        assertFalse(manager.processCheckout(null, 2, false));
        assertFalse(manager.processCheckout("Java Programming", 0, false));
        assertFalse(manager.processCheckout("Java Programming", -1, true));

        Book secondBook = new Book("Algorithms", 120.0, 8);
        manager.addBookToInventory(secondBook);
        assertTrue(manager.processCheckout("Algorithms", 2, false));
        assertEquals(6, secondBook.getStock());
    }
}
