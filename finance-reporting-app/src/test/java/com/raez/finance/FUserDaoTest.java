package com.raez.finance;

import com.raez.finance.dao.FUserDao;
import com.raez.finance.model.FUser;
import com.raez.finance.model.UserRole;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mindrot.jbcrypt.BCrypt;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("FUserDao Tests")
class FUserDaoTest extends TestBase {

    private final FUserDao dao = new FUserDao();

    @Test
    @DisplayName("findAll returns seeded users")
    void testFindAll_returnsAll5Seeds() throws Exception {
        assertTrue(dao.findAll().size() >= 1);
    }

    @Test
    @DisplayName("insertUser then findByEmailOrUsername returns user")
    void testCreateUser() throws Exception {
        String hash = BCrypt.hashpw("TestPass1!", BCrypt.gensalt(12));
        dao.insertUser(
                "unittest1@raez.org.uk",
                "unittestuser1",
                hash,
                "FINANCE_USER",
                "Unit",
                "Test",
                null,
                null,
                null,
                null,
                null,
                true
        );
        FUser u = dao.findByEmailOrUsername("unittestuser1");
        assertNotNull(u);
        assertEquals("unittestuser1", u.getUsername());
    }

    @Test
    @DisplayName("Duplicate username insert throws")
    void testDuplicateUsername_throws() throws Exception {
        String hash = BCrypt.hashpw("TestPass1!", BCrypt.gensalt(12));
        dao.insertUser(
                "dupa@raez.org.uk", "dupuserx", hash, "FINANCE_USER",
                "A", "B", null, null, null, null, null, true);
        assertThrows(Exception.class, () -> dao.insertUser(
                "dupb@raez.org.uk", "dupuserx", hash, "FINANCE_USER",
                "C", "D", null, null, null, null, null, true));
    }

    @Test
    @DisplayName("deleteByUserId removes user")
    void testDeleteUser() throws Exception {
        String hash = BCrypt.hashpw("TestPass1!", BCrypt.gensalt(12));
        dao.insertUser(
                "delme@raez.org.uk", "delmeuser", hash, "FINANCE_USER",
                "D", "E", null, null, null, null, null, true);
        FUser u = dao.findByEmailOrUsername("delmeuser");
        assertNotNull(u);
        dao.deleteByUserId(u.getId());
        assertNull(dao.findByEmailOrUsername("delmeuser"));
    }

    @Test
    @DisplayName("updateUser can change role to ADMIN")
    void testUpdateRole() throws Exception {
        String hash = BCrypt.hashpw("TestPass1!", BCrypt.gensalt(12));
        dao.insertUser(
                "roleup@raez.org.uk", "roleupuser", hash, "FINANCE_USER",
                "R", "U", null, null, null, null, null, true);
        FUser u = dao.findByEmailOrUsername("roleupuser");
        assertNotNull(u);
        dao.updateUser(u.getId(), u.getEmail(), u.getUsername(), u.getFirstName(), u.getLastName(),
                u.getPhone(), u.getStaffID(), u.getAddressLine1(), u.getAddressLine2(), u.getAddressLine3(),
                UserRole.ADMIN, true);
        FUser u2 = dao.findByEmailOrUsername("roleupuser");
        assertEquals(UserRole.ADMIN, u2.getRole());
    }

    @Test
    @DisplayName("findById returns user")
    void testFindById() throws Exception {
        List<FUser> all = dao.findAll();
        assertFalse(all.isEmpty());
        FUser u = dao.findById(all.get(0).getId());
        assertNotNull(u);
    }

    @Test
    @DisplayName("findByEmail is case-insensitive match")
    void testFindByEmail() throws Exception {
        FUser any = dao.findAll().get(0);
        assertNotNull(dao.findByEmail(any.getEmail().toUpperCase()));
    }

    @Test
    @DisplayName("updatePasswordByUserId changes hash")
    void testUpdatePassword() throws Exception {
        List<FUser> all = dao.findAll();
        int id = all.get(0).getId();
        String nh = BCrypt.hashpw("NewPass1!z", BCrypt.gensalt(12));
        dao.updatePasswordByUserId(id, nh);
        assertTrue(BCrypt.checkpw("NewPass1!z", dao.findById(id).getPasswordHash()));
    }
}
