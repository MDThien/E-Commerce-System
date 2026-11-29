package Model;

import org.json.JSONObject;

public abstract class User {
    
    private String userId;
    private String userName;
    private String userPassword;
    private String userRegisterTime;
    private String userRole;
    
    public User(String userId, String userName, String userPassword, String userRegisterTime, String userRole) {
        this.userId = userId;
        this.userName = userName;
        this.userPassword = userPassword;
        this.userRegisterTime = userRegisterTime;
        this.userRole = userRole;
    }
    public User() {
        this.userId = null;
        this.userName = null;
        this.userPassword = null;
        this.userRegisterTime = null;
        this.userRole = "customer";
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserPassword() {
        return userPassword;
    }

    public void setUserPassword(String userPassword) {
        this.userPassword = userPassword;
    }

    public String getUserRegisterTime() {
        return userRegisterTime;
    }

    public void setUserRegisterTime(String userRegisterTime) {
        this.userRegisterTime = userRegisterTime;
    }

    public String getUserRole() {
        return userRole;
    }

    public void setUserRole(String userRole) {
        this.userRole = userRole;
    }
    
    @Override
    public String toString() {
        JSONObject json = new JSONObject();
        json.put("user_id", getUserId() == null ? JSONObject.NULL : getUserId());
        json.put("user_name", getUserName() == null ? JSONObject.NULL : getUserName());
        json.put("user_password", getUserPassword() == null ? JSONObject.NULL : getUserPassword());
        json.put("user_register_time", getUserRegisterTime() == null ? JSONObject.NULL : getUserRegisterTime());
        json.put("user_role", getUserRole() == null ? JSONObject.NULL : getUserRole());
        return json.toString();
    }
}
