package Model;

import org.json.JSONObject;

public class Customer extends User {

    private String userEmail;
    private String userMobile;

    public Customer(String userId, String userName, String userPassword, String userRegisterTime, String userRole, String userEmail, String userMobile) {
        super(userId, userName, userPassword, userRegisterTime, userRole);
        this.userEmail = userEmail;
        this.userMobile = userMobile;
    }

    public Customer() {
        super();
        this.userEmail = null;
        this.userMobile = null;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public String getUserMobile() {
        return userMobile;
    }

    public void setUserMobile(String userMobile) {
        this.userMobile = userMobile;
    }

    @Override
    public String toString() {
        JSONObject json = new JSONObject(super.toString());
        json.put("user_email", getUserEmail() == null ? JSONObject.NULL : getUserEmail());
        json.put("user_mobile", getUserMobile() == null ? JSONObject.NULL : getUserMobile());
        return json.toString();
    }
}
