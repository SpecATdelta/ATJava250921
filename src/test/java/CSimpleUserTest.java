import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class CSimpleUserTest {

    @Test
    void checkAuth() {
        CSimpleUser u0 = new CSimpleUser("admin", "123", false);
        CSimpleUser u1 = new CSimpleUser("odmin", "456", true);
        CSimpleUser u2 = new CSimpleUser("user", "789", false);

        assertEquals("Ok", u0.checkAuth("admin", "123"));
        assertEquals("Blocked", u1.checkAuth("odmin", "456"));
        assertEquals("FailedAuth", u2.checkAuth("user", ""));
    }
}

class RegistryTest {
    Registry registry;

    @BeforeEach
    void setUp() {
        CSimpleUser u0 = new CSimpleUser("admin", "123", false);
        CSimpleUser u1 = new CSimpleUser("odmin", "456", true);
        CSimpleUser u2 = new CSimpleUser("user", "789", false);

        ArrayList<CSimpleUser> usersArray = new ArrayList<>(Arrays.asList(u0, u1, u2));
        registry = new Registry(usersArray);
    }

    @Test
    void addUser() {
        assertFalse(registry.addUser(new CSimpleUser("admin", "123", false)));
    }

    @Test
    void deleteUser() {
        String userName = "admin";
        int prevSize = registry.getUsers().size();
        assertTrue(registry.deleteUser(userName));
        assertEquals(prevSize - 1, registry.getUsers().size());
        assertNull(registry.getUser(userName));
    }

    @Test
    void getUser() {
        CSimpleUser u2 = new CSimpleUser("user", "789", false);
        assertEquals(u2, registry.getUser(u2.getUsername()));
    }
}