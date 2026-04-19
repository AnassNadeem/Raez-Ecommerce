package com.raez.finance;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.net.URL;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("StageNavigator resource Tests")
class StageNavigatorTest {

    @Test
    @DisplayName("RoleSelection FXML exists on classpath")
    void testFxmlPath_existsAsResource() {
        URL u = getClass().getResource("/com/raez/finance/view/RoleSelection.fxml");
        assertNotNull(u);
    }

    @Test
    @DisplayName("All primary view FXML files exist on classpath")
    void testAllViewFxmlFiles_exist() {
        List<String> fxmlPaths = List.of(
                "/com/raez/finance/view/MainLayout.fxml",
                "/com/raez/finance/view/RoleSelection.fxml",
                "/com/raez/finance/view/AdminLogin.fxml",
                "/com/raez/finance/view/FinanceUserLogin.fxml",
                "/com/raez/finance/view/Overview.fxml",
                "/com/raez/finance/view/Sidebar.fxml",
                "/com/raez/finance/view/TopBar.fxml",
                "/com/raez/finance/view/DetailedReports.fxml",
                "/com/raez/finance/view/CustomerInsights.fxml",
                "/com/raez/finance/view/ProductProfitability.fxml",
                "/com/raez/finance/view/RevenueVatSummary.fxml",
                "/com/raez/finance/view/InventorySupplier.fxml",
                "/com/raez/finance/view/AiInsights.fxml",
                "/com/raez/finance/view/Invoices.fxml",
                "/com/raez/finance/view/NotificationsAlerts.fxml",
                "/com/raez/finance/view/AuditLog.fxml",
                "/com/raez/finance/view/Settings.fxml",
                "/com/raez/finance/view/GlobalSearchResults.fxml",
                "/com/raez/finance/view/NotificationToast.fxml"
        );
        for (String path : fxmlPaths) {
            URL u = getClass().getResource(path);
            assertNotNull(u, "Missing FXML: " + path);
        }
    }

    @Test
    @DisplayName("app.css exists on classpath")
    void testCssPath_existsAsResource() {
        assertNotNull(getClass().getResource("/css/app.css"));
    }
}
