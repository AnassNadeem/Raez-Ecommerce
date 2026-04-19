package com.raez.finance;

import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SuiteDisplayName;

/**
 * RAEZ Finance Portal — Master Test Suite
 *
 * <p>HOW TO RUN:
 *
 * <p>Terminal (Maven Surefire — recommended, prints full console output):
 * {@code mvn test}
 *
 * <p>Terminal (with verbose per-test console output):
 * {@code mvn test -Dsurefire.useFile=false}
 *
 * <p>Terminal (run only this suite):
 * {@code mvn test -Dtest=AllTestsSuite}
 *
 * <p>Terminal (run a single file):
 * {@code mvn test -Dtest=AuthServiceTest}
 *
 * <p>Terminal (run a single test method):
 * {@code mvn test -Dtest=AuthServiceTest#testValidAdminLogin_returnsUser}
 *
 * <p>Terminal (generate HTML report after running tests):
 * {@code mvn test && mvn surefire-report:report}
 * Then open: {@code target/site/surefire-report.html}
 *
 * <p>IntelliJ:
 * Right-click {@code AllTestsSuite.java} → Run 'AllTestsSuite'
 */
@Suite
@SuiteDisplayName("RAEZ Finance Portal — Full Test Suite (137 tests)")
@SelectClasses({
        AuthServiceTest.class,
        PasswordValidationTest.class,
        PasswordResetTokenDaoTest.class,
        SessionManagerTest.class,
        CurrencyUtilTest.class,
        DBConnectionTest.class,
        OrderDaoTest.class,
        CustomerDaoTest.class,
        ProductDaoTest.class,
        RevenueVatDaoTest.class,
        InventorySupplierDaoTest.class,
        AlertDaoTest.class,
        InvoiceDaoTest.class,
        DashboardServiceTest.class,
        ExportServiceTest.class,
        GlobalSettingsServiceTest.class,
        StageNavigatorTest.class,
        PredictionServiceTest.class,
        FUserDaoTest.class
})
public class AllTestsSuite {
}
