import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

class CSimpleUser {
    private String username;
    private String password;
    private boolean isBlocked;

    public CSimpleUser(String username, String password, boolean isBlocked) {
        this.username = username;
        this.password = password;
        this.isBlocked = isBlocked;
    }

    @Override
    public String toString() {
        return this.getUsername() + " " + this.getPassword() + " " + this.isBlocked();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (obj == null) {
            return false;
        }

        if (getClass() != obj.getClass()) {
            return false;
        }

        CSimpleUser other = (CSimpleUser) obj;

        return this.username.equals(other.username) &&
                this.password.equals(other.password) &&
                this.isBlocked == other.isBlocked;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean isBlocked() {
        return isBlocked;
    }

    public void setBlocked(boolean blocked) {
        isBlocked = blocked;
    }

    String checkAuth(String userName, String password) {
        return (userName.equals(this.username) && password.equals(this.password))
                ? (this.isBlocked ? "Blocked" : "Ok")
                : "FailedAuth";
    }
}

class Registry {
    ArrayList<CSimpleUser> users;

    public Registry(ArrayList<CSimpleUser> users) {
        this.users = users;
    }

    public ArrayList<CSimpleUser> getUsers() {
        return users;
    }

    boolean addUser(CSimpleUser cUser) {
        if (this.users.stream().noneMatch(u -> u.getUsername().equals(cUser.getUsername()))) {
            return this.users.add(cUser);
        }
        return false;
    }

    boolean deleteUser(String userName) {
        return this.users.removeIf(u -> u.getUsername().equals(userName));
    }

    CSimpleUser getUser(String userName) {
        List<CSimpleUser> listUsers = this.users.stream().filter(u -> u.getUsername().equals(userName)).toList();
        if (!listUsers.isEmpty()) return listUsers.getFirst();
        else return null;
    }

    String checkAuth(String userName, String password) {
        CSimpleUser u = this.getUser(userName);
        if (u != null) return u.checkAuth(userName, password);
        else return "FailedAuth";
    }
}

class CJava {
    public static void main(String[] args) {
        CSimpleUser u0 = new CSimpleUser("admin", "123", false);
        CSimpleUser u1 = new CSimpleUser("odmin", "456", true);
        CSimpleUser u2 = new CSimpleUser("user", "789", false);
        System.out.println(u0.checkAuth("admin", "123"));
        System.out.println(u1.checkAuth("odmin", "456"));
        System.out.println(u2.checkAuth("user", ""));

        ArrayList<CSimpleUser> usersArray = new ArrayList<>(Arrays.asList(u0, u1, u2));
        Registry registry = new Registry(usersArray);

        System.out.println(registry.addUser(new CSimpleUser("admin", "123", false)));
        System.out.println(registry.deleteUser("admin"));
        System.out.println(registry.getUser("user"));
        System.out.println(registry.checkAuth("admin", "123"));
        System.out.println(registry.checkAuth("odmin", "456"));
        System.out.println(registry.checkAuth("user", "789"));
    }
}